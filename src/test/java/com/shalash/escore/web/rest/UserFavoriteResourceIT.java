package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.UserFavoriteAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static com.shalash.escore.web.rest.TestUtil.sameInstant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.Game;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.domain.User;
import com.shalash.escore.domain.UserFavorite;
import com.shalash.escore.domain.enumeration.FavoriteType;
import com.shalash.escore.repository.UserFavoriteRepository;
import com.shalash.escore.repository.UserRepository;
import com.shalash.escore.service.dto.UserFavoriteDTO;
import com.shalash.escore.service.mapper.UserFavoriteMapper;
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
 * Integration tests for the {@link UserFavoriteResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class UserFavoriteResourceIT {

    private static final FavoriteType DEFAULT_FAVORITE_TYPE = FavoriteType.PLAYER;
    private static final FavoriteType UPDATED_FAVORITE_TYPE = FavoriteType.TEAM;

    private static final Long DEFAULT_ENTITY_ID = 1L;
    private static final Long UPDATED_ENTITY_ID = 2L;
    private static final Long SMALLER_ENTITY_ID = 1L - 1L;

    private static final String DEFAULT_ENTITY_TYPE = "AAAAAAAAAA";
    private static final String UPDATED_ENTITY_TYPE = "BBBBBBBBBB";

    private static final ZonedDateTime DEFAULT_ADDED_AT = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
    private static final ZonedDateTime UPDATED_ADDED_AT = ZonedDateTime.now(ZoneId.systemDefault()).withNano(0);
    private static final ZonedDateTime SMALLER_ADDED_AT = ZonedDateTime.ofInstant(Instant.ofEpochMilli(-1L), ZoneOffset.UTC);

    private static final String ENTITY_API_URL = "/api/user-favorites";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private UserFavoriteRepository userFavoriteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserFavoriteMapper userFavoriteMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restUserFavoriteMockMvc;

    private UserFavorite userFavorite;

    private UserFavorite insertedUserFavorite;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserFavorite createEntity() {
        return new UserFavorite()
            .favoriteType(DEFAULT_FAVORITE_TYPE)
            .entityId(DEFAULT_ENTITY_ID)
            .entityType(DEFAULT_ENTITY_TYPE)
            .addedAt(DEFAULT_ADDED_AT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserFavorite createUpdatedEntity() {
        return new UserFavorite()
            .favoriteType(UPDATED_FAVORITE_TYPE)
            .entityId(UPDATED_ENTITY_ID)
            .entityType(UPDATED_ENTITY_TYPE)
            .addedAt(UPDATED_ADDED_AT);
    }

    @BeforeEach
    void initTest() {
        userFavorite = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedUserFavorite != null) {
            userFavoriteRepository.delete(insertedUserFavorite);
            insertedUserFavorite = null;
        }
    }

    @Test
    @Transactional
    void createUserFavorite() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the UserFavorite
        UserFavoriteDTO userFavoriteDTO = userFavoriteMapper.toDto(userFavorite);
        var returnedUserFavoriteDTO = om.readValue(
            restUserFavoriteMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userFavoriteDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UserFavoriteDTO.class
        );

        // Validate the UserFavorite in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedUserFavorite = userFavoriteMapper.toEntity(returnedUserFavoriteDTO);
        assertUserFavoriteUpdatableFieldsEquals(returnedUserFavorite, getPersistedUserFavorite(returnedUserFavorite));

        insertedUserFavorite = returnedUserFavorite;
    }

    @Test
    @Transactional
    void createUserFavoriteWithExistingId() throws Exception {
        // Create the UserFavorite with an existing ID
        userFavorite.setId(1L);
        UserFavoriteDTO userFavoriteDTO = userFavoriteMapper.toDto(userFavorite);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restUserFavoriteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userFavoriteDTO)))
            .andExpect(status().isBadRequest());

        // Validate the UserFavorite in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkFavoriteTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        userFavorite.setFavoriteType(null);

        // Create the UserFavorite, which fails.
        UserFavoriteDTO userFavoriteDTO = userFavoriteMapper.toDto(userFavorite);

        restUserFavoriteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userFavoriteDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEntityIdIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        userFavorite.setEntityId(null);

        // Create the UserFavorite, which fails.
        UserFavoriteDTO userFavoriteDTO = userFavoriteMapper.toDto(userFavorite);

        restUserFavoriteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userFavoriteDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEntityTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        userFavorite.setEntityType(null);

        // Create the UserFavorite, which fails.
        UserFavoriteDTO userFavoriteDTO = userFavoriteMapper.toDto(userFavorite);

        restUserFavoriteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userFavoriteDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkAddedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        userFavorite.setAddedAt(null);

        // Create the UserFavorite, which fails.
        UserFavoriteDTO userFavoriteDTO = userFavoriteMapper.toDto(userFavorite);

        restUserFavoriteMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userFavoriteDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllUserFavorites() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList
        restUserFavoriteMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(userFavorite.getId().intValue())))
            .andExpect(jsonPath("$.[*].favoriteType").value(hasItem(DEFAULT_FAVORITE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].entityId").value(hasItem(DEFAULT_ENTITY_ID.intValue())))
            .andExpect(jsonPath("$.[*].entityType").value(hasItem(DEFAULT_ENTITY_TYPE)))
            .andExpect(jsonPath("$.[*].addedAt").value(hasItem(sameInstant(DEFAULT_ADDED_AT))));
    }

    @Test
    @Transactional
    void getUserFavorite() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get the userFavorite
        restUserFavoriteMockMvc
            .perform(get(ENTITY_API_URL_ID, userFavorite.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(userFavorite.getId().intValue()))
            .andExpect(jsonPath("$.favoriteType").value(DEFAULT_FAVORITE_TYPE.toString()))
            .andExpect(jsonPath("$.entityId").value(DEFAULT_ENTITY_ID.intValue()))
            .andExpect(jsonPath("$.entityType").value(DEFAULT_ENTITY_TYPE))
            .andExpect(jsonPath("$.addedAt").value(sameInstant(DEFAULT_ADDED_AT)));
    }

    @Test
    @Transactional
    void getUserFavoritesByIdFiltering() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        Long id = userFavorite.getId();

        defaultUserFavoriteFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultUserFavoriteFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultUserFavoriteFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByFavoriteTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where favoriteType equals to
        defaultUserFavoriteFiltering("favoriteType.equals=" + DEFAULT_FAVORITE_TYPE, "favoriteType.equals=" + UPDATED_FAVORITE_TYPE);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByFavoriteTypeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where favoriteType in
        defaultUserFavoriteFiltering(
            "favoriteType.in=" + DEFAULT_FAVORITE_TYPE + "," + UPDATED_FAVORITE_TYPE,
            "favoriteType.in=" + UPDATED_FAVORITE_TYPE
        );
    }

    @Test
    @Transactional
    void getAllUserFavoritesByFavoriteTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where favoriteType is not null
        defaultUserFavoriteFiltering("favoriteType.specified=true", "favoriteType.specified=false");
    }

    @Test
    @Transactional
    void getAllUserFavoritesByEntityIdIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where entityId equals to
        defaultUserFavoriteFiltering("entityId.equals=" + DEFAULT_ENTITY_ID, "entityId.equals=" + UPDATED_ENTITY_ID);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByEntityIdIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where entityId in
        defaultUserFavoriteFiltering("entityId.in=" + DEFAULT_ENTITY_ID + "," + UPDATED_ENTITY_ID, "entityId.in=" + UPDATED_ENTITY_ID);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByEntityIdIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where entityId is not null
        defaultUserFavoriteFiltering("entityId.specified=true", "entityId.specified=false");
    }

    @Test
    @Transactional
    void getAllUserFavoritesByEntityIdIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where entityId is greater than or equal to
        defaultUserFavoriteFiltering(
            "entityId.greaterThanOrEqual=" + DEFAULT_ENTITY_ID,
            "entityId.greaterThanOrEqual=" + UPDATED_ENTITY_ID
        );
    }

    @Test
    @Transactional
    void getAllUserFavoritesByEntityIdIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where entityId is less than or equal to
        defaultUserFavoriteFiltering("entityId.lessThanOrEqual=" + DEFAULT_ENTITY_ID, "entityId.lessThanOrEqual=" + SMALLER_ENTITY_ID);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByEntityIdIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where entityId is less than
        defaultUserFavoriteFiltering("entityId.lessThan=" + UPDATED_ENTITY_ID, "entityId.lessThan=" + DEFAULT_ENTITY_ID);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByEntityIdIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where entityId is greater than
        defaultUserFavoriteFiltering("entityId.greaterThan=" + SMALLER_ENTITY_ID, "entityId.greaterThan=" + DEFAULT_ENTITY_ID);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByEntityTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where entityType equals to
        defaultUserFavoriteFiltering("entityType.equals=" + DEFAULT_ENTITY_TYPE, "entityType.equals=" + UPDATED_ENTITY_TYPE);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByEntityTypeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where entityType in
        defaultUserFavoriteFiltering(
            "entityType.in=" + DEFAULT_ENTITY_TYPE + "," + UPDATED_ENTITY_TYPE,
            "entityType.in=" + UPDATED_ENTITY_TYPE
        );
    }

    @Test
    @Transactional
    void getAllUserFavoritesByEntityTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where entityType is not null
        defaultUserFavoriteFiltering("entityType.specified=true", "entityType.specified=false");
    }

    @Test
    @Transactional
    void getAllUserFavoritesByEntityTypeContainsSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where entityType contains
        defaultUserFavoriteFiltering("entityType.contains=" + DEFAULT_ENTITY_TYPE, "entityType.contains=" + UPDATED_ENTITY_TYPE);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByEntityTypeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where entityType does not contain
        defaultUserFavoriteFiltering(
            "entityType.doesNotContain=" + UPDATED_ENTITY_TYPE,
            "entityType.doesNotContain=" + DEFAULT_ENTITY_TYPE
        );
    }

    @Test
    @Transactional
    void getAllUserFavoritesByAddedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where addedAt equals to
        defaultUserFavoriteFiltering("addedAt.equals=" + DEFAULT_ADDED_AT, "addedAt.equals=" + UPDATED_ADDED_AT);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByAddedAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where addedAt in
        defaultUserFavoriteFiltering("addedAt.in=" + DEFAULT_ADDED_AT + "," + UPDATED_ADDED_AT, "addedAt.in=" + UPDATED_ADDED_AT);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByAddedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where addedAt is not null
        defaultUserFavoriteFiltering("addedAt.specified=true", "addedAt.specified=false");
    }

    @Test
    @Transactional
    void getAllUserFavoritesByAddedAtIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where addedAt is greater than or equal to
        defaultUserFavoriteFiltering("addedAt.greaterThanOrEqual=" + DEFAULT_ADDED_AT, "addedAt.greaterThanOrEqual=" + UPDATED_ADDED_AT);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByAddedAtIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where addedAt is less than or equal to
        defaultUserFavoriteFiltering("addedAt.lessThanOrEqual=" + DEFAULT_ADDED_AT, "addedAt.lessThanOrEqual=" + SMALLER_ADDED_AT);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByAddedAtIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where addedAt is less than
        defaultUserFavoriteFiltering("addedAt.lessThan=" + UPDATED_ADDED_AT, "addedAt.lessThan=" + DEFAULT_ADDED_AT);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByAddedAtIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        // Get all the userFavoriteList where addedAt is greater than
        defaultUserFavoriteFiltering("addedAt.greaterThan=" + SMALLER_ADDED_AT, "addedAt.greaterThan=" + DEFAULT_ADDED_AT);
    }

    @Test
    @Transactional
    void getAllUserFavoritesByUserIsEqualToSomething() throws Exception {
        User user;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            userFavoriteRepository.saveAndFlush(userFavorite);
            user = UserResourceIT.createEntity();
        } else {
            user = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(user);
        em.flush();
        userFavorite.setUser(user);
        userFavoriteRepository.saveAndFlush(userFavorite);
        Long userId = user.getId();
        // Get all the userFavoriteList where user equals to userId
        defaultUserFavoriteShouldBeFound("userId.equals=" + userId);

        // Get all the userFavoriteList where user equals to (userId + 1)
        defaultUserFavoriteShouldNotBeFound("userId.equals=" + (userId + 1));
    }

    @Test
    @Transactional
    void getAllUserFavoritesByTeamIsEqualToSomething() throws Exception {
        Team team;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            userFavoriteRepository.saveAndFlush(userFavorite);
            team = TeamResourceIT.createEntity();
        } else {
            team = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(team);
        em.flush();
        userFavorite.setTeam(team);
        userFavoriteRepository.saveAndFlush(userFavorite);
        Long teamId = team.getId();
        // Get all the userFavoriteList where team equals to teamId
        defaultUserFavoriteShouldBeFound("teamId.equals=" + teamId);

        // Get all the userFavoriteList where team equals to (teamId + 1)
        defaultUserFavoriteShouldNotBeFound("teamId.equals=" + (teamId + 1));
    }

    @Test
    @Transactional
    void getAllUserFavoritesByPlayerIsEqualToSomething() throws Exception {
        Player player;
        if (TestUtil.findAll(em, Player.class).isEmpty()) {
            userFavoriteRepository.saveAndFlush(userFavorite);
            player = PlayerResourceIT.createEntity();
        } else {
            player = TestUtil.findAll(em, Player.class).get(0);
        }
        em.persist(player);
        em.flush();
        userFavorite.setPlayer(player);
        userFavoriteRepository.saveAndFlush(userFavorite);
        Long playerId = player.getId();
        // Get all the userFavoriteList where player equals to playerId
        defaultUserFavoriteShouldBeFound("playerId.equals=" + playerId);

        // Get all the userFavoriteList where player equals to (playerId + 1)
        defaultUserFavoriteShouldNotBeFound("playerId.equals=" + (playerId + 1));
    }

    @Test
    @Transactional
    void getAllUserFavoritesByGameIsEqualToSomething() throws Exception {
        Game game;
        if (TestUtil.findAll(em, Game.class).isEmpty()) {
            userFavoriteRepository.saveAndFlush(userFavorite);
            game = GameResourceIT.createEntity();
        } else {
            game = TestUtil.findAll(em, Game.class).get(0);
        }
        em.persist(game);
        em.flush();
        userFavorite.setGame(game);
        userFavoriteRepository.saveAndFlush(userFavorite);
        Long gameId = game.getId();
        // Get all the userFavoriteList where game equals to gameId
        defaultUserFavoriteShouldBeFound("gameId.equals=" + gameId);

        // Get all the userFavoriteList where game equals to (gameId + 1)
        defaultUserFavoriteShouldNotBeFound("gameId.equals=" + (gameId + 1));
    }

    @Test
    @Transactional
    void getAllUserFavoritesByTournamentIsEqualToSomething() throws Exception {
        Tournament tournament;
        if (TestUtil.findAll(em, Tournament.class).isEmpty()) {
            userFavoriteRepository.saveAndFlush(userFavorite);
            tournament = TournamentResourceIT.createEntity();
        } else {
            tournament = TestUtil.findAll(em, Tournament.class).get(0);
        }
        em.persist(tournament);
        em.flush();
        userFavorite.setTournament(tournament);
        userFavoriteRepository.saveAndFlush(userFavorite);
        Long tournamentId = tournament.getId();
        // Get all the userFavoriteList where tournament equals to tournamentId
        defaultUserFavoriteShouldBeFound("tournamentId.equals=" + tournamentId);

        // Get all the userFavoriteList where tournament equals to (tournamentId + 1)
        defaultUserFavoriteShouldNotBeFound("tournamentId.equals=" + (tournamentId + 1));
    }

    private void defaultUserFavoriteFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultUserFavoriteShouldBeFound(shouldBeFound);
        defaultUserFavoriteShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultUserFavoriteShouldBeFound(String filter) throws Exception {
        restUserFavoriteMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(userFavorite.getId().intValue())))
            .andExpect(jsonPath("$.[*].favoriteType").value(hasItem(DEFAULT_FAVORITE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].entityId").value(hasItem(DEFAULT_ENTITY_ID.intValue())))
            .andExpect(jsonPath("$.[*].entityType").value(hasItem(DEFAULT_ENTITY_TYPE)))
            .andExpect(jsonPath("$.[*].addedAt").value(hasItem(sameInstant(DEFAULT_ADDED_AT))));

        // Check, that the count call also returns 1
        restUserFavoriteMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultUserFavoriteShouldNotBeFound(String filter) throws Exception {
        restUserFavoriteMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restUserFavoriteMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingUserFavorite() throws Exception {
        // Get the userFavorite
        restUserFavoriteMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingUserFavorite() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userFavorite
        UserFavorite updatedUserFavorite = userFavoriteRepository.findById(userFavorite.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedUserFavorite are not directly saved in db
        em.detach(updatedUserFavorite);
        updatedUserFavorite
            .favoriteType(UPDATED_FAVORITE_TYPE)
            .entityId(UPDATED_ENTITY_ID)
            .entityType(UPDATED_ENTITY_TYPE)
            .addedAt(UPDATED_ADDED_AT);
        UserFavoriteDTO userFavoriteDTO = userFavoriteMapper.toDto(updatedUserFavorite);

        restUserFavoriteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userFavoriteDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userFavoriteDTO))
            )
            .andExpect(status().isOk());

        // Validate the UserFavorite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedUserFavoriteToMatchAllProperties(updatedUserFavorite);
    }

    @Test
    @Transactional
    void putNonExistingUserFavorite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userFavorite.setId(longCount.incrementAndGet());

        // Create the UserFavorite
        UserFavoriteDTO userFavoriteDTO = userFavoriteMapper.toDto(userFavorite);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserFavoriteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, userFavoriteDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userFavoriteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserFavorite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchUserFavorite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userFavorite.setId(longCount.incrementAndGet());

        // Create the UserFavorite
        UserFavoriteDTO userFavoriteDTO = userFavoriteMapper.toDto(userFavorite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserFavoriteMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userFavoriteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserFavorite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamUserFavorite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userFavorite.setId(longCount.incrementAndGet());

        // Create the UserFavorite
        UserFavoriteDTO userFavoriteDTO = userFavoriteMapper.toDto(userFavorite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserFavoriteMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userFavoriteDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserFavorite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateUserFavoriteWithPatch() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userFavorite using partial update
        UserFavorite partialUpdatedUserFavorite = new UserFavorite();
        partialUpdatedUserFavorite.setId(userFavorite.getId());

        partialUpdatedUserFavorite.favoriteType(UPDATED_FAVORITE_TYPE);

        restUserFavoriteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserFavorite.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUserFavorite))
            )
            .andExpect(status().isOk());

        // Validate the UserFavorite in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserFavoriteUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedUserFavorite, userFavorite),
            getPersistedUserFavorite(userFavorite)
        );
    }

    @Test
    @Transactional
    void fullUpdateUserFavoriteWithPatch() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userFavorite using partial update
        UserFavorite partialUpdatedUserFavorite = new UserFavorite();
        partialUpdatedUserFavorite.setId(userFavorite.getId());

        partialUpdatedUserFavorite
            .favoriteType(UPDATED_FAVORITE_TYPE)
            .entityId(UPDATED_ENTITY_ID)
            .entityType(UPDATED_ENTITY_TYPE)
            .addedAt(UPDATED_ADDED_AT);

        restUserFavoriteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUserFavorite.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUserFavorite))
            )
            .andExpect(status().isOk());

        // Validate the UserFavorite in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserFavoriteUpdatableFieldsEquals(partialUpdatedUserFavorite, getPersistedUserFavorite(partialUpdatedUserFavorite));
    }

    @Test
    @Transactional
    void patchNonExistingUserFavorite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userFavorite.setId(longCount.incrementAndGet());

        // Create the UserFavorite
        UserFavoriteDTO userFavoriteDTO = userFavoriteMapper.toDto(userFavorite);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserFavoriteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, userFavoriteDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(userFavoriteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserFavorite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchUserFavorite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userFavorite.setId(longCount.incrementAndGet());

        // Create the UserFavorite
        UserFavoriteDTO userFavoriteDTO = userFavoriteMapper.toDto(userFavorite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserFavoriteMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(userFavoriteDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the UserFavorite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamUserFavorite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        userFavorite.setId(longCount.incrementAndGet());

        // Create the UserFavorite
        UserFavoriteDTO userFavoriteDTO = userFavoriteMapper.toDto(userFavorite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserFavoriteMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(userFavoriteDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the UserFavorite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteUserFavorite() throws Exception {
        // Initialize the database
        insertedUserFavorite = userFavoriteRepository.saveAndFlush(userFavorite);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the userFavorite
        restUserFavoriteMockMvc
            .perform(delete(ENTITY_API_URL_ID, userFavorite.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return userFavoriteRepository.count();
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

    protected UserFavorite getPersistedUserFavorite(UserFavorite userFavorite) {
        return userFavoriteRepository.findById(userFavorite.getId()).orElseThrow();
    }

    protected void assertPersistedUserFavoriteToMatchAllProperties(UserFavorite expectedUserFavorite) {
        assertUserFavoriteAllPropertiesEquals(expectedUserFavorite, getPersistedUserFavorite(expectedUserFavorite));
    }

    protected void assertPersistedUserFavoriteToMatchUpdatableProperties(UserFavorite expectedUserFavorite) {
        assertUserFavoriteAllUpdatablePropertiesEquals(expectedUserFavorite, getPersistedUserFavorite(expectedUserFavorite));
    }
}
