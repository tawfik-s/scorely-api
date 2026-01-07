package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.LineupAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.Lineup;
import com.shalash.escore.domain.Match;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.repository.LineupRepository;
import com.shalash.escore.service.LineupService;
import com.shalash.escore.service.dto.LineupDTO;
import com.shalash.escore.service.mapper.LineupMapper;
import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link LineupResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class LineupResourceIT {

    private static final String ENTITY_API_URL = "/api/lineups";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private LineupRepository lineupRepository;

    @Mock
    private LineupRepository lineupRepositoryMock;

    @Autowired
    private LineupMapper lineupMapper;

    @Mock
    private LineupService lineupServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restLineupMockMvc;

    private Lineup lineup;

    private Lineup insertedLineup;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Lineup createEntity() {
        return new Lineup();
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Lineup createUpdatedEntity() {
        return new Lineup();
    }

    @BeforeEach
    void initTest() {
        lineup = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedLineup != null) {
            lineupRepository.delete(insertedLineup);
            insertedLineup = null;
        }
    }

    @Test
    @Transactional
    void createLineup() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Lineup
        LineupDTO lineupDTO = lineupMapper.toDto(lineup);
        var returnedLineupDTO = om.readValue(
            restLineupMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lineupDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            LineupDTO.class
        );

        // Validate the Lineup in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedLineup = lineupMapper.toEntity(returnedLineupDTO);
        assertLineupUpdatableFieldsEquals(returnedLineup, getPersistedLineup(returnedLineup));

        insertedLineup = returnedLineup;
    }

    @Test
    @Transactional
    void createLineupWithExistingId() throws Exception {
        // Create the Lineup with an existing ID
        lineup.setId(1L);
        LineupDTO lineupDTO = lineupMapper.toDto(lineup);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restLineupMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lineupDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Lineup in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllLineups() throws Exception {
        // Initialize the database
        insertedLineup = lineupRepository.saveAndFlush(lineup);

        // Get all the lineupList
        restLineupMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(lineup.getId().intValue())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllLineupsWithEagerRelationshipsIsEnabled() throws Exception {
        when(lineupServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restLineupMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(lineupServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllLineupsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(lineupServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restLineupMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(lineupRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getLineup() throws Exception {
        // Initialize the database
        insertedLineup = lineupRepository.saveAndFlush(lineup);

        // Get the lineup
        restLineupMockMvc
            .perform(get(ENTITY_API_URL_ID, lineup.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(lineup.getId().intValue()));
    }

    @Test
    @Transactional
    void getLineupsByIdFiltering() throws Exception {
        // Initialize the database
        insertedLineup = lineupRepository.saveAndFlush(lineup);

        Long id = lineup.getId();

        defaultLineupFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultLineupFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultLineupFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllLineupsByMatchIsEqualToSomething() throws Exception {
        Match match;
        if (TestUtil.findAll(em, Match.class).isEmpty()) {
            lineupRepository.saveAndFlush(lineup);
            match = MatchResourceIT.createEntity();
        } else {
            match = TestUtil.findAll(em, Match.class).get(0);
        }
        em.persist(match);
        em.flush();
        lineup.setMatch(match);
        lineupRepository.saveAndFlush(lineup);
        Long matchId = match.getId();
        // Get all the lineupList where match equals to matchId
        defaultLineupShouldBeFound("matchId.equals=" + matchId);

        // Get all the lineupList where match equals to (matchId + 1)
        defaultLineupShouldNotBeFound("matchId.equals=" + (matchId + 1));
    }

    @Test
    @Transactional
    void getAllLineupsByTeamIsEqualToSomething() throws Exception {
        Team team;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            lineupRepository.saveAndFlush(lineup);
            team = TeamResourceIT.createEntity();
        } else {
            team = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(team);
        em.flush();
        lineup.setTeam(team);
        lineupRepository.saveAndFlush(lineup);
        Long teamId = team.getId();
        // Get all the lineupList where team equals to teamId
        defaultLineupShouldBeFound("teamId.equals=" + teamId);

        // Get all the lineupList where team equals to (teamId + 1)
        defaultLineupShouldNotBeFound("teamId.equals=" + (teamId + 1));
    }

    @Test
    @Transactional
    void getAllLineupsByPlayerIsEqualToSomething() throws Exception {
        Player player;
        if (TestUtil.findAll(em, Player.class).isEmpty()) {
            lineupRepository.saveAndFlush(lineup);
            player = PlayerResourceIT.createEntity();
        } else {
            player = TestUtil.findAll(em, Player.class).get(0);
        }
        em.persist(player);
        em.flush();
        lineup.addPlayer(player);
        lineupRepository.saveAndFlush(lineup);
        Long playerId = player.getId();
        // Get all the lineupList where player equals to playerId
        defaultLineupShouldBeFound("playerId.equals=" + playerId);

        // Get all the lineupList where player equals to (playerId + 1)
        defaultLineupShouldNotBeFound("playerId.equals=" + (playerId + 1));
    }

    private void defaultLineupFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultLineupShouldBeFound(shouldBeFound);
        defaultLineupShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultLineupShouldBeFound(String filter) throws Exception {
        restLineupMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(lineup.getId().intValue())));

        // Check, that the count call also returns 1
        restLineupMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultLineupShouldNotBeFound(String filter) throws Exception {
        restLineupMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restLineupMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingLineup() throws Exception {
        // Get the lineup
        restLineupMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingLineup() throws Exception {
        // Initialize the database
        insertedLineup = lineupRepository.saveAndFlush(lineup);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the lineup
        Lineup updatedLineup = lineupRepository.findById(lineup.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedLineup are not directly saved in db
        em.detach(updatedLineup);
        LineupDTO lineupDTO = lineupMapper.toDto(updatedLineup);

        restLineupMockMvc
            .perform(
                put(ENTITY_API_URL_ID, lineupDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lineupDTO))
            )
            .andExpect(status().isOk());

        // Validate the Lineup in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedLineupToMatchAllProperties(updatedLineup);
    }

    @Test
    @Transactional
    void putNonExistingLineup() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lineup.setId(longCount.incrementAndGet());

        // Create the Lineup
        LineupDTO lineupDTO = lineupMapper.toDto(lineup);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLineupMockMvc
            .perform(
                put(ENTITY_API_URL_ID, lineupDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lineupDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Lineup in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchLineup() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lineup.setId(longCount.incrementAndGet());

        // Create the Lineup
        LineupDTO lineupDTO = lineupMapper.toDto(lineup);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLineupMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(lineupDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Lineup in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamLineup() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lineup.setId(longCount.incrementAndGet());

        // Create the Lineup
        LineupDTO lineupDTO = lineupMapper.toDto(lineup);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLineupMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(lineupDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Lineup in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateLineupWithPatch() throws Exception {
        // Initialize the database
        insertedLineup = lineupRepository.saveAndFlush(lineup);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the lineup using partial update
        Lineup partialUpdatedLineup = new Lineup();
        partialUpdatedLineup.setId(lineup.getId());

        restLineupMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLineup.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLineup))
            )
            .andExpect(status().isOk());

        // Validate the Lineup in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLineupUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedLineup, lineup), getPersistedLineup(lineup));
    }

    @Test
    @Transactional
    void fullUpdateLineupWithPatch() throws Exception {
        // Initialize the database
        insertedLineup = lineupRepository.saveAndFlush(lineup);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the lineup using partial update
        Lineup partialUpdatedLineup = new Lineup();
        partialUpdatedLineup.setId(lineup.getId());

        restLineupMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLineup.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLineup))
            )
            .andExpect(status().isOk());

        // Validate the Lineup in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLineupUpdatableFieldsEquals(partialUpdatedLineup, getPersistedLineup(partialUpdatedLineup));
    }

    @Test
    @Transactional
    void patchNonExistingLineup() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lineup.setId(longCount.incrementAndGet());

        // Create the Lineup
        LineupDTO lineupDTO = lineupMapper.toDto(lineup);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLineupMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, lineupDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(lineupDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Lineup in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchLineup() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lineup.setId(longCount.incrementAndGet());

        // Create the Lineup
        LineupDTO lineupDTO = lineupMapper.toDto(lineup);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLineupMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(lineupDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Lineup in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamLineup() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        lineup.setId(longCount.incrementAndGet());

        // Create the Lineup
        LineupDTO lineupDTO = lineupMapper.toDto(lineup);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLineupMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(lineupDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Lineup in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteLineup() throws Exception {
        // Initialize the database
        insertedLineup = lineupRepository.saveAndFlush(lineup);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the lineup
        restLineupMockMvc
            .perform(delete(ENTITY_API_URL_ID, lineup.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return lineupRepository.count();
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

    protected Lineup getPersistedLineup(Lineup lineup) {
        return lineupRepository.findById(lineup.getId()).orElseThrow();
    }

    protected void assertPersistedLineupToMatchAllProperties(Lineup expectedLineup) {
        assertLineupAllPropertiesEquals(expectedLineup, getPersistedLineup(expectedLineup));
    }

    protected void assertPersistedLineupToMatchUpdatableProperties(Lineup expectedLineup) {
        assertLineupAllUpdatablePropertiesEquals(expectedLineup, getPersistedLineup(expectedLineup));
    }
}
