package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.StandingAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.Standing;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.repository.StandingRepository;
import com.shalash.escore.service.dto.StandingDTO;
import com.shalash.escore.service.mapper.StandingMapper;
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
 * Integration tests for the {@link StandingResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class StandingResourceIT {

    private static final Integer DEFAULT_WINS = 1;
    private static final Integer UPDATED_WINS = 2;
    private static final Integer SMALLER_WINS = 1 - 1;

    private static final Integer DEFAULT_LOSSES = 1;
    private static final Integer UPDATED_LOSSES = 2;
    private static final Integer SMALLER_LOSSES = 1 - 1;

    private static final Integer DEFAULT_DRAWS = 1;
    private static final Integer UPDATED_DRAWS = 2;
    private static final Integer SMALLER_DRAWS = 1 - 1;

    private static final Integer DEFAULT_POINTS = 1;
    private static final Integer UPDATED_POINTS = 2;
    private static final Integer SMALLER_POINTS = 1 - 1;

    private static final Integer DEFAULT_POSITION = 1;
    private static final Integer UPDATED_POSITION = 2;
    private static final Integer SMALLER_POSITION = 1 - 1;

    private static final String ENTITY_API_URL = "/api/standings";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private StandingRepository standingRepository;

    @Autowired
    private StandingMapper standingMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restStandingMockMvc;

    private Standing standing;

    private Standing insertedStanding;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Standing createEntity() {
        return new Standing()
            .wins(DEFAULT_WINS)
            .losses(DEFAULT_LOSSES)
            .draws(DEFAULT_DRAWS)
            .points(DEFAULT_POINTS)
            .position(DEFAULT_POSITION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Standing createUpdatedEntity() {
        return new Standing()
            .wins(UPDATED_WINS)
            .losses(UPDATED_LOSSES)
            .draws(UPDATED_DRAWS)
            .points(UPDATED_POINTS)
            .position(UPDATED_POSITION);
    }

    @BeforeEach
    void initTest() {
        standing = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedStanding != null) {
            standingRepository.delete(insertedStanding);
            insertedStanding = null;
        }
    }

    @Test
    @Transactional
    void createStanding() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Standing
        StandingDTO standingDTO = standingMapper.toDto(standing);
        var returnedStandingDTO = om.readValue(
            restStandingMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(standingDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            StandingDTO.class
        );

        // Validate the Standing in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedStanding = standingMapper.toEntity(returnedStandingDTO);
        assertStandingUpdatableFieldsEquals(returnedStanding, getPersistedStanding(returnedStanding));

        insertedStanding = returnedStanding;
    }

    @Test
    @Transactional
    void createStandingWithExistingId() throws Exception {
        // Create the Standing with an existing ID
        standing.setId(1L);
        StandingDTO standingDTO = standingMapper.toDto(standing);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restStandingMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(standingDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Standing in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllStandings() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList
        restStandingMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(standing.getId().intValue())))
            .andExpect(jsonPath("$.[*].wins").value(hasItem(DEFAULT_WINS)))
            .andExpect(jsonPath("$.[*].losses").value(hasItem(DEFAULT_LOSSES)))
            .andExpect(jsonPath("$.[*].draws").value(hasItem(DEFAULT_DRAWS)))
            .andExpect(jsonPath("$.[*].points").value(hasItem(DEFAULT_POINTS)))
            .andExpect(jsonPath("$.[*].position").value(hasItem(DEFAULT_POSITION)));
    }

    @Test
    @Transactional
    void getStanding() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get the standing
        restStandingMockMvc
            .perform(get(ENTITY_API_URL_ID, standing.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(standing.getId().intValue()))
            .andExpect(jsonPath("$.wins").value(DEFAULT_WINS))
            .andExpect(jsonPath("$.losses").value(DEFAULT_LOSSES))
            .andExpect(jsonPath("$.draws").value(DEFAULT_DRAWS))
            .andExpect(jsonPath("$.points").value(DEFAULT_POINTS))
            .andExpect(jsonPath("$.position").value(DEFAULT_POSITION));
    }

    @Test
    @Transactional
    void getStandingsByIdFiltering() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        Long id = standing.getId();

        defaultStandingFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultStandingFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultStandingFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllStandingsByWinsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where wins equals to
        defaultStandingFiltering("wins.equals=" + DEFAULT_WINS, "wins.equals=" + UPDATED_WINS);
    }

    @Test
    @Transactional
    void getAllStandingsByWinsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where wins in
        defaultStandingFiltering("wins.in=" + DEFAULT_WINS + "," + UPDATED_WINS, "wins.in=" + UPDATED_WINS);
    }

    @Test
    @Transactional
    void getAllStandingsByWinsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where wins is not null
        defaultStandingFiltering("wins.specified=true", "wins.specified=false");
    }

    @Test
    @Transactional
    void getAllStandingsByWinsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where wins is greater than or equal to
        defaultStandingFiltering("wins.greaterThanOrEqual=" + DEFAULT_WINS, "wins.greaterThanOrEqual=" + UPDATED_WINS);
    }

    @Test
    @Transactional
    void getAllStandingsByWinsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where wins is less than or equal to
        defaultStandingFiltering("wins.lessThanOrEqual=" + DEFAULT_WINS, "wins.lessThanOrEqual=" + SMALLER_WINS);
    }

    @Test
    @Transactional
    void getAllStandingsByWinsIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where wins is less than
        defaultStandingFiltering("wins.lessThan=" + UPDATED_WINS, "wins.lessThan=" + DEFAULT_WINS);
    }

    @Test
    @Transactional
    void getAllStandingsByWinsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where wins is greater than
        defaultStandingFiltering("wins.greaterThan=" + SMALLER_WINS, "wins.greaterThan=" + DEFAULT_WINS);
    }

    @Test
    @Transactional
    void getAllStandingsByLossesIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where losses equals to
        defaultStandingFiltering("losses.equals=" + DEFAULT_LOSSES, "losses.equals=" + UPDATED_LOSSES);
    }

    @Test
    @Transactional
    void getAllStandingsByLossesIsInShouldWork() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where losses in
        defaultStandingFiltering("losses.in=" + DEFAULT_LOSSES + "," + UPDATED_LOSSES, "losses.in=" + UPDATED_LOSSES);
    }

    @Test
    @Transactional
    void getAllStandingsByLossesIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where losses is not null
        defaultStandingFiltering("losses.specified=true", "losses.specified=false");
    }

    @Test
    @Transactional
    void getAllStandingsByLossesIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where losses is greater than or equal to
        defaultStandingFiltering("losses.greaterThanOrEqual=" + DEFAULT_LOSSES, "losses.greaterThanOrEqual=" + UPDATED_LOSSES);
    }

    @Test
    @Transactional
    void getAllStandingsByLossesIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where losses is less than or equal to
        defaultStandingFiltering("losses.lessThanOrEqual=" + DEFAULT_LOSSES, "losses.lessThanOrEqual=" + SMALLER_LOSSES);
    }

    @Test
    @Transactional
    void getAllStandingsByLossesIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where losses is less than
        defaultStandingFiltering("losses.lessThan=" + UPDATED_LOSSES, "losses.lessThan=" + DEFAULT_LOSSES);
    }

    @Test
    @Transactional
    void getAllStandingsByLossesIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where losses is greater than
        defaultStandingFiltering("losses.greaterThan=" + SMALLER_LOSSES, "losses.greaterThan=" + DEFAULT_LOSSES);
    }

    @Test
    @Transactional
    void getAllStandingsByDrawsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where draws equals to
        defaultStandingFiltering("draws.equals=" + DEFAULT_DRAWS, "draws.equals=" + UPDATED_DRAWS);
    }

    @Test
    @Transactional
    void getAllStandingsByDrawsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where draws in
        defaultStandingFiltering("draws.in=" + DEFAULT_DRAWS + "," + UPDATED_DRAWS, "draws.in=" + UPDATED_DRAWS);
    }

    @Test
    @Transactional
    void getAllStandingsByDrawsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where draws is not null
        defaultStandingFiltering("draws.specified=true", "draws.specified=false");
    }

    @Test
    @Transactional
    void getAllStandingsByDrawsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where draws is greater than or equal to
        defaultStandingFiltering("draws.greaterThanOrEqual=" + DEFAULT_DRAWS, "draws.greaterThanOrEqual=" + UPDATED_DRAWS);
    }

    @Test
    @Transactional
    void getAllStandingsByDrawsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where draws is less than or equal to
        defaultStandingFiltering("draws.lessThanOrEqual=" + DEFAULT_DRAWS, "draws.lessThanOrEqual=" + SMALLER_DRAWS);
    }

    @Test
    @Transactional
    void getAllStandingsByDrawsIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where draws is less than
        defaultStandingFiltering("draws.lessThan=" + UPDATED_DRAWS, "draws.lessThan=" + DEFAULT_DRAWS);
    }

    @Test
    @Transactional
    void getAllStandingsByDrawsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where draws is greater than
        defaultStandingFiltering("draws.greaterThan=" + SMALLER_DRAWS, "draws.greaterThan=" + DEFAULT_DRAWS);
    }

    @Test
    @Transactional
    void getAllStandingsByPointsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where points equals to
        defaultStandingFiltering("points.equals=" + DEFAULT_POINTS, "points.equals=" + UPDATED_POINTS);
    }

    @Test
    @Transactional
    void getAllStandingsByPointsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where points in
        defaultStandingFiltering("points.in=" + DEFAULT_POINTS + "," + UPDATED_POINTS, "points.in=" + UPDATED_POINTS);
    }

    @Test
    @Transactional
    void getAllStandingsByPointsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where points is not null
        defaultStandingFiltering("points.specified=true", "points.specified=false");
    }

    @Test
    @Transactional
    void getAllStandingsByPointsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where points is greater than or equal to
        defaultStandingFiltering("points.greaterThanOrEqual=" + DEFAULT_POINTS, "points.greaterThanOrEqual=" + UPDATED_POINTS);
    }

    @Test
    @Transactional
    void getAllStandingsByPointsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where points is less than or equal to
        defaultStandingFiltering("points.lessThanOrEqual=" + DEFAULT_POINTS, "points.lessThanOrEqual=" + SMALLER_POINTS);
    }

    @Test
    @Transactional
    void getAllStandingsByPointsIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where points is less than
        defaultStandingFiltering("points.lessThan=" + UPDATED_POINTS, "points.lessThan=" + DEFAULT_POINTS);
    }

    @Test
    @Transactional
    void getAllStandingsByPointsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where points is greater than
        defaultStandingFiltering("points.greaterThan=" + SMALLER_POINTS, "points.greaterThan=" + DEFAULT_POINTS);
    }

    @Test
    @Transactional
    void getAllStandingsByPositionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where position equals to
        defaultStandingFiltering("position.equals=" + DEFAULT_POSITION, "position.equals=" + UPDATED_POSITION);
    }

    @Test
    @Transactional
    void getAllStandingsByPositionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where position in
        defaultStandingFiltering("position.in=" + DEFAULT_POSITION + "," + UPDATED_POSITION, "position.in=" + UPDATED_POSITION);
    }

    @Test
    @Transactional
    void getAllStandingsByPositionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where position is not null
        defaultStandingFiltering("position.specified=true", "position.specified=false");
    }

    @Test
    @Transactional
    void getAllStandingsByPositionIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where position is greater than or equal to
        defaultStandingFiltering("position.greaterThanOrEqual=" + DEFAULT_POSITION, "position.greaterThanOrEqual=" + UPDATED_POSITION);
    }

    @Test
    @Transactional
    void getAllStandingsByPositionIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where position is less than or equal to
        defaultStandingFiltering("position.lessThanOrEqual=" + DEFAULT_POSITION, "position.lessThanOrEqual=" + SMALLER_POSITION);
    }

    @Test
    @Transactional
    void getAllStandingsByPositionIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where position is less than
        defaultStandingFiltering("position.lessThan=" + UPDATED_POSITION, "position.lessThan=" + DEFAULT_POSITION);
    }

    @Test
    @Transactional
    void getAllStandingsByPositionIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        // Get all the standingList where position is greater than
        defaultStandingFiltering("position.greaterThan=" + SMALLER_POSITION, "position.greaterThan=" + DEFAULT_POSITION);
    }

    @Test
    @Transactional
    void getAllStandingsByTeamIsEqualToSomething() throws Exception {
        Team team;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            standingRepository.saveAndFlush(standing);
            team = TeamResourceIT.createEntity();
        } else {
            team = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(team);
        em.flush();
        standing.setTeam(team);
        standingRepository.saveAndFlush(standing);
        Long teamId = team.getId();
        // Get all the standingList where team equals to teamId
        defaultStandingShouldBeFound("teamId.equals=" + teamId);

        // Get all the standingList where team equals to (teamId + 1)
        defaultStandingShouldNotBeFound("teamId.equals=" + (teamId + 1));
    }

    @Test
    @Transactional
    void getAllStandingsByTournamentIsEqualToSomething() throws Exception {
        Tournament tournament;
        if (TestUtil.findAll(em, Tournament.class).isEmpty()) {
            standingRepository.saveAndFlush(standing);
            tournament = TournamentResourceIT.createEntity();
        } else {
            tournament = TestUtil.findAll(em, Tournament.class).get(0);
        }
        em.persist(tournament);
        em.flush();
        standing.setTournament(tournament);
        standingRepository.saveAndFlush(standing);
        Long tournamentId = tournament.getId();
        // Get all the standingList where tournament equals to tournamentId
        defaultStandingShouldBeFound("tournamentId.equals=" + tournamentId);

        // Get all the standingList where tournament equals to (tournamentId + 1)
        defaultStandingShouldNotBeFound("tournamentId.equals=" + (tournamentId + 1));
    }

    private void defaultStandingFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultStandingShouldBeFound(shouldBeFound);
        defaultStandingShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultStandingShouldBeFound(String filter) throws Exception {
        restStandingMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(standing.getId().intValue())))
            .andExpect(jsonPath("$.[*].wins").value(hasItem(DEFAULT_WINS)))
            .andExpect(jsonPath("$.[*].losses").value(hasItem(DEFAULT_LOSSES)))
            .andExpect(jsonPath("$.[*].draws").value(hasItem(DEFAULT_DRAWS)))
            .andExpect(jsonPath("$.[*].points").value(hasItem(DEFAULT_POINTS)))
            .andExpect(jsonPath("$.[*].position").value(hasItem(DEFAULT_POSITION)));

        // Check, that the count call also returns 1
        restStandingMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultStandingShouldNotBeFound(String filter) throws Exception {
        restStandingMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restStandingMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingStanding() throws Exception {
        // Get the standing
        restStandingMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingStanding() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the standing
        Standing updatedStanding = standingRepository.findById(standing.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedStanding are not directly saved in db
        em.detach(updatedStanding);
        updatedStanding.wins(UPDATED_WINS).losses(UPDATED_LOSSES).draws(UPDATED_DRAWS).points(UPDATED_POINTS).position(UPDATED_POSITION);
        StandingDTO standingDTO = standingMapper.toDto(updatedStanding);

        restStandingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, standingDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(standingDTO))
            )
            .andExpect(status().isOk());

        // Validate the Standing in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedStandingToMatchAllProperties(updatedStanding);
    }

    @Test
    @Transactional
    void putNonExistingStanding() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        standing.setId(longCount.incrementAndGet());

        // Create the Standing
        StandingDTO standingDTO = standingMapper.toDto(standing);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStandingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, standingDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(standingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Standing in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchStanding() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        standing.setId(longCount.incrementAndGet());

        // Create the Standing
        StandingDTO standingDTO = standingMapper.toDto(standing);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStandingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(standingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Standing in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamStanding() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        standing.setId(longCount.incrementAndGet());

        // Create the Standing
        StandingDTO standingDTO = standingMapper.toDto(standing);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStandingMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(standingDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Standing in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateStandingWithPatch() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the standing using partial update
        Standing partialUpdatedStanding = new Standing();
        partialUpdatedStanding.setId(standing.getId());

        partialUpdatedStanding.draws(UPDATED_DRAWS).points(UPDATED_POINTS);

        restStandingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStanding.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedStanding))
            )
            .andExpect(status().isOk());

        // Validate the Standing in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertStandingUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedStanding, standing), getPersistedStanding(standing));
    }

    @Test
    @Transactional
    void fullUpdateStandingWithPatch() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the standing using partial update
        Standing partialUpdatedStanding = new Standing();
        partialUpdatedStanding.setId(standing.getId());

        partialUpdatedStanding
            .wins(UPDATED_WINS)
            .losses(UPDATED_LOSSES)
            .draws(UPDATED_DRAWS)
            .points(UPDATED_POINTS)
            .position(UPDATED_POSITION);

        restStandingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStanding.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedStanding))
            )
            .andExpect(status().isOk());

        // Validate the Standing in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertStandingUpdatableFieldsEquals(partialUpdatedStanding, getPersistedStanding(partialUpdatedStanding));
    }

    @Test
    @Transactional
    void patchNonExistingStanding() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        standing.setId(longCount.incrementAndGet());

        // Create the Standing
        StandingDTO standingDTO = standingMapper.toDto(standing);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStandingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, standingDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(standingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Standing in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchStanding() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        standing.setId(longCount.incrementAndGet());

        // Create the Standing
        StandingDTO standingDTO = standingMapper.toDto(standing);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStandingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(standingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Standing in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamStanding() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        standing.setId(longCount.incrementAndGet());

        // Create the Standing
        StandingDTO standingDTO = standingMapper.toDto(standing);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStandingMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(standingDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Standing in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteStanding() throws Exception {
        // Initialize the database
        insertedStanding = standingRepository.saveAndFlush(standing);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the standing
        restStandingMockMvc
            .perform(delete(ENTITY_API_URL_ID, standing.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return standingRepository.count();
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

    protected Standing getPersistedStanding(Standing standing) {
        return standingRepository.findById(standing.getId()).orElseThrow();
    }

    protected void assertPersistedStandingToMatchAllProperties(Standing expectedStanding) {
        assertStandingAllPropertiesEquals(expectedStanding, getPersistedStanding(expectedStanding));
    }

    protected void assertPersistedStandingToMatchUpdatableProperties(Standing expectedStanding) {
        assertStandingAllUpdatablePropertiesEquals(expectedStanding, getPersistedStanding(expectedStanding));
    }
}
