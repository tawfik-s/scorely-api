package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.AchievementAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static com.shalash.escore.web.rest.TestUtil.sameInstant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.Achievement;
import com.shalash.escore.domain.Game;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.repository.AchievementRepository;
import com.shalash.escore.service.dto.AchievementDTO;
import com.shalash.escore.service.mapper.AchievementMapper;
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
 * Integration tests for the {@link AchievementResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class AchievementResourceIT {

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGE = "AAAAAAAAAA";
    private static final String UPDATED_IMAGE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final ZonedDateTime DEFAULT_ACHIEVED_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
    private static final ZonedDateTime UPDATED_ACHIEVED_DATE = ZonedDateTime.now(ZoneId.systemDefault()).withNano(0);
    private static final ZonedDateTime SMALLER_ACHIEVED_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(-1L), ZoneOffset.UTC);

    private static final String ENTITY_API_URL = "/api/achievements";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AchievementRepository achievementRepository;

    @Autowired
    private AchievementMapper achievementMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAchievementMockMvc;

    private Achievement achievement;

    private Achievement insertedAchievement;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Achievement createEntity() {
        return new Achievement()
            .title(DEFAULT_TITLE)
            .image(DEFAULT_IMAGE)
            .description(DEFAULT_DESCRIPTION)
            .achievedDate(DEFAULT_ACHIEVED_DATE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Achievement createUpdatedEntity() {
        return new Achievement()
            .title(UPDATED_TITLE)
            .image(UPDATED_IMAGE)
            .description(UPDATED_DESCRIPTION)
            .achievedDate(UPDATED_ACHIEVED_DATE);
    }

    @BeforeEach
    void initTest() {
        achievement = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAchievement != null) {
            achievementRepository.delete(insertedAchievement);
            insertedAchievement = null;
        }
    }

    @Test
    @Transactional
    void createAchievement() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Achievement
        AchievementDTO achievementDTO = achievementMapper.toDto(achievement);
        var returnedAchievementDTO = om.readValue(
            restAchievementMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(achievementDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AchievementDTO.class
        );

        // Validate the Achievement in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAchievement = achievementMapper.toEntity(returnedAchievementDTO);
        assertAchievementUpdatableFieldsEquals(returnedAchievement, getPersistedAchievement(returnedAchievement));

        insertedAchievement = returnedAchievement;
    }

    @Test
    @Transactional
    void createAchievementWithExistingId() throws Exception {
        // Create the Achievement with an existing ID
        achievement.setId(1L);
        AchievementDTO achievementDTO = achievementMapper.toDto(achievement);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAchievementMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(achievementDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Achievement in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTitleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        achievement.setTitle(null);

        // Create the Achievement, which fails.
        AchievementDTO achievementDTO = achievementMapper.toDto(achievement);

        restAchievementMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(achievementDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkAchievedDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        achievement.setAchievedDate(null);

        // Create the Achievement, which fails.
        AchievementDTO achievementDTO = achievementMapper.toDto(achievement);

        restAchievementMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(achievementDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAchievements() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get all the achievementList
        restAchievementMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(achievement.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].image").value(hasItem(DEFAULT_IMAGE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].achievedDate").value(hasItem(sameInstant(DEFAULT_ACHIEVED_DATE))));
    }

    @Test
    @Transactional
    void getAchievement() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get the achievement
        restAchievementMockMvc
            .perform(get(ENTITY_API_URL_ID, achievement.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(achievement.getId().intValue()))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.image").value(DEFAULT_IMAGE))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.achievedDate").value(sameInstant(DEFAULT_ACHIEVED_DATE)));
    }

    @Test
    @Transactional
    void getAchievementsByIdFiltering() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        Long id = achievement.getId();

        defaultAchievementFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAchievementFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAchievementFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAchievementsByTitleIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get all the achievementList where title equals to
        defaultAchievementFiltering("title.equals=" + DEFAULT_TITLE, "title.equals=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllAchievementsByTitleIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get all the achievementList where title in
        defaultAchievementFiltering("title.in=" + DEFAULT_TITLE + "," + UPDATED_TITLE, "title.in=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllAchievementsByTitleIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get all the achievementList where title is not null
        defaultAchievementFiltering("title.specified=true", "title.specified=false");
    }

    @Test
    @Transactional
    void getAllAchievementsByTitleContainsSomething() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get all the achievementList where title contains
        defaultAchievementFiltering("title.contains=" + DEFAULT_TITLE, "title.contains=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllAchievementsByTitleNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get all the achievementList where title does not contain
        defaultAchievementFiltering("title.doesNotContain=" + UPDATED_TITLE, "title.doesNotContain=" + DEFAULT_TITLE);
    }

    @Test
    @Transactional
    void getAllAchievementsByAchievedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get all the achievementList where achievedDate equals to
        defaultAchievementFiltering("achievedDate.equals=" + DEFAULT_ACHIEVED_DATE, "achievedDate.equals=" + UPDATED_ACHIEVED_DATE);
    }

    @Test
    @Transactional
    void getAllAchievementsByAchievedDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get all the achievementList where achievedDate in
        defaultAchievementFiltering(
            "achievedDate.in=" + DEFAULT_ACHIEVED_DATE + "," + UPDATED_ACHIEVED_DATE,
            "achievedDate.in=" + UPDATED_ACHIEVED_DATE
        );
    }

    @Test
    @Transactional
    void getAllAchievementsByAchievedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get all the achievementList where achievedDate is not null
        defaultAchievementFiltering("achievedDate.specified=true", "achievedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllAchievementsByAchievedDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get all the achievementList where achievedDate is greater than or equal to
        defaultAchievementFiltering(
            "achievedDate.greaterThanOrEqual=" + DEFAULT_ACHIEVED_DATE,
            "achievedDate.greaterThanOrEqual=" + UPDATED_ACHIEVED_DATE
        );
    }

    @Test
    @Transactional
    void getAllAchievementsByAchievedDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get all the achievementList where achievedDate is less than or equal to
        defaultAchievementFiltering(
            "achievedDate.lessThanOrEqual=" + DEFAULT_ACHIEVED_DATE,
            "achievedDate.lessThanOrEqual=" + SMALLER_ACHIEVED_DATE
        );
    }

    @Test
    @Transactional
    void getAllAchievementsByAchievedDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get all the achievementList where achievedDate is less than
        defaultAchievementFiltering("achievedDate.lessThan=" + UPDATED_ACHIEVED_DATE, "achievedDate.lessThan=" + DEFAULT_ACHIEVED_DATE);
    }

    @Test
    @Transactional
    void getAllAchievementsByAchievedDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        // Get all the achievementList where achievedDate is greater than
        defaultAchievementFiltering(
            "achievedDate.greaterThan=" + SMALLER_ACHIEVED_DATE,
            "achievedDate.greaterThan=" + DEFAULT_ACHIEVED_DATE
        );
    }

    @Test
    @Transactional
    void getAllAchievementsByTournamentIsEqualToSomething() throws Exception {
        Tournament tournament;
        if (TestUtil.findAll(em, Tournament.class).isEmpty()) {
            achievementRepository.saveAndFlush(achievement);
            tournament = TournamentResourceIT.createEntity();
        } else {
            tournament = TestUtil.findAll(em, Tournament.class).get(0);
        }
        em.persist(tournament);
        em.flush();
        achievement.setTournament(tournament);
        achievementRepository.saveAndFlush(achievement);
        Long tournamentId = tournament.getId();
        // Get all the achievementList where tournament equals to tournamentId
        defaultAchievementShouldBeFound("tournamentId.equals=" + tournamentId);

        // Get all the achievementList where tournament equals to (tournamentId + 1)
        defaultAchievementShouldNotBeFound("tournamentId.equals=" + (tournamentId + 1));
    }

    @Test
    @Transactional
    void getAllAchievementsByGameIsEqualToSomething() throws Exception {
        Game game;
        if (TestUtil.findAll(em, Game.class).isEmpty()) {
            achievementRepository.saveAndFlush(achievement);
            game = GameResourceIT.createEntity();
        } else {
            game = TestUtil.findAll(em, Game.class).get(0);
        }
        em.persist(game);
        em.flush();
        achievement.setGame(game);
        achievementRepository.saveAndFlush(achievement);
        Long gameId = game.getId();
        // Get all the achievementList where game equals to gameId
        defaultAchievementShouldBeFound("gameId.equals=" + gameId);

        // Get all the achievementList where game equals to (gameId + 1)
        defaultAchievementShouldNotBeFound("gameId.equals=" + (gameId + 1));
    }

    @Test
    @Transactional
    void getAllAchievementsByPlayerIsEqualToSomething() throws Exception {
        Player player;
        if (TestUtil.findAll(em, Player.class).isEmpty()) {
            achievementRepository.saveAndFlush(achievement);
            player = PlayerResourceIT.createEntity();
        } else {
            player = TestUtil.findAll(em, Player.class).get(0);
        }
        em.persist(player);
        em.flush();
        achievement.setPlayer(player);
        achievementRepository.saveAndFlush(achievement);
        Long playerId = player.getId();
        // Get all the achievementList where player equals to playerId
        defaultAchievementShouldBeFound("playerId.equals=" + playerId);

        // Get all the achievementList where player equals to (playerId + 1)
        defaultAchievementShouldNotBeFound("playerId.equals=" + (playerId + 1));
    }

    @Test
    @Transactional
    void getAllAchievementsByTeamIsEqualToSomething() throws Exception {
        Team team;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            achievementRepository.saveAndFlush(achievement);
            team = TeamResourceIT.createEntity();
        } else {
            team = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(team);
        em.flush();
        achievement.setTeam(team);
        achievementRepository.saveAndFlush(achievement);
        Long teamId = team.getId();
        // Get all the achievementList where team equals to teamId
        defaultAchievementShouldBeFound("teamId.equals=" + teamId);

        // Get all the achievementList where team equals to (teamId + 1)
        defaultAchievementShouldNotBeFound("teamId.equals=" + (teamId + 1));
    }

    private void defaultAchievementFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAchievementShouldBeFound(shouldBeFound);
        defaultAchievementShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAchievementShouldBeFound(String filter) throws Exception {
        restAchievementMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(achievement.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].image").value(hasItem(DEFAULT_IMAGE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].achievedDate").value(hasItem(sameInstant(DEFAULT_ACHIEVED_DATE))));

        // Check, that the count call also returns 1
        restAchievementMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAchievementShouldNotBeFound(String filter) throws Exception {
        restAchievementMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAchievementMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAchievement() throws Exception {
        // Get the achievement
        restAchievementMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAchievement() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the achievement
        Achievement updatedAchievement = achievementRepository.findById(achievement.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAchievement are not directly saved in db
        em.detach(updatedAchievement);
        updatedAchievement.title(UPDATED_TITLE).image(UPDATED_IMAGE).description(UPDATED_DESCRIPTION).achievedDate(UPDATED_ACHIEVED_DATE);
        AchievementDTO achievementDTO = achievementMapper.toDto(updatedAchievement);

        restAchievementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, achievementDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(achievementDTO))
            )
            .andExpect(status().isOk());

        // Validate the Achievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAchievementToMatchAllProperties(updatedAchievement);
    }

    @Test
    @Transactional
    void putNonExistingAchievement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        achievement.setId(longCount.incrementAndGet());

        // Create the Achievement
        AchievementDTO achievementDTO = achievementMapper.toDto(achievement);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAchievementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, achievementDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(achievementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Achievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAchievement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        achievement.setId(longCount.incrementAndGet());

        // Create the Achievement
        AchievementDTO achievementDTO = achievementMapper.toDto(achievement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAchievementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(achievementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Achievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAchievement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        achievement.setId(longCount.incrementAndGet());

        // Create the Achievement
        AchievementDTO achievementDTO = achievementMapper.toDto(achievement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAchievementMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(achievementDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Achievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAchievementWithPatch() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the achievement using partial update
        Achievement partialUpdatedAchievement = new Achievement();
        partialUpdatedAchievement.setId(achievement.getId());

        partialUpdatedAchievement.image(UPDATED_IMAGE).achievedDate(UPDATED_ACHIEVED_DATE);

        restAchievementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAchievement.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAchievement))
            )
            .andExpect(status().isOk());

        // Validate the Achievement in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAchievementUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedAchievement, achievement),
            getPersistedAchievement(achievement)
        );
    }

    @Test
    @Transactional
    void fullUpdateAchievementWithPatch() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the achievement using partial update
        Achievement partialUpdatedAchievement = new Achievement();
        partialUpdatedAchievement.setId(achievement.getId());

        partialUpdatedAchievement
            .title(UPDATED_TITLE)
            .image(UPDATED_IMAGE)
            .description(UPDATED_DESCRIPTION)
            .achievedDate(UPDATED_ACHIEVED_DATE);

        restAchievementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAchievement.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAchievement))
            )
            .andExpect(status().isOk());

        // Validate the Achievement in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAchievementUpdatableFieldsEquals(partialUpdatedAchievement, getPersistedAchievement(partialUpdatedAchievement));
    }

    @Test
    @Transactional
    void patchNonExistingAchievement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        achievement.setId(longCount.incrementAndGet());

        // Create the Achievement
        AchievementDTO achievementDTO = achievementMapper.toDto(achievement);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAchievementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, achievementDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(achievementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Achievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAchievement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        achievement.setId(longCount.incrementAndGet());

        // Create the Achievement
        AchievementDTO achievementDTO = achievementMapper.toDto(achievement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAchievementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(achievementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Achievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAchievement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        achievement.setId(longCount.incrementAndGet());

        // Create the Achievement
        AchievementDTO achievementDTO = achievementMapper.toDto(achievement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAchievementMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(achievementDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Achievement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAchievement() throws Exception {
        // Initialize the database
        insertedAchievement = achievementRepository.saveAndFlush(achievement);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the achievement
        restAchievementMockMvc
            .perform(delete(ENTITY_API_URL_ID, achievement.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return achievementRepository.count();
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

    protected Achievement getPersistedAchievement(Achievement achievement) {
        return achievementRepository.findById(achievement.getId()).orElseThrow();
    }

    protected void assertPersistedAchievementToMatchAllProperties(Achievement expectedAchievement) {
        assertAchievementAllPropertiesEquals(expectedAchievement, getPersistedAchievement(expectedAchievement));
    }

    protected void assertPersistedAchievementToMatchUpdatableProperties(Achievement expectedAchievement) {
        assertAchievementAllUpdatablePropertiesEquals(expectedAchievement, getPersistedAchievement(expectedAchievement));
    }
}
