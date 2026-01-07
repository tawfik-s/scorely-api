package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.BracketAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.Bracket;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.domain.enumeration.BracketType;
import com.shalash.escore.repository.BracketRepository;
import com.shalash.escore.service.dto.BracketDTO;
import com.shalash.escore.service.mapper.BracketMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link BracketResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class BracketResourceIT {

    private static final String DEFAULT_BRACKET_DATA = "AAAAAAAAAA";
    private static final String UPDATED_BRACKET_DATA = "BBBBBBBBBB";

    private static final BracketType DEFAULT_BRACKET_TYPE = BracketType.SINGLE_ELIMINATION;
    private static final BracketType UPDATED_BRACKET_TYPE = BracketType.DOUBLE_ELIMINATION;

    private static final String ENTITY_API_URL = "/api/brackets";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private BracketRepository bracketRepository;

    @Autowired
    private BracketMapper bracketMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restBracketMockMvc;

    private Bracket bracket;

    private Bracket insertedBracket;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Bracket createEntity() {
        return new Bracket().bracketData(DEFAULT_BRACKET_DATA).bracketType(DEFAULT_BRACKET_TYPE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Bracket createUpdatedEntity() {
        return new Bracket().bracketData(UPDATED_BRACKET_DATA).bracketType(UPDATED_BRACKET_TYPE);
    }

    @BeforeEach
    void initTest() {
        bracket = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedBracket != null) {
            bracketRepository.delete(insertedBracket);
            insertedBracket = null;
        }
    }

    @Test
    @Transactional
    void createBracket() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Bracket
        BracketDTO bracketDTO = bracketMapper.toDto(bracket);
        var returnedBracketDTO = om.readValue(
            restBracketMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bracketDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            BracketDTO.class
        );

        // Validate the Bracket in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedBracket = bracketMapper.toEntity(returnedBracketDTO);
        assertBracketUpdatableFieldsEquals(returnedBracket, getPersistedBracket(returnedBracket));

        insertedBracket = returnedBracket;
    }

    @Test
    @Transactional
    void createBracketWithExistingId() throws Exception {
        // Create the Bracket with an existing ID
        bracket.setId(1L);
        BracketDTO bracketDTO = bracketMapper.toDto(bracket);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restBracketMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bracketDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Bracket in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllBrackets() throws Exception {
        // Initialize the database
        insertedBracket = bracketRepository.saveAndFlush(bracket);

        // Get all the bracketList
        restBracketMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(bracket.getId().intValue())))
            .andExpect(jsonPath("$.[*].bracketData").value(hasItem(DEFAULT_BRACKET_DATA)))
            .andExpect(jsonPath("$.[*].bracketType").value(hasItem(DEFAULT_BRACKET_TYPE.toString())));
    }

    @Test
    @Transactional
    void getBracket() throws Exception {
        // Initialize the database
        insertedBracket = bracketRepository.saveAndFlush(bracket);

        // Get the bracket
        restBracketMockMvc
            .perform(get(ENTITY_API_URL_ID, bracket.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(bracket.getId().intValue()))
            .andExpect(jsonPath("$.bracketData").value(DEFAULT_BRACKET_DATA))
            .andExpect(jsonPath("$.bracketType").value(DEFAULT_BRACKET_TYPE.toString()));
    }

    @Test
    @Transactional
    void getBracketsByIdFiltering() throws Exception {
        // Initialize the database
        insertedBracket = bracketRepository.saveAndFlush(bracket);

        Long id = bracket.getId();

        defaultBracketFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultBracketFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultBracketFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllBracketsByBracketTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBracket = bracketRepository.saveAndFlush(bracket);

        // Get all the bracketList where bracketType equals to
        defaultBracketFiltering("bracketType.equals=" + DEFAULT_BRACKET_TYPE, "bracketType.equals=" + UPDATED_BRACKET_TYPE);
    }

    @Test
    @Transactional
    void getAllBracketsByBracketTypeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBracket = bracketRepository.saveAndFlush(bracket);

        // Get all the bracketList where bracketType in
        defaultBracketFiltering(
            "bracketType.in=" + DEFAULT_BRACKET_TYPE + "," + UPDATED_BRACKET_TYPE,
            "bracketType.in=" + UPDATED_BRACKET_TYPE
        );
    }

    @Test
    @Transactional
    void getAllBracketsByBracketTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBracket = bracketRepository.saveAndFlush(bracket);

        // Get all the bracketList where bracketType is not null
        defaultBracketFiltering("bracketType.specified=true", "bracketType.specified=false");
    }

    @Test
    @Transactional
    void getAllBracketsByTournamentIsEqualToSomething() throws Exception {
        Tournament tournament;
        if (TestUtil.findAll(em, Tournament.class).isEmpty()) {
            bracketRepository.saveAndFlush(bracket);
            tournament = TournamentResourceIT.createEntity();
        } else {
            tournament = TestUtil.findAll(em, Tournament.class).get(0);
        }
        em.persist(tournament);
        em.flush();
        bracket.setTournament(tournament);
        bracketRepository.saveAndFlush(bracket);
        Long tournamentId = tournament.getId();
        // Get all the bracketList where tournament equals to tournamentId
        defaultBracketShouldBeFound("tournamentId.equals=" + tournamentId);

        // Get all the bracketList where tournament equals to (tournamentId + 1)
        defaultBracketShouldNotBeFound("tournamentId.equals=" + (tournamentId + 1));
    }

    private void defaultBracketFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultBracketShouldBeFound(shouldBeFound);
        defaultBracketShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultBracketShouldBeFound(String filter) throws Exception {
        restBracketMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(bracket.getId().intValue())))
            .andExpect(jsonPath("$.[*].bracketData").value(hasItem(DEFAULT_BRACKET_DATA)))
            .andExpect(jsonPath("$.[*].bracketType").value(hasItem(DEFAULT_BRACKET_TYPE.toString())));

        // Check, that the count call also returns 1
        restBracketMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultBracketShouldNotBeFound(String filter) throws Exception {
        restBracketMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restBracketMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingBracket() throws Exception {
        // Get the bracket
        restBracketMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingBracket() throws Exception {
        // Initialize the database
        insertedBracket = bracketRepository.saveAndFlush(bracket);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the bracket
        Bracket updatedBracket = bracketRepository.findById(bracket.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedBracket are not directly saved in db
        em.detach(updatedBracket);
        updatedBracket.bracketData(UPDATED_BRACKET_DATA).bracketType(UPDATED_BRACKET_TYPE);
        BracketDTO bracketDTO = bracketMapper.toDto(updatedBracket);

        restBracketMockMvc
            .perform(
                put(ENTITY_API_URL_ID, bracketDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bracketDTO))
            )
            .andExpect(status().isOk());

        // Validate the Bracket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedBracketToMatchAllProperties(updatedBracket);
    }

    @Test
    @Transactional
    void putNonExistingBracket() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bracket.setId(longCount.incrementAndGet());

        // Create the Bracket
        BracketDTO bracketDTO = bracketMapper.toDto(bracket);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBracketMockMvc
            .perform(
                put(ENTITY_API_URL_ID, bracketDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bracketDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Bracket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchBracket() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bracket.setId(longCount.incrementAndGet());

        // Create the Bracket
        BracketDTO bracketDTO = bracketMapper.toDto(bracket);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBracketMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(bracketDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Bracket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamBracket() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bracket.setId(longCount.incrementAndGet());

        // Create the Bracket
        BracketDTO bracketDTO = bracketMapper.toDto(bracket);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBracketMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bracketDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Bracket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateBracketWithPatch() throws Exception {
        // Initialize the database
        insertedBracket = bracketRepository.saveAndFlush(bracket);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the bracket using partial update
        Bracket partialUpdatedBracket = new Bracket();
        partialUpdatedBracket.setId(bracket.getId());

        partialUpdatedBracket.bracketData(UPDATED_BRACKET_DATA).bracketType(UPDATED_BRACKET_TYPE);

        restBracketMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBracket.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBracket))
            )
            .andExpect(status().isOk());

        // Validate the Bracket in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBracketUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedBracket, bracket), getPersistedBracket(bracket));
    }

    @Test
    @Transactional
    void fullUpdateBracketWithPatch() throws Exception {
        // Initialize the database
        insertedBracket = bracketRepository.saveAndFlush(bracket);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the bracket using partial update
        Bracket partialUpdatedBracket = new Bracket();
        partialUpdatedBracket.setId(bracket.getId());

        partialUpdatedBracket.bracketData(UPDATED_BRACKET_DATA).bracketType(UPDATED_BRACKET_TYPE);

        restBracketMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBracket.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBracket))
            )
            .andExpect(status().isOk());

        // Validate the Bracket in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBracketUpdatableFieldsEquals(partialUpdatedBracket, getPersistedBracket(partialUpdatedBracket));
    }

    @Test
    @Transactional
    void patchNonExistingBracket() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bracket.setId(longCount.incrementAndGet());

        // Create the Bracket
        BracketDTO bracketDTO = bracketMapper.toDto(bracket);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBracketMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, bracketDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(bracketDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Bracket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchBracket() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bracket.setId(longCount.incrementAndGet());

        // Create the Bracket
        BracketDTO bracketDTO = bracketMapper.toDto(bracket);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBracketMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(bracketDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Bracket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamBracket() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bracket.setId(longCount.incrementAndGet());

        // Create the Bracket
        BracketDTO bracketDTO = bracketMapper.toDto(bracket);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBracketMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(bracketDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Bracket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteBracket() throws Exception {
        // Initialize the database
        insertedBracket = bracketRepository.saveAndFlush(bracket);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the bracket
        restBracketMockMvc
            .perform(delete(ENTITY_API_URL_ID, bracket.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return bracketRepository.count();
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

    protected Bracket getPersistedBracket(Bracket bracket) {
        return bracketRepository.findById(bracket.getId()).orElseThrow();
    }

    protected void assertPersistedBracketToMatchAllProperties(Bracket expectedBracket) {
        assertBracketAllPropertiesEquals(expectedBracket, getPersistedBracket(expectedBracket));
    }

    protected void assertPersistedBracketToMatchUpdatableProperties(Bracket expectedBracket) {
        assertBracketAllUpdatablePropertiesEquals(expectedBracket, getPersistedBracket(expectedBracket));
    }
}
