package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.PredictionAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static com.shalash.escore.web.rest.TestUtil.sameInstant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.Match;
import com.shalash.escore.domain.Prediction;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.User;
import com.shalash.escore.repository.PredictionRepository;
import com.shalash.escore.repository.UserRepository;
import com.shalash.escore.service.dto.PredictionDTO;
import com.shalash.escore.service.mapper.PredictionMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link PredictionResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class PredictionResourceIT {

    private static final ZonedDateTime DEFAULT_VOTED_AT = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
    private static final ZonedDateTime UPDATED_VOTED_AT = ZonedDateTime.now(ZoneId.systemDefault()).withNano(0);
    private static final ZonedDateTime SMALLER_VOTED_AT = ZonedDateTime.ofInstant(Instant.ofEpochMilli(-1L), ZoneOffset.UTC);

    private static final String ENTITY_API_URL = "/api/predictions";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PredictionRepository predictionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PredictionMapper predictionMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPredictionMockMvc;

    private Prediction prediction;

    private Prediction insertedPrediction;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Prediction createEntity() {
        return new Prediction().votedAt(DEFAULT_VOTED_AT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Prediction createUpdatedEntity() {
        return new Prediction().votedAt(UPDATED_VOTED_AT);
    }

    @BeforeEach
    void initTest() {
        prediction = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedPrediction != null) {
            predictionRepository.delete(insertedPrediction);
            insertedPrediction = null;
        }
    }

    @Test
    @Transactional
    void createPrediction() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Prediction
        PredictionDTO predictionDTO = predictionMapper.toDto(prediction);
        var returnedPredictionDTO = om.readValue(
            restPredictionMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(predictionDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PredictionDTO.class
        );

        // Validate the Prediction in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPrediction = predictionMapper.toEntity(returnedPredictionDTO);
        assertPredictionUpdatableFieldsEquals(returnedPrediction, getPersistedPrediction(returnedPrediction));

        insertedPrediction = returnedPrediction;
    }

    @Test
    @Transactional
    void createPredictionWithExistingId() throws Exception {
        // Create the Prediction with an existing ID
        prediction.setId(1L);
        PredictionDTO predictionDTO = predictionMapper.toDto(prediction);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restPredictionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(predictionDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Prediction in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkVotedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        prediction.setVotedAt(null);

        // Create the Prediction, which fails.
        PredictionDTO predictionDTO = predictionMapper.toDto(prediction);

        restPredictionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(predictionDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllPredictions() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        // Get all the predictionList
        restPredictionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(prediction.getId().intValue())))
            .andExpect(jsonPath("$.[*].votedAt").value(hasItem(sameInstant(DEFAULT_VOTED_AT))));
    }

    @Test
    @Transactional
    void getPrediction() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        // Get the prediction
        restPredictionMockMvc
            .perform(get(ENTITY_API_URL_ID, prediction.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(prediction.getId().intValue()))
            .andExpect(jsonPath("$.votedAt").value(sameInstant(DEFAULT_VOTED_AT)));
    }

    @Test
    @Transactional
    void getPredictionsByIdFiltering() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        Long id = prediction.getId();

        defaultPredictionFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultPredictionFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultPredictionFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllPredictionsByVotedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        // Get all the predictionList where votedAt equals to
        defaultPredictionFiltering("votedAt.equals=" + DEFAULT_VOTED_AT, "votedAt.equals=" + UPDATED_VOTED_AT);
    }

    @Test
    @Transactional
    void getAllPredictionsByVotedAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        // Get all the predictionList where votedAt in
        defaultPredictionFiltering("votedAt.in=" + DEFAULT_VOTED_AT + "," + UPDATED_VOTED_AT, "votedAt.in=" + UPDATED_VOTED_AT);
    }

    @Test
    @Transactional
    void getAllPredictionsByVotedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        // Get all the predictionList where votedAt is not null
        defaultPredictionFiltering("votedAt.specified=true", "votedAt.specified=false");
    }

    @Test
    @Transactional
    void getAllPredictionsByVotedAtIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        // Get all the predictionList where votedAt is greater than or equal to
        defaultPredictionFiltering("votedAt.greaterThanOrEqual=" + DEFAULT_VOTED_AT, "votedAt.greaterThanOrEqual=" + UPDATED_VOTED_AT);
    }

    @Test
    @Transactional
    void getAllPredictionsByVotedAtIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        // Get all the predictionList where votedAt is less than or equal to
        defaultPredictionFiltering("votedAt.lessThanOrEqual=" + DEFAULT_VOTED_AT, "votedAt.lessThanOrEqual=" + SMALLER_VOTED_AT);
    }

    @Test
    @Transactional
    void getAllPredictionsByVotedAtIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        // Get all the predictionList where votedAt is less than
        defaultPredictionFiltering("votedAt.lessThan=" + UPDATED_VOTED_AT, "votedAt.lessThan=" + DEFAULT_VOTED_AT);
    }

    @Test
    @Transactional
    void getAllPredictionsByVotedAtIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        // Get all the predictionList where votedAt is greater than
        defaultPredictionFiltering("votedAt.greaterThan=" + SMALLER_VOTED_AT, "votedAt.greaterThan=" + DEFAULT_VOTED_AT);
    }

    @Test
    @Transactional
    void getAllPredictionsByUserIsEqualToSomething() throws Exception {
        User user;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            predictionRepository.saveAndFlush(prediction);
            user = UserResourceIT.createEntity();
        } else {
            user = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(user);
        em.flush();
        prediction.setUser(user);
        predictionRepository.saveAndFlush(prediction);
        Long userId = user.getId();
        // Get all the predictionList where user equals to userId
        defaultPredictionShouldBeFound("userId.equals=" + userId);

        // Get all the predictionList where user equals to (userId + 1)
        defaultPredictionShouldNotBeFound("userId.equals=" + (userId + 1));
    }

    @Test
    @Transactional
    void getAllPredictionsByMatchIsEqualToSomething() throws Exception {
        Match match;
        if (TestUtil.findAll(em, Match.class).isEmpty()) {
            predictionRepository.saveAndFlush(prediction);
            match = MatchResourceIT.createEntity();
        } else {
            match = TestUtil.findAll(em, Match.class).get(0);
        }
        em.persist(match);
        em.flush();
        prediction.setMatch(match);
        predictionRepository.saveAndFlush(prediction);
        Long matchId = match.getId();
        // Get all the predictionList where match equals to matchId
        defaultPredictionShouldBeFound("matchId.equals=" + matchId);

        // Get all the predictionList where match equals to (matchId + 1)
        defaultPredictionShouldNotBeFound("matchId.equals=" + (matchId + 1));
    }

    @Test
    @Transactional
    void getAllPredictionsByTeamIsEqualToSomething() throws Exception {
        Team team;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            predictionRepository.saveAndFlush(prediction);
            team = TeamResourceIT.createEntity();
        } else {
            team = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(team);
        em.flush();
        prediction.setTeam(team);
        predictionRepository.saveAndFlush(prediction);
        Long teamId = team.getId();
        // Get all the predictionList where team equals to teamId
        defaultPredictionShouldBeFound("teamId.equals=" + teamId);

        // Get all the predictionList where team equals to (teamId + 1)
        defaultPredictionShouldNotBeFound("teamId.equals=" + (teamId + 1));
    }

    private void defaultPredictionFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultPredictionShouldBeFound(shouldBeFound);
        defaultPredictionShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultPredictionShouldBeFound(String filter) throws Exception {
        restPredictionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(prediction.getId().intValue())))
            .andExpect(jsonPath("$.[*].votedAt").value(hasItem(sameInstant(DEFAULT_VOTED_AT))));

        // Check, that the count call also returns 1
        restPredictionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultPredictionShouldNotBeFound(String filter) throws Exception {
        restPredictionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restPredictionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingPrediction() throws Exception {
        // Get the prediction
        restPredictionMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPrediction() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the prediction
        Prediction updatedPrediction = predictionRepository.findById(prediction.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPrediction are not directly saved in db
        em.detach(updatedPrediction);
        updatedPrediction.votedAt(UPDATED_VOTED_AT);
        PredictionDTO predictionDTO = predictionMapper.toDto(updatedPrediction);

        restPredictionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, predictionDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(predictionDTO))
            )
            .andExpect(status().isOk());

        // Validate the Prediction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPredictionToMatchAllProperties(updatedPrediction);
    }

    @Test
    @Transactional
    void putNonExistingPrediction() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        prediction.setId(longCount.incrementAndGet());

        // Create the Prediction
        PredictionDTO predictionDTO = predictionMapper.toDto(prediction);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPredictionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, predictionDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(predictionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Prediction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchPrediction() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        prediction.setId(longCount.incrementAndGet());

        // Create the Prediction
        PredictionDTO predictionDTO = predictionMapper.toDto(prediction);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPredictionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(predictionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Prediction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPrediction() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        prediction.setId(longCount.incrementAndGet());

        // Create the Prediction
        PredictionDTO predictionDTO = predictionMapper.toDto(prediction);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPredictionMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(predictionDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Prediction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdatePredictionWithPatch() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the prediction using partial update
        Prediction partialUpdatedPrediction = new Prediction();
        partialUpdatedPrediction.setId(prediction.getId());

        restPredictionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPrediction.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPrediction))
            )
            .andExpect(status().isOk());

        // Validate the Prediction in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPredictionUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedPrediction, prediction),
            getPersistedPrediction(prediction)
        );
    }

    @Test
    @Transactional
    void fullUpdatePredictionWithPatch() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the prediction using partial update
        Prediction partialUpdatedPrediction = new Prediction();
        partialUpdatedPrediction.setId(prediction.getId());

        partialUpdatedPrediction.votedAt(UPDATED_VOTED_AT);

        restPredictionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPrediction.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPrediction))
            )
            .andExpect(status().isOk());

        // Validate the Prediction in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPredictionUpdatableFieldsEquals(partialUpdatedPrediction, getPersistedPrediction(partialUpdatedPrediction));
    }

    @Test
    @Transactional
    void patchNonExistingPrediction() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        prediction.setId(longCount.incrementAndGet());

        // Create the Prediction
        PredictionDTO predictionDTO = predictionMapper.toDto(prediction);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPredictionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, predictionDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(predictionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Prediction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPrediction() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        prediction.setId(longCount.incrementAndGet());

        // Create the Prediction
        PredictionDTO predictionDTO = predictionMapper.toDto(prediction);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPredictionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(predictionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Prediction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPrediction() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        prediction.setId(longCount.incrementAndGet());

        // Create the Prediction
        PredictionDTO predictionDTO = predictionMapper.toDto(prediction);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPredictionMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(predictionDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Prediction in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deletePrediction() throws Exception {
        // Initialize the database
        insertedPrediction = predictionRepository.saveAndFlush(prediction);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the prediction
        restPredictionMockMvc
            .perform(delete(ENTITY_API_URL_ID, prediction.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return predictionRepository.count();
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

    protected Prediction getPersistedPrediction(Prediction prediction) {
        return predictionRepository.findById(prediction.getId()).orElseThrow();
    }

    protected void assertPersistedPredictionToMatchAllProperties(Prediction expectedPrediction) {
        assertPredictionAllPropertiesEquals(expectedPrediction, getPersistedPrediction(expectedPrediction));
    }

    protected void assertPersistedPredictionToMatchUpdatableProperties(Prediction expectedPrediction) {
        assertPredictionAllUpdatablePropertiesEquals(expectedPrediction, getPersistedPrediction(expectedPrediction));
    }
}
