package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.TransferAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static com.shalash.escore.web.rest.TestUtil.sameInstant;
import static com.shalash.escore.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.News;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Transfer;
import com.shalash.escore.repository.TransferRepository;
import com.shalash.escore.service.dto.TransferDTO;
import com.shalash.escore.service.mapper.TransferMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link TransferResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class TransferResourceIT {

    private static final ZonedDateTime DEFAULT_TRANSFER_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
    private static final ZonedDateTime UPDATED_TRANSFER_DATE = ZonedDateTime.now(ZoneId.systemDefault()).withNano(0);
    private static final ZonedDateTime SMALLER_TRANSFER_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(-1L), ZoneOffset.UTC);

    private static final BigDecimal DEFAULT_TRANSFER_FEE = new BigDecimal(1);
    private static final BigDecimal UPDATED_TRANSFER_FEE = new BigDecimal(2);
    private static final BigDecimal SMALLER_TRANSFER_FEE = new BigDecimal(1 - 1);

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/transfers";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TransferRepository transferRepository;

    @Autowired
    private TransferMapper transferMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTransferMockMvc;

    private Transfer transfer;

    private Transfer insertedTransfer;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Transfer createEntity() {
        return new Transfer().transferDate(DEFAULT_TRANSFER_DATE).transferFee(DEFAULT_TRANSFER_FEE).description(DEFAULT_DESCRIPTION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Transfer createUpdatedEntity() {
        return new Transfer().transferDate(UPDATED_TRANSFER_DATE).transferFee(UPDATED_TRANSFER_FEE).description(UPDATED_DESCRIPTION);
    }

    @BeforeEach
    void initTest() {
        transfer = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedTransfer != null) {
            transferRepository.delete(insertedTransfer);
            insertedTransfer = null;
        }
    }

    @Test
    @Transactional
    void createTransfer() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Transfer
        TransferDTO transferDTO = transferMapper.toDto(transfer);
        var returnedTransferDTO = om.readValue(
            restTransferMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transferDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TransferDTO.class
        );

        // Validate the Transfer in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTransfer = transferMapper.toEntity(returnedTransferDTO);
        assertTransferUpdatableFieldsEquals(returnedTransfer, getPersistedTransfer(returnedTransfer));

        insertedTransfer = returnedTransfer;
    }

    @Test
    @Transactional
    void createTransferWithExistingId() throws Exception {
        // Create the Transfer with an existing ID
        transfer.setId(1L);
        TransferDTO transferDTO = transferMapper.toDto(transfer);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTransferMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transferDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Transfer in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTransferDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        transfer.setTransferDate(null);

        // Create the Transfer, which fails.
        TransferDTO transferDTO = transferMapper.toDto(transfer);

        restTransferMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transferDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllTransfers() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList
        restTransferMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(transfer.getId().intValue())))
            .andExpect(jsonPath("$.[*].transferDate").value(hasItem(sameInstant(DEFAULT_TRANSFER_DATE))))
            .andExpect(jsonPath("$.[*].transferFee").value(hasItem(sameNumber(DEFAULT_TRANSFER_FEE))))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)));
    }

    @Test
    @Transactional
    void getTransfer() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get the transfer
        restTransferMockMvc
            .perform(get(ENTITY_API_URL_ID, transfer.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(transfer.getId().intValue()))
            .andExpect(jsonPath("$.transferDate").value(sameInstant(DEFAULT_TRANSFER_DATE)))
            .andExpect(jsonPath("$.transferFee").value(sameNumber(DEFAULT_TRANSFER_FEE)))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION));
    }

    @Test
    @Transactional
    void getTransfersByIdFiltering() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        Long id = transfer.getId();

        defaultTransferFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultTransferFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultTransferFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllTransfersByTransferDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferDate equals to
        defaultTransferFiltering("transferDate.equals=" + DEFAULT_TRANSFER_DATE, "transferDate.equals=" + UPDATED_TRANSFER_DATE);
    }

    @Test
    @Transactional
    void getAllTransfersByTransferDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferDate in
        defaultTransferFiltering(
            "transferDate.in=" + DEFAULT_TRANSFER_DATE + "," + UPDATED_TRANSFER_DATE,
            "transferDate.in=" + UPDATED_TRANSFER_DATE
        );
    }

    @Test
    @Transactional
    void getAllTransfersByTransferDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferDate is not null
        defaultTransferFiltering("transferDate.specified=true", "transferDate.specified=false");
    }

    @Test
    @Transactional
    void getAllTransfersByTransferDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferDate is greater than or equal to
        defaultTransferFiltering(
            "transferDate.greaterThanOrEqual=" + DEFAULT_TRANSFER_DATE,
            "transferDate.greaterThanOrEqual=" + UPDATED_TRANSFER_DATE
        );
    }

    @Test
    @Transactional
    void getAllTransfersByTransferDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferDate is less than or equal to
        defaultTransferFiltering(
            "transferDate.lessThanOrEqual=" + DEFAULT_TRANSFER_DATE,
            "transferDate.lessThanOrEqual=" + SMALLER_TRANSFER_DATE
        );
    }

    @Test
    @Transactional
    void getAllTransfersByTransferDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferDate is less than
        defaultTransferFiltering("transferDate.lessThan=" + UPDATED_TRANSFER_DATE, "transferDate.lessThan=" + DEFAULT_TRANSFER_DATE);
    }

    @Test
    @Transactional
    void getAllTransfersByTransferDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferDate is greater than
        defaultTransferFiltering("transferDate.greaterThan=" + SMALLER_TRANSFER_DATE, "transferDate.greaterThan=" + DEFAULT_TRANSFER_DATE);
    }

    @Test
    @Transactional
    void getAllTransfersByTransferFeeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferFee equals to
        defaultTransferFiltering("transferFee.equals=" + DEFAULT_TRANSFER_FEE, "transferFee.equals=" + UPDATED_TRANSFER_FEE);
    }

    @Test
    @Transactional
    void getAllTransfersByTransferFeeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferFee in
        defaultTransferFiltering(
            "transferFee.in=" + DEFAULT_TRANSFER_FEE + "," + UPDATED_TRANSFER_FEE,
            "transferFee.in=" + UPDATED_TRANSFER_FEE
        );
    }

    @Test
    @Transactional
    void getAllTransfersByTransferFeeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferFee is not null
        defaultTransferFiltering("transferFee.specified=true", "transferFee.specified=false");
    }

    @Test
    @Transactional
    void getAllTransfersByTransferFeeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferFee is greater than or equal to
        defaultTransferFiltering(
            "transferFee.greaterThanOrEqual=" + DEFAULT_TRANSFER_FEE,
            "transferFee.greaterThanOrEqual=" + UPDATED_TRANSFER_FEE
        );
    }

    @Test
    @Transactional
    void getAllTransfersByTransferFeeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferFee is less than or equal to
        defaultTransferFiltering(
            "transferFee.lessThanOrEqual=" + DEFAULT_TRANSFER_FEE,
            "transferFee.lessThanOrEqual=" + SMALLER_TRANSFER_FEE
        );
    }

    @Test
    @Transactional
    void getAllTransfersByTransferFeeIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferFee is less than
        defaultTransferFiltering("transferFee.lessThan=" + UPDATED_TRANSFER_FEE, "transferFee.lessThan=" + DEFAULT_TRANSFER_FEE);
    }

    @Test
    @Transactional
    void getAllTransfersByTransferFeeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        // Get all the transferList where transferFee is greater than
        defaultTransferFiltering("transferFee.greaterThan=" + SMALLER_TRANSFER_FEE, "transferFee.greaterThan=" + DEFAULT_TRANSFER_FEE);
    }

    @Test
    @Transactional
    void getAllTransfersByPlayerIsEqualToSomething() throws Exception {
        Player player;
        if (TestUtil.findAll(em, Player.class).isEmpty()) {
            transferRepository.saveAndFlush(transfer);
            player = PlayerResourceIT.createEntity();
        } else {
            player = TestUtil.findAll(em, Player.class).get(0);
        }
        em.persist(player);
        em.flush();
        transfer.setPlayer(player);
        transferRepository.saveAndFlush(transfer);
        Long playerId = player.getId();
        // Get all the transferList where player equals to playerId
        defaultTransferShouldBeFound("playerId.equals=" + playerId);

        // Get all the transferList where player equals to (playerId + 1)
        defaultTransferShouldNotBeFound("playerId.equals=" + (playerId + 1));
    }

    @Test
    @Transactional
    void getAllTransfersByFromTeamIsEqualToSomething() throws Exception {
        Team fromTeam;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            transferRepository.saveAndFlush(transfer);
            fromTeam = TeamResourceIT.createEntity();
        } else {
            fromTeam = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(fromTeam);
        em.flush();
        transfer.setFromTeam(fromTeam);
        transferRepository.saveAndFlush(transfer);
        Long fromTeamId = fromTeam.getId();
        // Get all the transferList where fromTeam equals to fromTeamId
        defaultTransferShouldBeFound("fromTeamId.equals=" + fromTeamId);

        // Get all the transferList where fromTeam equals to (fromTeamId + 1)
        defaultTransferShouldNotBeFound("fromTeamId.equals=" + (fromTeamId + 1));
    }

    @Test
    @Transactional
    void getAllTransfersByToTeamIsEqualToSomething() throws Exception {
        Team toTeam;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            transferRepository.saveAndFlush(transfer);
            toTeam = TeamResourceIT.createEntity();
        } else {
            toTeam = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(toTeam);
        em.flush();
        transfer.setToTeam(toTeam);
        transferRepository.saveAndFlush(transfer);
        Long toTeamId = toTeam.getId();
        // Get all the transferList where toTeam equals to toTeamId
        defaultTransferShouldBeFound("toTeamId.equals=" + toTeamId);

        // Get all the transferList where toTeam equals to (toTeamId + 1)
        defaultTransferShouldNotBeFound("toTeamId.equals=" + (toTeamId + 1));
    }

    @Test
    @Transactional
    void getAllTransfersByNewsIsEqualToSomething() throws Exception {
        News news;
        if (TestUtil.findAll(em, News.class).isEmpty()) {
            transferRepository.saveAndFlush(transfer);
            news = NewsResourceIT.createEntity();
        } else {
            news = TestUtil.findAll(em, News.class).get(0);
        }
        em.persist(news);
        em.flush();
        transfer.addNews(news);
        transferRepository.saveAndFlush(transfer);
        Long newsId = news.getId();
        // Get all the transferList where news equals to newsId
        defaultTransferShouldBeFound("newsId.equals=" + newsId);

        // Get all the transferList where news equals to (newsId + 1)
        defaultTransferShouldNotBeFound("newsId.equals=" + (newsId + 1));
    }

    private void defaultTransferFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultTransferShouldBeFound(shouldBeFound);
        defaultTransferShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultTransferShouldBeFound(String filter) throws Exception {
        restTransferMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(transfer.getId().intValue())))
            .andExpect(jsonPath("$.[*].transferDate").value(hasItem(sameInstant(DEFAULT_TRANSFER_DATE))))
            .andExpect(jsonPath("$.[*].transferFee").value(hasItem(sameNumber(DEFAULT_TRANSFER_FEE))))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)));

        // Check, that the count call also returns 1
        restTransferMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultTransferShouldNotBeFound(String filter) throws Exception {
        restTransferMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restTransferMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingTransfer() throws Exception {
        // Get the transfer
        restTransferMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTransfer() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the transfer
        Transfer updatedTransfer = transferRepository.findById(transfer.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTransfer are not directly saved in db
        em.detach(updatedTransfer);
        updatedTransfer.transferDate(UPDATED_TRANSFER_DATE).transferFee(UPDATED_TRANSFER_FEE).description(UPDATED_DESCRIPTION);
        TransferDTO transferDTO = transferMapper.toDto(updatedTransfer);

        restTransferMockMvc
            .perform(
                put(ENTITY_API_URL_ID, transferDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(transferDTO))
            )
            .andExpect(status().isOk());

        // Validate the Transfer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTransferToMatchAllProperties(updatedTransfer);
    }

    @Test
    @Transactional
    void putNonExistingTransfer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transfer.setId(longCount.incrementAndGet());

        // Create the Transfer
        TransferDTO transferDTO = transferMapper.toDto(transfer);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTransferMockMvc
            .perform(
                put(ENTITY_API_URL_ID, transferDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(transferDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Transfer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTransfer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transfer.setId(longCount.incrementAndGet());

        // Create the Transfer
        TransferDTO transferDTO = transferMapper.toDto(transfer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransferMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(transferDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Transfer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTransfer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transfer.setId(longCount.incrementAndGet());

        // Create the Transfer
        TransferDTO transferDTO = transferMapper.toDto(transfer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransferMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transferDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Transfer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTransferWithPatch() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the transfer using partial update
        Transfer partialUpdatedTransfer = new Transfer();
        partialUpdatedTransfer.setId(transfer.getId());

        partialUpdatedTransfer.transferDate(UPDATED_TRANSFER_DATE).transferFee(UPDATED_TRANSFER_FEE);

        restTransferMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTransfer.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTransfer))
            )
            .andExpect(status().isOk());

        // Validate the Transfer in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTransferUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedTransfer, transfer), getPersistedTransfer(transfer));
    }

    @Test
    @Transactional
    void fullUpdateTransferWithPatch() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the transfer using partial update
        Transfer partialUpdatedTransfer = new Transfer();
        partialUpdatedTransfer.setId(transfer.getId());

        partialUpdatedTransfer.transferDate(UPDATED_TRANSFER_DATE).transferFee(UPDATED_TRANSFER_FEE).description(UPDATED_DESCRIPTION);

        restTransferMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTransfer.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTransfer))
            )
            .andExpect(status().isOk());

        // Validate the Transfer in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTransferUpdatableFieldsEquals(partialUpdatedTransfer, getPersistedTransfer(partialUpdatedTransfer));
    }

    @Test
    @Transactional
    void patchNonExistingTransfer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transfer.setId(longCount.incrementAndGet());

        // Create the Transfer
        TransferDTO transferDTO = transferMapper.toDto(transfer);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTransferMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, transferDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(transferDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Transfer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTransfer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transfer.setId(longCount.incrementAndGet());

        // Create the Transfer
        TransferDTO transferDTO = transferMapper.toDto(transfer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransferMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(transferDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Transfer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTransfer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transfer.setId(longCount.incrementAndGet());

        // Create the Transfer
        TransferDTO transferDTO = transferMapper.toDto(transfer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransferMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(transferDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Transfer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTransfer() throws Exception {
        // Initialize the database
        insertedTransfer = transferRepository.saveAndFlush(transfer);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the transfer
        restTransferMockMvc
            .perform(delete(ENTITY_API_URL_ID, transfer.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return transferRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Transfer getPersistedTransfer(Transfer transfer) {
        return transferRepository.findById(transfer.getId()).orElseThrow();
    }

    protected void assertPersistedTransferToMatchAllProperties(Transfer expectedTransfer) {
        assertTransferAllPropertiesEquals(expectedTransfer, getPersistedTransfer(expectedTransfer));
    }

    protected void assertPersistedTransferToMatchUpdatableProperties(Transfer expectedTransfer) {
        assertTransferAllUpdatablePropertiesEquals(expectedTransfer, getPersistedTransfer(expectedTransfer));
    }
}
