package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.PlayerAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static com.shalash.escore.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.Country;
import com.shalash.escore.domain.Game;
import com.shalash.escore.domain.Lineup;
import com.shalash.escore.domain.News;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.repository.PlayerRepository;
import com.shalash.escore.service.PlayerService;
import com.shalash.escore.service.dto.PlayerDTO;
import com.shalash.escore.service.mapper.PlayerMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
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
 * Integration tests for the {@link PlayerResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class PlayerResourceIT {

    private static final String DEFAULT_FIRST_NAME = "AAAAAAAAAA";
    private static final String UPDATED_FIRST_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_LAST_NAME = "AAAAAAAAAA";
    private static final String UPDATED_LAST_NAME = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_BIRTH_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_BIRTH_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_BIRTH_DATE = LocalDate.ofEpochDay(-1L);

    private static final String DEFAULT_NATIONALITY = "AAAAAAAAAA";
    private static final String UPDATED_NATIONALITY = "BBBBBBBBBB";

    private static final String DEFAULT_PHOTO = "AAAAAAAAAA";
    private static final String UPDATED_PHOTO = "BBBBBBBBBB";

    private static final String DEFAULT_PHOTO_DARK = "AAAAAAAAAA";
    private static final String UPDATED_PHOTO_DARK = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGES = "AAAAAAAAAA";
    private static final String UPDATED_IMAGES = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGES_DARK = "AAAAAAAAAA";
    private static final String UPDATED_IMAGES_DARK = "BBBBBBBBBB";

    private static final String DEFAULT_SOCIAL_LINK = "AAAAAAAAAA";
    private static final String UPDATED_SOCIAL_LINK = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_TOTAL_EARNINGS = new BigDecimal(1);
    private static final BigDecimal UPDATED_TOTAL_EARNINGS = new BigDecimal(2);
    private static final BigDecimal SMALLER_TOTAL_EARNINGS = new BigDecimal(1 - 1);

    private static final String DEFAULT_MAIN_GAME = "AAAAAAAAAA";
    private static final String UPDATED_MAIN_GAME = "BBBBBBBBBB";

    private static final Integer DEFAULT_NUMBER_OF_ACHIEVEMENTS = 1;
    private static final Integer UPDATED_NUMBER_OF_ACHIEVEMENTS = 2;
    private static final Integer SMALLER_NUMBER_OF_ACHIEVEMENTS = 1 - 1;

    private static final BigDecimal DEFAULT_MARKET_VALUE = new BigDecimal(1);
    private static final BigDecimal UPDATED_MARKET_VALUE = new BigDecimal(2);
    private static final BigDecimal SMALLER_MARKET_VALUE = new BigDecimal(1 - 1);

    private static final Integer DEFAULT_WORLD_RANKING = 1;
    private static final Integer UPDATED_WORLD_RANKING = 2;
    private static final Integer SMALLER_WORLD_RANKING = 1 - 1;

    private static final String ENTITY_API_URL = "/api/players";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PlayerRepository playerRepository;

    @Mock
    private PlayerRepository playerRepositoryMock;

    @Autowired
    private PlayerMapper playerMapper;

    @Mock
    private PlayerService playerServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPlayerMockMvc;

    private Player player;

    private Player insertedPlayer;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Player createEntity() {
        return new Player()
            .firstName(DEFAULT_FIRST_NAME)
            .lastName(DEFAULT_LAST_NAME)
            .birthDate(DEFAULT_BIRTH_DATE)
            .nationality(DEFAULT_NATIONALITY)
            .photo(DEFAULT_PHOTO)
            .photoDark(DEFAULT_PHOTO_DARK)
            .images(DEFAULT_IMAGES)
            .imagesDark(DEFAULT_IMAGES_DARK)
            .socialLink(DEFAULT_SOCIAL_LINK)
            .totalEarnings(DEFAULT_TOTAL_EARNINGS)
            .mainGame(DEFAULT_MAIN_GAME)
            .numberOfAchievements(DEFAULT_NUMBER_OF_ACHIEVEMENTS)
            .marketValue(DEFAULT_MARKET_VALUE)
            .worldRanking(DEFAULT_WORLD_RANKING);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Player createUpdatedEntity() {
        return new Player()
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .birthDate(UPDATED_BIRTH_DATE)
            .nationality(UPDATED_NATIONALITY)
            .photo(UPDATED_PHOTO)
            .photoDark(UPDATED_PHOTO_DARK)
            .images(UPDATED_IMAGES)
            .imagesDark(UPDATED_IMAGES_DARK)
            .socialLink(UPDATED_SOCIAL_LINK)
            .totalEarnings(UPDATED_TOTAL_EARNINGS)
            .mainGame(UPDATED_MAIN_GAME)
            .numberOfAchievements(UPDATED_NUMBER_OF_ACHIEVEMENTS)
            .marketValue(UPDATED_MARKET_VALUE)
            .worldRanking(UPDATED_WORLD_RANKING);
    }

    @BeforeEach
    void initTest() {
        player = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedPlayer != null) {
            playerRepository.delete(insertedPlayer);
            insertedPlayer = null;
        }
    }

    @Test
    @Transactional
    void createPlayer() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Player
        PlayerDTO playerDTO = playerMapper.toDto(player);
        var returnedPlayerDTO = om.readValue(
            restPlayerMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(playerDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PlayerDTO.class
        );

        // Validate the Player in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPlayer = playerMapper.toEntity(returnedPlayerDTO);
        assertPlayerUpdatableFieldsEquals(returnedPlayer, getPersistedPlayer(returnedPlayer));

        insertedPlayer = returnedPlayer;
    }

    @Test
    @Transactional
    void createPlayerWithExistingId() throws Exception {
        // Create the Player with an existing ID
        player.setId(1L);
        PlayerDTO playerDTO = playerMapper.toDto(player);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restPlayerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(playerDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Player in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkFirstNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        player.setFirstName(null);

        // Create the Player, which fails.
        PlayerDTO playerDTO = playerMapper.toDto(player);

        restPlayerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(playerDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkLastNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        player.setLastName(null);

        // Create the Player, which fails.
        PlayerDTO playerDTO = playerMapper.toDto(player);

        restPlayerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(playerDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNationalityIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        player.setNationality(null);

        // Create the Player, which fails.
        PlayerDTO playerDTO = playerMapper.toDto(player);

        restPlayerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(playerDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllPlayers() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList
        restPlayerMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(player.getId().intValue())))
            .andExpect(jsonPath("$.[*].firstName").value(hasItem(DEFAULT_FIRST_NAME)))
            .andExpect(jsonPath("$.[*].lastName").value(hasItem(DEFAULT_LAST_NAME)))
            .andExpect(jsonPath("$.[*].birthDate").value(hasItem(DEFAULT_BIRTH_DATE.toString())))
            .andExpect(jsonPath("$.[*].nationality").value(hasItem(DEFAULT_NATIONALITY)))
            .andExpect(jsonPath("$.[*].photo").value(hasItem(DEFAULT_PHOTO)))
            .andExpect(jsonPath("$.[*].photoDark").value(hasItem(DEFAULT_PHOTO_DARK)))
            .andExpect(jsonPath("$.[*].images").value(hasItem(DEFAULT_IMAGES)))
            .andExpect(jsonPath("$.[*].imagesDark").value(hasItem(DEFAULT_IMAGES_DARK)))
            .andExpect(jsonPath("$.[*].socialLink").value(hasItem(DEFAULT_SOCIAL_LINK)))
            .andExpect(jsonPath("$.[*].totalEarnings").value(hasItem(sameNumber(DEFAULT_TOTAL_EARNINGS))))
            .andExpect(jsonPath("$.[*].mainGame").value(hasItem(DEFAULT_MAIN_GAME)))
            .andExpect(jsonPath("$.[*].numberOfAchievements").value(hasItem(DEFAULT_NUMBER_OF_ACHIEVEMENTS)))
            .andExpect(jsonPath("$.[*].marketValue").value(hasItem(sameNumber(DEFAULT_MARKET_VALUE))))
            .andExpect(jsonPath("$.[*].worldRanking").value(hasItem(DEFAULT_WORLD_RANKING)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPlayersWithEagerRelationshipsIsEnabled() throws Exception {
        when(playerServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPlayerMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(playerServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPlayersWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(playerServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPlayerMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(playerRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getPlayer() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get the player
        restPlayerMockMvc
            .perform(get(ENTITY_API_URL_ID, player.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(player.getId().intValue()))
            .andExpect(jsonPath("$.firstName").value(DEFAULT_FIRST_NAME))
            .andExpect(jsonPath("$.lastName").value(DEFAULT_LAST_NAME))
            .andExpect(jsonPath("$.birthDate").value(DEFAULT_BIRTH_DATE.toString()))
            .andExpect(jsonPath("$.nationality").value(DEFAULT_NATIONALITY))
            .andExpect(jsonPath("$.photo").value(DEFAULT_PHOTO))
            .andExpect(jsonPath("$.photoDark").value(DEFAULT_PHOTO_DARK))
            .andExpect(jsonPath("$.images").value(DEFAULT_IMAGES))
            .andExpect(jsonPath("$.imagesDark").value(DEFAULT_IMAGES_DARK))
            .andExpect(jsonPath("$.socialLink").value(DEFAULT_SOCIAL_LINK))
            .andExpect(jsonPath("$.totalEarnings").value(sameNumber(DEFAULT_TOTAL_EARNINGS)))
            .andExpect(jsonPath("$.mainGame").value(DEFAULT_MAIN_GAME))
            .andExpect(jsonPath("$.numberOfAchievements").value(DEFAULT_NUMBER_OF_ACHIEVEMENTS))
            .andExpect(jsonPath("$.marketValue").value(sameNumber(DEFAULT_MARKET_VALUE)))
            .andExpect(jsonPath("$.worldRanking").value(DEFAULT_WORLD_RANKING));
    }

    @Test
    @Transactional
    void getPlayersByIdFiltering() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        Long id = player.getId();

        defaultPlayerFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultPlayerFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultPlayerFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllPlayersByFirstNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where firstName equals to
        defaultPlayerFiltering("firstName.equals=" + DEFAULT_FIRST_NAME, "firstName.equals=" + UPDATED_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllPlayersByFirstNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where firstName in
        defaultPlayerFiltering("firstName.in=" + DEFAULT_FIRST_NAME + "," + UPDATED_FIRST_NAME, "firstName.in=" + UPDATED_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllPlayersByFirstNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where firstName is not null
        defaultPlayerFiltering("firstName.specified=true", "firstName.specified=false");
    }

    @Test
    @Transactional
    void getAllPlayersByFirstNameContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where firstName contains
        defaultPlayerFiltering("firstName.contains=" + DEFAULT_FIRST_NAME, "firstName.contains=" + UPDATED_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllPlayersByFirstNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where firstName does not contain
        defaultPlayerFiltering("firstName.doesNotContain=" + UPDATED_FIRST_NAME, "firstName.doesNotContain=" + DEFAULT_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllPlayersByLastNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where lastName equals to
        defaultPlayerFiltering("lastName.equals=" + DEFAULT_LAST_NAME, "lastName.equals=" + UPDATED_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllPlayersByLastNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where lastName in
        defaultPlayerFiltering("lastName.in=" + DEFAULT_LAST_NAME + "," + UPDATED_LAST_NAME, "lastName.in=" + UPDATED_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllPlayersByLastNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where lastName is not null
        defaultPlayerFiltering("lastName.specified=true", "lastName.specified=false");
    }

    @Test
    @Transactional
    void getAllPlayersByLastNameContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where lastName contains
        defaultPlayerFiltering("lastName.contains=" + DEFAULT_LAST_NAME, "lastName.contains=" + UPDATED_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllPlayersByLastNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where lastName does not contain
        defaultPlayerFiltering("lastName.doesNotContain=" + UPDATED_LAST_NAME, "lastName.doesNotContain=" + DEFAULT_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllPlayersByBirthDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where birthDate equals to
        defaultPlayerFiltering("birthDate.equals=" + DEFAULT_BIRTH_DATE, "birthDate.equals=" + UPDATED_BIRTH_DATE);
    }

    @Test
    @Transactional
    void getAllPlayersByBirthDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where birthDate in
        defaultPlayerFiltering("birthDate.in=" + DEFAULT_BIRTH_DATE + "," + UPDATED_BIRTH_DATE, "birthDate.in=" + UPDATED_BIRTH_DATE);
    }

    @Test
    @Transactional
    void getAllPlayersByBirthDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where birthDate is not null
        defaultPlayerFiltering("birthDate.specified=true", "birthDate.specified=false");
    }

    @Test
    @Transactional
    void getAllPlayersByBirthDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where birthDate is greater than or equal to
        defaultPlayerFiltering("birthDate.greaterThanOrEqual=" + DEFAULT_BIRTH_DATE, "birthDate.greaterThanOrEqual=" + UPDATED_BIRTH_DATE);
    }

    @Test
    @Transactional
    void getAllPlayersByBirthDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where birthDate is less than or equal to
        defaultPlayerFiltering("birthDate.lessThanOrEqual=" + DEFAULT_BIRTH_DATE, "birthDate.lessThanOrEqual=" + SMALLER_BIRTH_DATE);
    }

    @Test
    @Transactional
    void getAllPlayersByBirthDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where birthDate is less than
        defaultPlayerFiltering("birthDate.lessThan=" + UPDATED_BIRTH_DATE, "birthDate.lessThan=" + DEFAULT_BIRTH_DATE);
    }

    @Test
    @Transactional
    void getAllPlayersByBirthDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where birthDate is greater than
        defaultPlayerFiltering("birthDate.greaterThan=" + SMALLER_BIRTH_DATE, "birthDate.greaterThan=" + DEFAULT_BIRTH_DATE);
    }

    @Test
    @Transactional
    void getAllPlayersByNationalityIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where nationality equals to
        defaultPlayerFiltering("nationality.equals=" + DEFAULT_NATIONALITY, "nationality.equals=" + UPDATED_NATIONALITY);
    }

    @Test
    @Transactional
    void getAllPlayersByNationalityIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where nationality in
        defaultPlayerFiltering(
            "nationality.in=" + DEFAULT_NATIONALITY + "," + UPDATED_NATIONALITY,
            "nationality.in=" + UPDATED_NATIONALITY
        );
    }

    @Test
    @Transactional
    void getAllPlayersByNationalityIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where nationality is not null
        defaultPlayerFiltering("nationality.specified=true", "nationality.specified=false");
    }

    @Test
    @Transactional
    void getAllPlayersByNationalityContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where nationality contains
        defaultPlayerFiltering("nationality.contains=" + DEFAULT_NATIONALITY, "nationality.contains=" + UPDATED_NATIONALITY);
    }

    @Test
    @Transactional
    void getAllPlayersByNationalityNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where nationality does not contain
        defaultPlayerFiltering("nationality.doesNotContain=" + UPDATED_NATIONALITY, "nationality.doesNotContain=" + DEFAULT_NATIONALITY);
    }

    @Test
    @Transactional
    void getAllPlayersByPhotoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where photo equals to
        defaultPlayerFiltering("photo.equals=" + DEFAULT_PHOTO, "photo.equals=" + UPDATED_PHOTO);
    }

    @Test
    @Transactional
    void getAllPlayersByPhotoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where photo in
        defaultPlayerFiltering("photo.in=" + DEFAULT_PHOTO + "," + UPDATED_PHOTO, "photo.in=" + UPDATED_PHOTO);
    }

    @Test
    @Transactional
    void getAllPlayersByPhotoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where photo is not null
        defaultPlayerFiltering("photo.specified=true", "photo.specified=false");
    }

    @Test
    @Transactional
    void getAllPlayersByPhotoContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where photo contains
        defaultPlayerFiltering("photo.contains=" + DEFAULT_PHOTO, "photo.contains=" + UPDATED_PHOTO);
    }

    @Test
    @Transactional
    void getAllPlayersByPhotoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where photo does not contain
        defaultPlayerFiltering("photo.doesNotContain=" + UPDATED_PHOTO, "photo.doesNotContain=" + DEFAULT_PHOTO);
    }

    @Test
    @Transactional
    void getAllPlayersByPhotoDarkIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where photoDark equals to
        defaultPlayerFiltering("photoDark.equals=" + DEFAULT_PHOTO_DARK, "photoDark.equals=" + UPDATED_PHOTO_DARK);
    }

    @Test
    @Transactional
    void getAllPlayersByPhotoDarkIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where photoDark in
        defaultPlayerFiltering("photoDark.in=" + DEFAULT_PHOTO_DARK + "," + UPDATED_PHOTO_DARK, "photoDark.in=" + UPDATED_PHOTO_DARK);
    }

    @Test
    @Transactional
    void getAllPlayersByPhotoDarkIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where photoDark is not null
        defaultPlayerFiltering("photoDark.specified=true", "photoDark.specified=false");
    }

    @Test
    @Transactional
    void getAllPlayersByPhotoDarkContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where photoDark contains
        defaultPlayerFiltering("photoDark.contains=" + DEFAULT_PHOTO_DARK, "photoDark.contains=" + UPDATED_PHOTO_DARK);
    }

    @Test
    @Transactional
    void getAllPlayersByPhotoDarkNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where photoDark does not contain
        defaultPlayerFiltering("photoDark.doesNotContain=" + UPDATED_PHOTO_DARK, "photoDark.doesNotContain=" + DEFAULT_PHOTO_DARK);
    }

    @Test
    @Transactional
    void getAllPlayersBySocialLinkIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where socialLink equals to
        defaultPlayerFiltering("socialLink.equals=" + DEFAULT_SOCIAL_LINK, "socialLink.equals=" + UPDATED_SOCIAL_LINK);
    }

    @Test
    @Transactional
    void getAllPlayersBySocialLinkIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where socialLink in
        defaultPlayerFiltering("socialLink.in=" + DEFAULT_SOCIAL_LINK + "," + UPDATED_SOCIAL_LINK, "socialLink.in=" + UPDATED_SOCIAL_LINK);
    }

    @Test
    @Transactional
    void getAllPlayersBySocialLinkIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where socialLink is not null
        defaultPlayerFiltering("socialLink.specified=true", "socialLink.specified=false");
    }

    @Test
    @Transactional
    void getAllPlayersBySocialLinkContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where socialLink contains
        defaultPlayerFiltering("socialLink.contains=" + DEFAULT_SOCIAL_LINK, "socialLink.contains=" + UPDATED_SOCIAL_LINK);
    }

    @Test
    @Transactional
    void getAllPlayersBySocialLinkNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where socialLink does not contain
        defaultPlayerFiltering("socialLink.doesNotContain=" + UPDATED_SOCIAL_LINK, "socialLink.doesNotContain=" + DEFAULT_SOCIAL_LINK);
    }

    @Test
    @Transactional
    void getAllPlayersByTotalEarningsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where totalEarnings equals to
        defaultPlayerFiltering("totalEarnings.equals=" + DEFAULT_TOTAL_EARNINGS, "totalEarnings.equals=" + UPDATED_TOTAL_EARNINGS);
    }

    @Test
    @Transactional
    void getAllPlayersByTotalEarningsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where totalEarnings in
        defaultPlayerFiltering(
            "totalEarnings.in=" + DEFAULT_TOTAL_EARNINGS + "," + UPDATED_TOTAL_EARNINGS,
            "totalEarnings.in=" + UPDATED_TOTAL_EARNINGS
        );
    }

    @Test
    @Transactional
    void getAllPlayersByTotalEarningsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where totalEarnings is not null
        defaultPlayerFiltering("totalEarnings.specified=true", "totalEarnings.specified=false");
    }

    @Test
    @Transactional
    void getAllPlayersByTotalEarningsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where totalEarnings is greater than or equal to
        defaultPlayerFiltering(
            "totalEarnings.greaterThanOrEqual=" + DEFAULT_TOTAL_EARNINGS,
            "totalEarnings.greaterThanOrEqual=" + UPDATED_TOTAL_EARNINGS
        );
    }

    @Test
    @Transactional
    void getAllPlayersByTotalEarningsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where totalEarnings is less than or equal to
        defaultPlayerFiltering(
            "totalEarnings.lessThanOrEqual=" + DEFAULT_TOTAL_EARNINGS,
            "totalEarnings.lessThanOrEqual=" + SMALLER_TOTAL_EARNINGS
        );
    }

    @Test
    @Transactional
    void getAllPlayersByTotalEarningsIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where totalEarnings is less than
        defaultPlayerFiltering("totalEarnings.lessThan=" + UPDATED_TOTAL_EARNINGS, "totalEarnings.lessThan=" + DEFAULT_TOTAL_EARNINGS);
    }

    @Test
    @Transactional
    void getAllPlayersByTotalEarningsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where totalEarnings is greater than
        defaultPlayerFiltering(
            "totalEarnings.greaterThan=" + SMALLER_TOTAL_EARNINGS,
            "totalEarnings.greaterThan=" + DEFAULT_TOTAL_EARNINGS
        );
    }

    @Test
    @Transactional
    void getAllPlayersByMainGameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where mainGame equals to
        defaultPlayerFiltering("mainGame.equals=" + DEFAULT_MAIN_GAME, "mainGame.equals=" + UPDATED_MAIN_GAME);
    }

    @Test
    @Transactional
    void getAllPlayersByMainGameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where mainGame in
        defaultPlayerFiltering("mainGame.in=" + DEFAULT_MAIN_GAME + "," + UPDATED_MAIN_GAME, "mainGame.in=" + UPDATED_MAIN_GAME);
    }

    @Test
    @Transactional
    void getAllPlayersByMainGameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where mainGame is not null
        defaultPlayerFiltering("mainGame.specified=true", "mainGame.specified=false");
    }

    @Test
    @Transactional
    void getAllPlayersByMainGameContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where mainGame contains
        defaultPlayerFiltering("mainGame.contains=" + DEFAULT_MAIN_GAME, "mainGame.contains=" + UPDATED_MAIN_GAME);
    }

    @Test
    @Transactional
    void getAllPlayersByMainGameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where mainGame does not contain
        defaultPlayerFiltering("mainGame.doesNotContain=" + UPDATED_MAIN_GAME, "mainGame.doesNotContain=" + DEFAULT_MAIN_GAME);
    }

    @Test
    @Transactional
    void getAllPlayersByNumberOfAchievementsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where numberOfAchievements equals to
        defaultPlayerFiltering(
            "numberOfAchievements.equals=" + DEFAULT_NUMBER_OF_ACHIEVEMENTS,
            "numberOfAchievements.equals=" + UPDATED_NUMBER_OF_ACHIEVEMENTS
        );
    }

    @Test
    @Transactional
    void getAllPlayersByNumberOfAchievementsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where numberOfAchievements in
        defaultPlayerFiltering(
            "numberOfAchievements.in=" + DEFAULT_NUMBER_OF_ACHIEVEMENTS + "," + UPDATED_NUMBER_OF_ACHIEVEMENTS,
            "numberOfAchievements.in=" + UPDATED_NUMBER_OF_ACHIEVEMENTS
        );
    }

    @Test
    @Transactional
    void getAllPlayersByNumberOfAchievementsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where numberOfAchievements is not null
        defaultPlayerFiltering("numberOfAchievements.specified=true", "numberOfAchievements.specified=false");
    }

    @Test
    @Transactional
    void getAllPlayersByNumberOfAchievementsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where numberOfAchievements is greater than or equal to
        defaultPlayerFiltering(
            "numberOfAchievements.greaterThanOrEqual=" + DEFAULT_NUMBER_OF_ACHIEVEMENTS,
            "numberOfAchievements.greaterThanOrEqual=" + UPDATED_NUMBER_OF_ACHIEVEMENTS
        );
    }

    @Test
    @Transactional
    void getAllPlayersByNumberOfAchievementsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where numberOfAchievements is less than or equal to
        defaultPlayerFiltering(
            "numberOfAchievements.lessThanOrEqual=" + DEFAULT_NUMBER_OF_ACHIEVEMENTS,
            "numberOfAchievements.lessThanOrEqual=" + SMALLER_NUMBER_OF_ACHIEVEMENTS
        );
    }

    @Test
    @Transactional
    void getAllPlayersByNumberOfAchievementsIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where numberOfAchievements is less than
        defaultPlayerFiltering(
            "numberOfAchievements.lessThan=" + UPDATED_NUMBER_OF_ACHIEVEMENTS,
            "numberOfAchievements.lessThan=" + DEFAULT_NUMBER_OF_ACHIEVEMENTS
        );
    }

    @Test
    @Transactional
    void getAllPlayersByNumberOfAchievementsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where numberOfAchievements is greater than
        defaultPlayerFiltering(
            "numberOfAchievements.greaterThan=" + SMALLER_NUMBER_OF_ACHIEVEMENTS,
            "numberOfAchievements.greaterThan=" + DEFAULT_NUMBER_OF_ACHIEVEMENTS
        );
    }

    @Test
    @Transactional
    void getAllPlayersByMarketValueIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where marketValue equals to
        defaultPlayerFiltering("marketValue.equals=" + DEFAULT_MARKET_VALUE, "marketValue.equals=" + UPDATED_MARKET_VALUE);
    }

    @Test
    @Transactional
    void getAllPlayersByMarketValueIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where marketValue in
        defaultPlayerFiltering(
            "marketValue.in=" + DEFAULT_MARKET_VALUE + "," + UPDATED_MARKET_VALUE,
            "marketValue.in=" + UPDATED_MARKET_VALUE
        );
    }

    @Test
    @Transactional
    void getAllPlayersByMarketValueIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where marketValue is not null
        defaultPlayerFiltering("marketValue.specified=true", "marketValue.specified=false");
    }

    @Test
    @Transactional
    void getAllPlayersByMarketValueIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where marketValue is greater than or equal to
        defaultPlayerFiltering(
            "marketValue.greaterThanOrEqual=" + DEFAULT_MARKET_VALUE,
            "marketValue.greaterThanOrEqual=" + UPDATED_MARKET_VALUE
        );
    }

    @Test
    @Transactional
    void getAllPlayersByMarketValueIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where marketValue is less than or equal to
        defaultPlayerFiltering(
            "marketValue.lessThanOrEqual=" + DEFAULT_MARKET_VALUE,
            "marketValue.lessThanOrEqual=" + SMALLER_MARKET_VALUE
        );
    }

    @Test
    @Transactional
    void getAllPlayersByMarketValueIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where marketValue is less than
        defaultPlayerFiltering("marketValue.lessThan=" + UPDATED_MARKET_VALUE, "marketValue.lessThan=" + DEFAULT_MARKET_VALUE);
    }

    @Test
    @Transactional
    void getAllPlayersByMarketValueIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where marketValue is greater than
        defaultPlayerFiltering("marketValue.greaterThan=" + SMALLER_MARKET_VALUE, "marketValue.greaterThan=" + DEFAULT_MARKET_VALUE);
    }

    @Test
    @Transactional
    void getAllPlayersByWorldRankingIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where worldRanking equals to
        defaultPlayerFiltering("worldRanking.equals=" + DEFAULT_WORLD_RANKING, "worldRanking.equals=" + UPDATED_WORLD_RANKING);
    }

    @Test
    @Transactional
    void getAllPlayersByWorldRankingIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where worldRanking in
        defaultPlayerFiltering(
            "worldRanking.in=" + DEFAULT_WORLD_RANKING + "," + UPDATED_WORLD_RANKING,
            "worldRanking.in=" + UPDATED_WORLD_RANKING
        );
    }

    @Test
    @Transactional
    void getAllPlayersByWorldRankingIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where worldRanking is not null
        defaultPlayerFiltering("worldRanking.specified=true", "worldRanking.specified=false");
    }

    @Test
    @Transactional
    void getAllPlayersByWorldRankingIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where worldRanking is greater than or equal to
        defaultPlayerFiltering(
            "worldRanking.greaterThanOrEqual=" + DEFAULT_WORLD_RANKING,
            "worldRanking.greaterThanOrEqual=" + UPDATED_WORLD_RANKING
        );
    }

    @Test
    @Transactional
    void getAllPlayersByWorldRankingIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where worldRanking is less than or equal to
        defaultPlayerFiltering(
            "worldRanking.lessThanOrEqual=" + DEFAULT_WORLD_RANKING,
            "worldRanking.lessThanOrEqual=" + SMALLER_WORLD_RANKING
        );
    }

    @Test
    @Transactional
    void getAllPlayersByWorldRankingIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where worldRanking is less than
        defaultPlayerFiltering("worldRanking.lessThan=" + UPDATED_WORLD_RANKING, "worldRanking.lessThan=" + DEFAULT_WORLD_RANKING);
    }

    @Test
    @Transactional
    void getAllPlayersByWorldRankingIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        // Get all the playerList where worldRanking is greater than
        defaultPlayerFiltering("worldRanking.greaterThan=" + SMALLER_WORLD_RANKING, "worldRanking.greaterThan=" + DEFAULT_WORLD_RANKING);
    }

    @Test
    @Transactional
    void getAllPlayersByCountryIsEqualToSomething() throws Exception {
        Country country;
        if (TestUtil.findAll(em, Country.class).isEmpty()) {
            playerRepository.saveAndFlush(player);
            country = CountryResourceIT.createEntity();
        } else {
            country = TestUtil.findAll(em, Country.class).get(0);
        }
        em.persist(country);
        em.flush();
        player.setCountry(country);
        playerRepository.saveAndFlush(player);
        Long countryId = country.getId();
        // Get all the playerList where country equals to countryId
        defaultPlayerShouldBeFound("countryId.equals=" + countryId);

        // Get all the playerList where country equals to (countryId + 1)
        defaultPlayerShouldNotBeFound("countryId.equals=" + (countryId + 1));
    }

    @Test
    @Transactional
    void getAllPlayersByTeamIsEqualToSomething() throws Exception {
        Team team;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            playerRepository.saveAndFlush(player);
            team = TeamResourceIT.createEntity();
        } else {
            team = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(team);
        em.flush();
        player.addTeam(team);
        playerRepository.saveAndFlush(player);
        Long teamId = team.getId();
        // Get all the playerList where team equals to teamId
        defaultPlayerShouldBeFound("teamId.equals=" + teamId);

        // Get all the playerList where team equals to (teamId + 1)
        defaultPlayerShouldNotBeFound("teamId.equals=" + (teamId + 1));
    }

    @Test
    @Transactional
    void getAllPlayersByGameIsEqualToSomething() throws Exception {
        Game game;
        if (TestUtil.findAll(em, Game.class).isEmpty()) {
            playerRepository.saveAndFlush(player);
            game = GameResourceIT.createEntity();
        } else {
            game = TestUtil.findAll(em, Game.class).get(0);
        }
        em.persist(game);
        em.flush();
        player.addGame(game);
        playerRepository.saveAndFlush(player);
        Long gameId = game.getId();
        // Get all the playerList where game equals to gameId
        defaultPlayerShouldBeFound("gameId.equals=" + gameId);

        // Get all the playerList where game equals to (gameId + 1)
        defaultPlayerShouldNotBeFound("gameId.equals=" + (gameId + 1));
    }

    @Test
    @Transactional
    void getAllPlayersByTournamentIsEqualToSomething() throws Exception {
        Tournament tournament;
        if (TestUtil.findAll(em, Tournament.class).isEmpty()) {
            playerRepository.saveAndFlush(player);
            tournament = TournamentResourceIT.createEntity();
        } else {
            tournament = TestUtil.findAll(em, Tournament.class).get(0);
        }
        em.persist(tournament);
        em.flush();
        player.addTournament(tournament);
        playerRepository.saveAndFlush(player);
        Long tournamentId = tournament.getId();
        // Get all the playerList where tournament equals to tournamentId
        defaultPlayerShouldBeFound("tournamentId.equals=" + tournamentId);

        // Get all the playerList where tournament equals to (tournamentId + 1)
        defaultPlayerShouldNotBeFound("tournamentId.equals=" + (tournamentId + 1));
    }

    @Test
    @Transactional
    void getAllPlayersByNewsIsEqualToSomething() throws Exception {
        News news;
        if (TestUtil.findAll(em, News.class).isEmpty()) {
            playerRepository.saveAndFlush(player);
            news = NewsResourceIT.createEntity();
        } else {
            news = TestUtil.findAll(em, News.class).get(0);
        }
        em.persist(news);
        em.flush();
        player.addNews(news);
        playerRepository.saveAndFlush(player);
        Long newsId = news.getId();
        // Get all the playerList where news equals to newsId
        defaultPlayerShouldBeFound("newsId.equals=" + newsId);

        // Get all the playerList where news equals to (newsId + 1)
        defaultPlayerShouldNotBeFound("newsId.equals=" + (newsId + 1));
    }

    @Test
    @Transactional
    void getAllPlayersByLineupIsEqualToSomething() throws Exception {
        Lineup lineup;
        if (TestUtil.findAll(em, Lineup.class).isEmpty()) {
            playerRepository.saveAndFlush(player);
            lineup = LineupResourceIT.createEntity();
        } else {
            lineup = TestUtil.findAll(em, Lineup.class).get(0);
        }
        em.persist(lineup);
        em.flush();
        player.addLineup(lineup);
        playerRepository.saveAndFlush(player);
        Long lineupId = lineup.getId();
        // Get all the playerList where lineup equals to lineupId
        defaultPlayerShouldBeFound("lineupId.equals=" + lineupId);

        // Get all the playerList where lineup equals to (lineupId + 1)
        defaultPlayerShouldNotBeFound("lineupId.equals=" + (lineupId + 1));
    }

    private void defaultPlayerFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultPlayerShouldBeFound(shouldBeFound);
        defaultPlayerShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultPlayerShouldBeFound(String filter) throws Exception {
        restPlayerMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(player.getId().intValue())))
            .andExpect(jsonPath("$.[*].firstName").value(hasItem(DEFAULT_FIRST_NAME)))
            .andExpect(jsonPath("$.[*].lastName").value(hasItem(DEFAULT_LAST_NAME)))
            .andExpect(jsonPath("$.[*].birthDate").value(hasItem(DEFAULT_BIRTH_DATE.toString())))
            .andExpect(jsonPath("$.[*].nationality").value(hasItem(DEFAULT_NATIONALITY)))
            .andExpect(jsonPath("$.[*].photo").value(hasItem(DEFAULT_PHOTO)))
            .andExpect(jsonPath("$.[*].photoDark").value(hasItem(DEFAULT_PHOTO_DARK)))
            .andExpect(jsonPath("$.[*].images").value(hasItem(DEFAULT_IMAGES)))
            .andExpect(jsonPath("$.[*].imagesDark").value(hasItem(DEFAULT_IMAGES_DARK)))
            .andExpect(jsonPath("$.[*].socialLink").value(hasItem(DEFAULT_SOCIAL_LINK)))
            .andExpect(jsonPath("$.[*].totalEarnings").value(hasItem(sameNumber(DEFAULT_TOTAL_EARNINGS))))
            .andExpect(jsonPath("$.[*].mainGame").value(hasItem(DEFAULT_MAIN_GAME)))
            .andExpect(jsonPath("$.[*].numberOfAchievements").value(hasItem(DEFAULT_NUMBER_OF_ACHIEVEMENTS)))
            .andExpect(jsonPath("$.[*].marketValue").value(hasItem(sameNumber(DEFAULT_MARKET_VALUE))))
            .andExpect(jsonPath("$.[*].worldRanking").value(hasItem(DEFAULT_WORLD_RANKING)));

        // Check, that the count call also returns 1
        restPlayerMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultPlayerShouldNotBeFound(String filter) throws Exception {
        restPlayerMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restPlayerMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingPlayer() throws Exception {
        // Get the player
        restPlayerMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPlayer() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the player
        Player updatedPlayer = playerRepository.findById(player.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPlayer are not directly saved in db
        em.detach(updatedPlayer);
        updatedPlayer
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .birthDate(UPDATED_BIRTH_DATE)
            .nationality(UPDATED_NATIONALITY)
            .photo(UPDATED_PHOTO)
            .photoDark(UPDATED_PHOTO_DARK)
            .images(UPDATED_IMAGES)
            .imagesDark(UPDATED_IMAGES_DARK)
            .socialLink(UPDATED_SOCIAL_LINK)
            .totalEarnings(UPDATED_TOTAL_EARNINGS)
            .mainGame(UPDATED_MAIN_GAME)
            .numberOfAchievements(UPDATED_NUMBER_OF_ACHIEVEMENTS)
            .marketValue(UPDATED_MARKET_VALUE)
            .worldRanking(UPDATED_WORLD_RANKING);
        PlayerDTO playerDTO = playerMapper.toDto(updatedPlayer);

        restPlayerMockMvc
            .perform(
                put(ENTITY_API_URL_ID, playerDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(playerDTO))
            )
            .andExpect(status().isOk());

        // Validate the Player in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPlayerToMatchAllProperties(updatedPlayer);
    }

    @Test
    @Transactional
    void putNonExistingPlayer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        player.setId(longCount.incrementAndGet());

        // Create the Player
        PlayerDTO playerDTO = playerMapper.toDto(player);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPlayerMockMvc
            .perform(
                put(ENTITY_API_URL_ID, playerDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(playerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Player in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchPlayer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        player.setId(longCount.incrementAndGet());

        // Create the Player
        PlayerDTO playerDTO = playerMapper.toDto(player);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPlayerMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(playerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Player in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPlayer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        player.setId(longCount.incrementAndGet());

        // Create the Player
        PlayerDTO playerDTO = playerMapper.toDto(player);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPlayerMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(playerDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Player in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdatePlayerWithPatch() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the player using partial update
        Player partialUpdatedPlayer = new Player();
        partialUpdatedPlayer.setId(player.getId());

        partialUpdatedPlayer
            .lastName(UPDATED_LAST_NAME)
            .imagesDark(UPDATED_IMAGES_DARK)
            .socialLink(UPDATED_SOCIAL_LINK)
            .totalEarnings(UPDATED_TOTAL_EARNINGS)
            .marketValue(UPDATED_MARKET_VALUE);

        restPlayerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPlayer.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPlayer))
            )
            .andExpect(status().isOk());

        // Validate the Player in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPlayerUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedPlayer, player), getPersistedPlayer(player));
    }

    @Test
    @Transactional
    void fullUpdatePlayerWithPatch() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the player using partial update
        Player partialUpdatedPlayer = new Player();
        partialUpdatedPlayer.setId(player.getId());

        partialUpdatedPlayer
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .birthDate(UPDATED_BIRTH_DATE)
            .nationality(UPDATED_NATIONALITY)
            .photo(UPDATED_PHOTO)
            .photoDark(UPDATED_PHOTO_DARK)
            .images(UPDATED_IMAGES)
            .imagesDark(UPDATED_IMAGES_DARK)
            .socialLink(UPDATED_SOCIAL_LINK)
            .totalEarnings(UPDATED_TOTAL_EARNINGS)
            .mainGame(UPDATED_MAIN_GAME)
            .numberOfAchievements(UPDATED_NUMBER_OF_ACHIEVEMENTS)
            .marketValue(UPDATED_MARKET_VALUE)
            .worldRanking(UPDATED_WORLD_RANKING);

        restPlayerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPlayer.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPlayer))
            )
            .andExpect(status().isOk());

        // Validate the Player in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPlayerUpdatableFieldsEquals(partialUpdatedPlayer, getPersistedPlayer(partialUpdatedPlayer));
    }

    @Test
    @Transactional
    void patchNonExistingPlayer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        player.setId(longCount.incrementAndGet());

        // Create the Player
        PlayerDTO playerDTO = playerMapper.toDto(player);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPlayerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, playerDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(playerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Player in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPlayer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        player.setId(longCount.incrementAndGet());

        // Create the Player
        PlayerDTO playerDTO = playerMapper.toDto(player);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPlayerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(playerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Player in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPlayer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        player.setId(longCount.incrementAndGet());

        // Create the Player
        PlayerDTO playerDTO = playerMapper.toDto(player);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPlayerMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(playerDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Player in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deletePlayer() throws Exception {
        // Initialize the database
        insertedPlayer = playerRepository.saveAndFlush(player);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the player
        restPlayerMockMvc
            .perform(delete(ENTITY_API_URL_ID, player.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return playerRepository.count();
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

    protected Player getPersistedPlayer(Player player) {
        return playerRepository.findById(player.getId()).orElseThrow();
    }

    protected void assertPersistedPlayerToMatchAllProperties(Player expectedPlayer) {
        assertPlayerAllPropertiesEquals(expectedPlayer, getPersistedPlayer(expectedPlayer));
    }

    protected void assertPersistedPlayerToMatchUpdatableProperties(Player expectedPlayer) {
        assertPlayerAllUpdatablePropertiesEquals(expectedPlayer, getPersistedPlayer(expectedPlayer));
    }
}
