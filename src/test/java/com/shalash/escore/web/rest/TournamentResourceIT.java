package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.TournamentAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static com.shalash.escore.web.rest.TestUtil.sameInstant;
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
import com.shalash.escore.domain.News;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.domain.enumeration.TournamentStatus;
import com.shalash.escore.repository.TournamentRepository;
import com.shalash.escore.service.TournamentService;
import com.shalash.escore.service.dto.TournamentDTO;
import com.shalash.escore.service.mapper.TournamentMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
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
 * Integration tests for the {@link TournamentResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class TournamentResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_ORGANIZER = "AAAAAAAAAA";
    private static final String UPDATED_ORGANIZER = "BBBBBBBBBB";

    private static final ZonedDateTime DEFAULT_START_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
    private static final ZonedDateTime UPDATED_START_DATE = ZonedDateTime.now(ZoneId.systemDefault()).withNano(0);
    private static final ZonedDateTime SMALLER_START_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(-1L), ZoneOffset.UTC);

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final ZonedDateTime DEFAULT_END_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
    private static final ZonedDateTime UPDATED_END_DATE = ZonedDateTime.now(ZoneId.systemDefault()).withNano(0);
    private static final ZonedDateTime SMALLER_END_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(-1L), ZoneOffset.UTC);

    private static final String DEFAULT_VENUE = "AAAAAAAAAA";
    private static final String UPDATED_VENUE = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_PRIZE_POOL = new BigDecimal(1);
    private static final BigDecimal UPDATED_PRIZE_POOL = new BigDecimal(2);
    private static final BigDecimal SMALLER_PRIZE_POOL = new BigDecimal(1 - 1);

    private static final TournamentStatus DEFAULT_STATUS = TournamentStatus.UPCOMING;
    private static final TournamentStatus UPDATED_STATUS = TournamentStatus.ONGOING;

    private static final String DEFAULT_SOCIAL_LINK = "AAAAAAAAAA";
    private static final String UPDATED_SOCIAL_LINK = "BBBBBBBBBB";

    private static final String DEFAULT_LOGO = "AAAAAAAAAA";
    private static final String UPDATED_LOGO = "BBBBBBBBBB";

    private static final String DEFAULT_LOGO_DARK = "AAAAAAAAAA";
    private static final String UPDATED_LOGO_DARK = "BBBBBBBBBB";

    private static final Integer DEFAULT_WINNING_POINTS = 1;
    private static final Integer UPDATED_WINNING_POINTS = 2;
    private static final Integer SMALLER_WINNING_POINTS = 1 - 1;

    private static final Integer DEFAULT_LOSING_POINTS = 1;
    private static final Integer UPDATED_LOSING_POINTS = 2;
    private static final Integer SMALLER_LOSING_POINTS = 1 - 1;

    private static final Integer DEFAULT_DRAW_POINTS = 1;
    private static final Integer UPDATED_DRAW_POINTS = 2;
    private static final Integer SMALLER_DRAW_POINTS = 1 - 1;

    private static final String ENTITY_API_URL = "/api/tournaments";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TournamentRepository tournamentRepository;

    @Mock
    private TournamentRepository tournamentRepositoryMock;

    @Autowired
    private TournamentMapper tournamentMapper;

    @Mock
    private TournamentService tournamentServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTournamentMockMvc;

    private Tournament tournament;

    private Tournament insertedTournament;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tournament createEntity() {
        return new Tournament()
            .name(DEFAULT_NAME)
            .organizer(DEFAULT_ORGANIZER)
            .startDate(DEFAULT_START_DATE)
            .description(DEFAULT_DESCRIPTION)
            .endDate(DEFAULT_END_DATE)
            .venue(DEFAULT_VENUE)
            .prizePool(DEFAULT_PRIZE_POOL)
            .status(DEFAULT_STATUS)
            .socialLink(DEFAULT_SOCIAL_LINK)
            .logo(DEFAULT_LOGO)
            .logoDark(DEFAULT_LOGO_DARK)
            .winningPoints(DEFAULT_WINNING_POINTS)
            .losingPoints(DEFAULT_LOSING_POINTS)
            .drawPoints(DEFAULT_DRAW_POINTS);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tournament createUpdatedEntity() {
        return new Tournament()
            .name(UPDATED_NAME)
            .organizer(UPDATED_ORGANIZER)
            .startDate(UPDATED_START_DATE)
            .description(UPDATED_DESCRIPTION)
            .endDate(UPDATED_END_DATE)
            .venue(UPDATED_VENUE)
            .prizePool(UPDATED_PRIZE_POOL)
            .status(UPDATED_STATUS)
            .socialLink(UPDATED_SOCIAL_LINK)
            .logo(UPDATED_LOGO)
            .logoDark(UPDATED_LOGO_DARK)
            .winningPoints(UPDATED_WINNING_POINTS)
            .losingPoints(UPDATED_LOSING_POINTS)
            .drawPoints(UPDATED_DRAW_POINTS);
    }

    @BeforeEach
    void initTest() {
        tournament = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedTournament != null) {
            tournamentRepository.delete(insertedTournament);
            insertedTournament = null;
        }
    }

    @Test
    @Transactional
    void createTournament() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Tournament
        TournamentDTO tournamentDTO = tournamentMapper.toDto(tournament);
        var returnedTournamentDTO = om.readValue(
            restTournamentMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tournamentDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TournamentDTO.class
        );

        // Validate the Tournament in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTournament = tournamentMapper.toEntity(returnedTournamentDTO);
        assertTournamentUpdatableFieldsEquals(returnedTournament, getPersistedTournament(returnedTournament));

        insertedTournament = returnedTournament;
    }

    @Test
    @Transactional
    void createTournamentWithExistingId() throws Exception {
        // Create the Tournament with an existing ID
        tournament.setId(1L);
        TournamentDTO tournamentDTO = tournamentMapper.toDto(tournament);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTournamentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tournamentDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Tournament in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tournament.setName(null);

        // Create the Tournament, which fails.
        TournamentDTO tournamentDTO = tournamentMapper.toDto(tournament);

        restTournamentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tournamentDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkWinningPointsIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tournament.setWinningPoints(null);

        // Create the Tournament, which fails.
        TournamentDTO tournamentDTO = tournamentMapper.toDto(tournament);

        restTournamentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tournamentDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkLosingPointsIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tournament.setLosingPoints(null);

        // Create the Tournament, which fails.
        TournamentDTO tournamentDTO = tournamentMapper.toDto(tournament);

        restTournamentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tournamentDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDrawPointsIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tournament.setDrawPoints(null);

        // Create the Tournament, which fails.
        TournamentDTO tournamentDTO = tournamentMapper.toDto(tournament);

        restTournamentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tournamentDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllTournaments() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList
        restTournamentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tournament.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].organizer").value(hasItem(DEFAULT_ORGANIZER)))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(sameInstant(DEFAULT_START_DATE))))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].endDate").value(hasItem(sameInstant(DEFAULT_END_DATE))))
            .andExpect(jsonPath("$.[*].venue").value(hasItem(DEFAULT_VENUE)))
            .andExpect(jsonPath("$.[*].prizePool").value(hasItem(sameNumber(DEFAULT_PRIZE_POOL))))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].socialLink").value(hasItem(DEFAULT_SOCIAL_LINK)))
            .andExpect(jsonPath("$.[*].logo").value(hasItem(DEFAULT_LOGO)))
            .andExpect(jsonPath("$.[*].logoDark").value(hasItem(DEFAULT_LOGO_DARK)))
            .andExpect(jsonPath("$.[*].winningPoints").value(hasItem(DEFAULT_WINNING_POINTS)))
            .andExpect(jsonPath("$.[*].losingPoints").value(hasItem(DEFAULT_LOSING_POINTS)))
            .andExpect(jsonPath("$.[*].drawPoints").value(hasItem(DEFAULT_DRAW_POINTS)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTournamentsWithEagerRelationshipsIsEnabled() throws Exception {
        when(tournamentServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTournamentMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(tournamentServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTournamentsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(tournamentServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTournamentMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(tournamentRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getTournament() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get the tournament
        restTournamentMockMvc
            .perform(get(ENTITY_API_URL_ID, tournament.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(tournament.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.organizer").value(DEFAULT_ORGANIZER))
            .andExpect(jsonPath("$.startDate").value(sameInstant(DEFAULT_START_DATE)))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.endDate").value(sameInstant(DEFAULT_END_DATE)))
            .andExpect(jsonPath("$.venue").value(DEFAULT_VENUE))
            .andExpect(jsonPath("$.prizePool").value(sameNumber(DEFAULT_PRIZE_POOL)))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.socialLink").value(DEFAULT_SOCIAL_LINK))
            .andExpect(jsonPath("$.logo").value(DEFAULT_LOGO))
            .andExpect(jsonPath("$.logoDark").value(DEFAULT_LOGO_DARK))
            .andExpect(jsonPath("$.winningPoints").value(DEFAULT_WINNING_POINTS))
            .andExpect(jsonPath("$.losingPoints").value(DEFAULT_LOSING_POINTS))
            .andExpect(jsonPath("$.drawPoints").value(DEFAULT_DRAW_POINTS));
    }

    @Test
    @Transactional
    void getTournamentsByIdFiltering() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        Long id = tournament.getId();

        defaultTournamentFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultTournamentFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultTournamentFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllTournamentsByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where name equals to
        defaultTournamentFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllTournamentsByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where name in
        defaultTournamentFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllTournamentsByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where name is not null
        defaultTournamentFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllTournamentsByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where name contains
        defaultTournamentFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllTournamentsByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where name does not contain
        defaultTournamentFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    @Test
    @Transactional
    void getAllTournamentsByOrganizerIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where organizer equals to
        defaultTournamentFiltering("organizer.equals=" + DEFAULT_ORGANIZER, "organizer.equals=" + UPDATED_ORGANIZER);
    }

    @Test
    @Transactional
    void getAllTournamentsByOrganizerIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where organizer in
        defaultTournamentFiltering("organizer.in=" + DEFAULT_ORGANIZER + "," + UPDATED_ORGANIZER, "organizer.in=" + UPDATED_ORGANIZER);
    }

    @Test
    @Transactional
    void getAllTournamentsByOrganizerIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where organizer is not null
        defaultTournamentFiltering("organizer.specified=true", "organizer.specified=false");
    }

    @Test
    @Transactional
    void getAllTournamentsByOrganizerContainsSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where organizer contains
        defaultTournamentFiltering("organizer.contains=" + DEFAULT_ORGANIZER, "organizer.contains=" + UPDATED_ORGANIZER);
    }

    @Test
    @Transactional
    void getAllTournamentsByOrganizerNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where organizer does not contain
        defaultTournamentFiltering("organizer.doesNotContain=" + UPDATED_ORGANIZER, "organizer.doesNotContain=" + DEFAULT_ORGANIZER);
    }

    @Test
    @Transactional
    void getAllTournamentsByStartDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where startDate equals to
        defaultTournamentFiltering("startDate.equals=" + DEFAULT_START_DATE, "startDate.equals=" + UPDATED_START_DATE);
    }

    @Test
    @Transactional
    void getAllTournamentsByStartDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where startDate in
        defaultTournamentFiltering("startDate.in=" + DEFAULT_START_DATE + "," + UPDATED_START_DATE, "startDate.in=" + UPDATED_START_DATE);
    }

    @Test
    @Transactional
    void getAllTournamentsByStartDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where startDate is not null
        defaultTournamentFiltering("startDate.specified=true", "startDate.specified=false");
    }

    @Test
    @Transactional
    void getAllTournamentsByStartDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where startDate is greater than or equal to
        defaultTournamentFiltering(
            "startDate.greaterThanOrEqual=" + DEFAULT_START_DATE,
            "startDate.greaterThanOrEqual=" + UPDATED_START_DATE
        );
    }

    @Test
    @Transactional
    void getAllTournamentsByStartDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where startDate is less than or equal to
        defaultTournamentFiltering("startDate.lessThanOrEqual=" + DEFAULT_START_DATE, "startDate.lessThanOrEqual=" + SMALLER_START_DATE);
    }

    @Test
    @Transactional
    void getAllTournamentsByStartDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where startDate is less than
        defaultTournamentFiltering("startDate.lessThan=" + UPDATED_START_DATE, "startDate.lessThan=" + DEFAULT_START_DATE);
    }

    @Test
    @Transactional
    void getAllTournamentsByStartDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where startDate is greater than
        defaultTournamentFiltering("startDate.greaterThan=" + SMALLER_START_DATE, "startDate.greaterThan=" + DEFAULT_START_DATE);
    }

    @Test
    @Transactional
    void getAllTournamentsByEndDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where endDate equals to
        defaultTournamentFiltering("endDate.equals=" + DEFAULT_END_DATE, "endDate.equals=" + UPDATED_END_DATE);
    }

    @Test
    @Transactional
    void getAllTournamentsByEndDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where endDate in
        defaultTournamentFiltering("endDate.in=" + DEFAULT_END_DATE + "," + UPDATED_END_DATE, "endDate.in=" + UPDATED_END_DATE);
    }

    @Test
    @Transactional
    void getAllTournamentsByEndDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where endDate is not null
        defaultTournamentFiltering("endDate.specified=true", "endDate.specified=false");
    }

    @Test
    @Transactional
    void getAllTournamentsByEndDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where endDate is greater than or equal to
        defaultTournamentFiltering("endDate.greaterThanOrEqual=" + DEFAULT_END_DATE, "endDate.greaterThanOrEqual=" + UPDATED_END_DATE);
    }

    @Test
    @Transactional
    void getAllTournamentsByEndDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where endDate is less than or equal to
        defaultTournamentFiltering("endDate.lessThanOrEqual=" + DEFAULT_END_DATE, "endDate.lessThanOrEqual=" + SMALLER_END_DATE);
    }

    @Test
    @Transactional
    void getAllTournamentsByEndDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where endDate is less than
        defaultTournamentFiltering("endDate.lessThan=" + UPDATED_END_DATE, "endDate.lessThan=" + DEFAULT_END_DATE);
    }

    @Test
    @Transactional
    void getAllTournamentsByEndDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where endDate is greater than
        defaultTournamentFiltering("endDate.greaterThan=" + SMALLER_END_DATE, "endDate.greaterThan=" + DEFAULT_END_DATE);
    }

    @Test
    @Transactional
    void getAllTournamentsByVenueIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where venue equals to
        defaultTournamentFiltering("venue.equals=" + DEFAULT_VENUE, "venue.equals=" + UPDATED_VENUE);
    }

    @Test
    @Transactional
    void getAllTournamentsByVenueIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where venue in
        defaultTournamentFiltering("venue.in=" + DEFAULT_VENUE + "," + UPDATED_VENUE, "venue.in=" + UPDATED_VENUE);
    }

    @Test
    @Transactional
    void getAllTournamentsByVenueIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where venue is not null
        defaultTournamentFiltering("venue.specified=true", "venue.specified=false");
    }

    @Test
    @Transactional
    void getAllTournamentsByVenueContainsSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where venue contains
        defaultTournamentFiltering("venue.contains=" + DEFAULT_VENUE, "venue.contains=" + UPDATED_VENUE);
    }

    @Test
    @Transactional
    void getAllTournamentsByVenueNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where venue does not contain
        defaultTournamentFiltering("venue.doesNotContain=" + UPDATED_VENUE, "venue.doesNotContain=" + DEFAULT_VENUE);
    }

    @Test
    @Transactional
    void getAllTournamentsByPrizePoolIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where prizePool equals to
        defaultTournamentFiltering("prizePool.equals=" + DEFAULT_PRIZE_POOL, "prizePool.equals=" + UPDATED_PRIZE_POOL);
    }

    @Test
    @Transactional
    void getAllTournamentsByPrizePoolIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where prizePool in
        defaultTournamentFiltering("prizePool.in=" + DEFAULT_PRIZE_POOL + "," + UPDATED_PRIZE_POOL, "prizePool.in=" + UPDATED_PRIZE_POOL);
    }

    @Test
    @Transactional
    void getAllTournamentsByPrizePoolIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where prizePool is not null
        defaultTournamentFiltering("prizePool.specified=true", "prizePool.specified=false");
    }

    @Test
    @Transactional
    void getAllTournamentsByPrizePoolIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where prizePool is greater than or equal to
        defaultTournamentFiltering(
            "prizePool.greaterThanOrEqual=" + DEFAULT_PRIZE_POOL,
            "prizePool.greaterThanOrEqual=" + UPDATED_PRIZE_POOL
        );
    }

    @Test
    @Transactional
    void getAllTournamentsByPrizePoolIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where prizePool is less than or equal to
        defaultTournamentFiltering("prizePool.lessThanOrEqual=" + DEFAULT_PRIZE_POOL, "prizePool.lessThanOrEqual=" + SMALLER_PRIZE_POOL);
    }

    @Test
    @Transactional
    void getAllTournamentsByPrizePoolIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where prizePool is less than
        defaultTournamentFiltering("prizePool.lessThan=" + UPDATED_PRIZE_POOL, "prizePool.lessThan=" + DEFAULT_PRIZE_POOL);
    }

    @Test
    @Transactional
    void getAllTournamentsByPrizePoolIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where prizePool is greater than
        defaultTournamentFiltering("prizePool.greaterThan=" + SMALLER_PRIZE_POOL, "prizePool.greaterThan=" + DEFAULT_PRIZE_POOL);
    }

    @Test
    @Transactional
    void getAllTournamentsByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where status equals to
        defaultTournamentFiltering("status.equals=" + DEFAULT_STATUS, "status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllTournamentsByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where status in
        defaultTournamentFiltering("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS, "status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllTournamentsByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where status is not null
        defaultTournamentFiltering("status.specified=true", "status.specified=false");
    }

    @Test
    @Transactional
    void getAllTournamentsByLogoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where logo equals to
        defaultTournamentFiltering("logo.equals=" + DEFAULT_LOGO, "logo.equals=" + UPDATED_LOGO);
    }

    @Test
    @Transactional
    void getAllTournamentsByLogoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where logo in
        defaultTournamentFiltering("logo.in=" + DEFAULT_LOGO + "," + UPDATED_LOGO, "logo.in=" + UPDATED_LOGO);
    }

    @Test
    @Transactional
    void getAllTournamentsByLogoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where logo is not null
        defaultTournamentFiltering("logo.specified=true", "logo.specified=false");
    }

    @Test
    @Transactional
    void getAllTournamentsByLogoContainsSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where logo contains
        defaultTournamentFiltering("logo.contains=" + DEFAULT_LOGO, "logo.contains=" + UPDATED_LOGO);
    }

    @Test
    @Transactional
    void getAllTournamentsByLogoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where logo does not contain
        defaultTournamentFiltering("logo.doesNotContain=" + UPDATED_LOGO, "logo.doesNotContain=" + DEFAULT_LOGO);
    }

    @Test
    @Transactional
    void getAllTournamentsByLogoDarkIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where logoDark equals to
        defaultTournamentFiltering("logoDark.equals=" + DEFAULT_LOGO_DARK, "logoDark.equals=" + UPDATED_LOGO_DARK);
    }

    @Test
    @Transactional
    void getAllTournamentsByLogoDarkIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where logoDark in
        defaultTournamentFiltering("logoDark.in=" + DEFAULT_LOGO_DARK + "," + UPDATED_LOGO_DARK, "logoDark.in=" + UPDATED_LOGO_DARK);
    }

    @Test
    @Transactional
    void getAllTournamentsByLogoDarkIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where logoDark is not null
        defaultTournamentFiltering("logoDark.specified=true", "logoDark.specified=false");
    }

    @Test
    @Transactional
    void getAllTournamentsByLogoDarkContainsSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where logoDark contains
        defaultTournamentFiltering("logoDark.contains=" + DEFAULT_LOGO_DARK, "logoDark.contains=" + UPDATED_LOGO_DARK);
    }

    @Test
    @Transactional
    void getAllTournamentsByLogoDarkNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where logoDark does not contain
        defaultTournamentFiltering("logoDark.doesNotContain=" + UPDATED_LOGO_DARK, "logoDark.doesNotContain=" + DEFAULT_LOGO_DARK);
    }

    @Test
    @Transactional
    void getAllTournamentsByWinningPointsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where winningPoints equals to
        defaultTournamentFiltering("winningPoints.equals=" + DEFAULT_WINNING_POINTS, "winningPoints.equals=" + UPDATED_WINNING_POINTS);
    }

    @Test
    @Transactional
    void getAllTournamentsByWinningPointsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where winningPoints in
        defaultTournamentFiltering(
            "winningPoints.in=" + DEFAULT_WINNING_POINTS + "," + UPDATED_WINNING_POINTS,
            "winningPoints.in=" + UPDATED_WINNING_POINTS
        );
    }

    @Test
    @Transactional
    void getAllTournamentsByWinningPointsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where winningPoints is not null
        defaultTournamentFiltering("winningPoints.specified=true", "winningPoints.specified=false");
    }

    @Test
    @Transactional
    void getAllTournamentsByWinningPointsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where winningPoints is greater than or equal to
        defaultTournamentFiltering(
            "winningPoints.greaterThanOrEqual=" + DEFAULT_WINNING_POINTS,
            "winningPoints.greaterThanOrEqual=" + UPDATED_WINNING_POINTS
        );
    }

    @Test
    @Transactional
    void getAllTournamentsByWinningPointsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where winningPoints is less than or equal to
        defaultTournamentFiltering(
            "winningPoints.lessThanOrEqual=" + DEFAULT_WINNING_POINTS,
            "winningPoints.lessThanOrEqual=" + SMALLER_WINNING_POINTS
        );
    }

    @Test
    @Transactional
    void getAllTournamentsByWinningPointsIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where winningPoints is less than
        defaultTournamentFiltering("winningPoints.lessThan=" + UPDATED_WINNING_POINTS, "winningPoints.lessThan=" + DEFAULT_WINNING_POINTS);
    }

    @Test
    @Transactional
    void getAllTournamentsByWinningPointsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where winningPoints is greater than
        defaultTournamentFiltering(
            "winningPoints.greaterThan=" + SMALLER_WINNING_POINTS,
            "winningPoints.greaterThan=" + DEFAULT_WINNING_POINTS
        );
    }

    @Test
    @Transactional
    void getAllTournamentsByLosingPointsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where losingPoints equals to
        defaultTournamentFiltering("losingPoints.equals=" + DEFAULT_LOSING_POINTS, "losingPoints.equals=" + UPDATED_LOSING_POINTS);
    }

    @Test
    @Transactional
    void getAllTournamentsByLosingPointsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where losingPoints in
        defaultTournamentFiltering(
            "losingPoints.in=" + DEFAULT_LOSING_POINTS + "," + UPDATED_LOSING_POINTS,
            "losingPoints.in=" + UPDATED_LOSING_POINTS
        );
    }

    @Test
    @Transactional
    void getAllTournamentsByLosingPointsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where losingPoints is not null
        defaultTournamentFiltering("losingPoints.specified=true", "losingPoints.specified=false");
    }

    @Test
    @Transactional
    void getAllTournamentsByLosingPointsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where losingPoints is greater than or equal to
        defaultTournamentFiltering(
            "losingPoints.greaterThanOrEqual=" + DEFAULT_LOSING_POINTS,
            "losingPoints.greaterThanOrEqual=" + UPDATED_LOSING_POINTS
        );
    }

    @Test
    @Transactional
    void getAllTournamentsByLosingPointsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where losingPoints is less than or equal to
        defaultTournamentFiltering(
            "losingPoints.lessThanOrEqual=" + DEFAULT_LOSING_POINTS,
            "losingPoints.lessThanOrEqual=" + SMALLER_LOSING_POINTS
        );
    }

    @Test
    @Transactional
    void getAllTournamentsByLosingPointsIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where losingPoints is less than
        defaultTournamentFiltering("losingPoints.lessThan=" + UPDATED_LOSING_POINTS, "losingPoints.lessThan=" + DEFAULT_LOSING_POINTS);
    }

    @Test
    @Transactional
    void getAllTournamentsByLosingPointsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where losingPoints is greater than
        defaultTournamentFiltering(
            "losingPoints.greaterThan=" + SMALLER_LOSING_POINTS,
            "losingPoints.greaterThan=" + DEFAULT_LOSING_POINTS
        );
    }

    @Test
    @Transactional
    void getAllTournamentsByDrawPointsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where drawPoints equals to
        defaultTournamentFiltering("drawPoints.equals=" + DEFAULT_DRAW_POINTS, "drawPoints.equals=" + UPDATED_DRAW_POINTS);
    }

    @Test
    @Transactional
    void getAllTournamentsByDrawPointsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where drawPoints in
        defaultTournamentFiltering(
            "drawPoints.in=" + DEFAULT_DRAW_POINTS + "," + UPDATED_DRAW_POINTS,
            "drawPoints.in=" + UPDATED_DRAW_POINTS
        );
    }

    @Test
    @Transactional
    void getAllTournamentsByDrawPointsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where drawPoints is not null
        defaultTournamentFiltering("drawPoints.specified=true", "drawPoints.specified=false");
    }

    @Test
    @Transactional
    void getAllTournamentsByDrawPointsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where drawPoints is greater than or equal to
        defaultTournamentFiltering(
            "drawPoints.greaterThanOrEqual=" + DEFAULT_DRAW_POINTS,
            "drawPoints.greaterThanOrEqual=" + UPDATED_DRAW_POINTS
        );
    }

    @Test
    @Transactional
    void getAllTournamentsByDrawPointsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where drawPoints is less than or equal to
        defaultTournamentFiltering(
            "drawPoints.lessThanOrEqual=" + DEFAULT_DRAW_POINTS,
            "drawPoints.lessThanOrEqual=" + SMALLER_DRAW_POINTS
        );
    }

    @Test
    @Transactional
    void getAllTournamentsByDrawPointsIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where drawPoints is less than
        defaultTournamentFiltering("drawPoints.lessThan=" + UPDATED_DRAW_POINTS, "drawPoints.lessThan=" + DEFAULT_DRAW_POINTS);
    }

    @Test
    @Transactional
    void getAllTournamentsByDrawPointsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        // Get all the tournamentList where drawPoints is greater than
        defaultTournamentFiltering("drawPoints.greaterThan=" + SMALLER_DRAW_POINTS, "drawPoints.greaterThan=" + DEFAULT_DRAW_POINTS);
    }

    @Test
    @Transactional
    void getAllTournamentsByCountryIsEqualToSomething() throws Exception {
        Country country;
        if (TestUtil.findAll(em, Country.class).isEmpty()) {
            tournamentRepository.saveAndFlush(tournament);
            country = CountryResourceIT.createEntity();
        } else {
            country = TestUtil.findAll(em, Country.class).get(0);
        }
        em.persist(country);
        em.flush();
        tournament.setCountry(country);
        tournamentRepository.saveAndFlush(tournament);
        Long countryId = country.getId();
        // Get all the tournamentList where country equals to countryId
        defaultTournamentShouldBeFound("countryId.equals=" + countryId);

        // Get all the tournamentList where country equals to (countryId + 1)
        defaultTournamentShouldNotBeFound("countryId.equals=" + (countryId + 1));
    }

    @Test
    @Transactional
    void getAllTournamentsByGameIsEqualToSomething() throws Exception {
        Game game;
        if (TestUtil.findAll(em, Game.class).isEmpty()) {
            tournamentRepository.saveAndFlush(tournament);
            game = GameResourceIT.createEntity();
        } else {
            game = TestUtil.findAll(em, Game.class).get(0);
        }
        em.persist(game);
        em.flush();
        tournament.addGame(game);
        tournamentRepository.saveAndFlush(tournament);
        Long gameId = game.getId();
        // Get all the tournamentList where game equals to gameId
        defaultTournamentShouldBeFound("gameId.equals=" + gameId);

        // Get all the tournamentList where game equals to (gameId + 1)
        defaultTournamentShouldNotBeFound("gameId.equals=" + (gameId + 1));
    }

    @Test
    @Transactional
    void getAllTournamentsByTeamIsEqualToSomething() throws Exception {
        Team team;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            tournamentRepository.saveAndFlush(tournament);
            team = TeamResourceIT.createEntity();
        } else {
            team = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(team);
        em.flush();
        tournament.addTeam(team);
        tournamentRepository.saveAndFlush(tournament);
        Long teamId = team.getId();
        // Get all the tournamentList where team equals to teamId
        defaultTournamentShouldBeFound("teamId.equals=" + teamId);

        // Get all the tournamentList where team equals to (teamId + 1)
        defaultTournamentShouldNotBeFound("teamId.equals=" + (teamId + 1));
    }

    @Test
    @Transactional
    void getAllTournamentsByPlayerIsEqualToSomething() throws Exception {
        Player player;
        if (TestUtil.findAll(em, Player.class).isEmpty()) {
            tournamentRepository.saveAndFlush(tournament);
            player = PlayerResourceIT.createEntity();
        } else {
            player = TestUtil.findAll(em, Player.class).get(0);
        }
        em.persist(player);
        em.flush();
        tournament.addPlayer(player);
        tournamentRepository.saveAndFlush(tournament);
        Long playerId = player.getId();
        // Get all the tournamentList where player equals to playerId
        defaultTournamentShouldBeFound("playerId.equals=" + playerId);

        // Get all the tournamentList where player equals to (playerId + 1)
        defaultTournamentShouldNotBeFound("playerId.equals=" + (playerId + 1));
    }

    @Test
    @Transactional
    void getAllTournamentsByNewsIsEqualToSomething() throws Exception {
        News news;
        if (TestUtil.findAll(em, News.class).isEmpty()) {
            tournamentRepository.saveAndFlush(tournament);
            news = NewsResourceIT.createEntity();
        } else {
            news = TestUtil.findAll(em, News.class).get(0);
        }
        em.persist(news);
        em.flush();
        tournament.addNews(news);
        tournamentRepository.saveAndFlush(tournament);
        Long newsId = news.getId();
        // Get all the tournamentList where news equals to newsId
        defaultTournamentShouldBeFound("newsId.equals=" + newsId);

        // Get all the tournamentList where news equals to (newsId + 1)
        defaultTournamentShouldNotBeFound("newsId.equals=" + (newsId + 1));
    }

    private void defaultTournamentFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultTournamentShouldBeFound(shouldBeFound);
        defaultTournamentShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultTournamentShouldBeFound(String filter) throws Exception {
        restTournamentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tournament.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].organizer").value(hasItem(DEFAULT_ORGANIZER)))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(sameInstant(DEFAULT_START_DATE))))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].endDate").value(hasItem(sameInstant(DEFAULT_END_DATE))))
            .andExpect(jsonPath("$.[*].venue").value(hasItem(DEFAULT_VENUE)))
            .andExpect(jsonPath("$.[*].prizePool").value(hasItem(sameNumber(DEFAULT_PRIZE_POOL))))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].socialLink").value(hasItem(DEFAULT_SOCIAL_LINK)))
            .andExpect(jsonPath("$.[*].logo").value(hasItem(DEFAULT_LOGO)))
            .andExpect(jsonPath("$.[*].logoDark").value(hasItem(DEFAULT_LOGO_DARK)))
            .andExpect(jsonPath("$.[*].winningPoints").value(hasItem(DEFAULT_WINNING_POINTS)))
            .andExpect(jsonPath("$.[*].losingPoints").value(hasItem(DEFAULT_LOSING_POINTS)))
            .andExpect(jsonPath("$.[*].drawPoints").value(hasItem(DEFAULT_DRAW_POINTS)));

        // Check, that the count call also returns 1
        restTournamentMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultTournamentShouldNotBeFound(String filter) throws Exception {
        restTournamentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restTournamentMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingTournament() throws Exception {
        // Get the tournament
        restTournamentMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTournament() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tournament
        Tournament updatedTournament = tournamentRepository.findById(tournament.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTournament are not directly saved in db
        em.detach(updatedTournament);
        updatedTournament
            .name(UPDATED_NAME)
            .organizer(UPDATED_ORGANIZER)
            .startDate(UPDATED_START_DATE)
            .description(UPDATED_DESCRIPTION)
            .endDate(UPDATED_END_DATE)
            .venue(UPDATED_VENUE)
            .prizePool(UPDATED_PRIZE_POOL)
            .status(UPDATED_STATUS)
            .socialLink(UPDATED_SOCIAL_LINK)
            .logo(UPDATED_LOGO)
            .logoDark(UPDATED_LOGO_DARK)
            .winningPoints(UPDATED_WINNING_POINTS)
            .losingPoints(UPDATED_LOSING_POINTS)
            .drawPoints(UPDATED_DRAW_POINTS);
        TournamentDTO tournamentDTO = tournamentMapper.toDto(updatedTournament);

        restTournamentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tournamentDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tournamentDTO))
            )
            .andExpect(status().isOk());

        // Validate the Tournament in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTournamentToMatchAllProperties(updatedTournament);
    }

    @Test
    @Transactional
    void putNonExistingTournament() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tournament.setId(longCount.incrementAndGet());

        // Create the Tournament
        TournamentDTO tournamentDTO = tournamentMapper.toDto(tournament);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTournamentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tournamentDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tournamentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tournament in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTournament() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tournament.setId(longCount.incrementAndGet());

        // Create the Tournament
        TournamentDTO tournamentDTO = tournamentMapper.toDto(tournament);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTournamentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tournamentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tournament in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTournament() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tournament.setId(longCount.incrementAndGet());

        // Create the Tournament
        TournamentDTO tournamentDTO = tournamentMapper.toDto(tournament);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTournamentMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tournamentDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tournament in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTournamentWithPatch() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tournament using partial update
        Tournament partialUpdatedTournament = new Tournament();
        partialUpdatedTournament.setId(tournament.getId());

        partialUpdatedTournament
            .organizer(UPDATED_ORGANIZER)
            .description(UPDATED_DESCRIPTION)
            .venue(UPDATED_VENUE)
            .status(UPDATED_STATUS)
            .socialLink(UPDATED_SOCIAL_LINK)
            .logo(UPDATED_LOGO)
            .logoDark(UPDATED_LOGO_DARK);

        restTournamentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTournament.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTournament))
            )
            .andExpect(status().isOk());

        // Validate the Tournament in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTournamentUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedTournament, tournament),
            getPersistedTournament(tournament)
        );
    }

    @Test
    @Transactional
    void fullUpdateTournamentWithPatch() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tournament using partial update
        Tournament partialUpdatedTournament = new Tournament();
        partialUpdatedTournament.setId(tournament.getId());

        partialUpdatedTournament
            .name(UPDATED_NAME)
            .organizer(UPDATED_ORGANIZER)
            .startDate(UPDATED_START_DATE)
            .description(UPDATED_DESCRIPTION)
            .endDate(UPDATED_END_DATE)
            .venue(UPDATED_VENUE)
            .prizePool(UPDATED_PRIZE_POOL)
            .status(UPDATED_STATUS)
            .socialLink(UPDATED_SOCIAL_LINK)
            .logo(UPDATED_LOGO)
            .logoDark(UPDATED_LOGO_DARK)
            .winningPoints(UPDATED_WINNING_POINTS)
            .losingPoints(UPDATED_LOSING_POINTS)
            .drawPoints(UPDATED_DRAW_POINTS);

        restTournamentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTournament.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTournament))
            )
            .andExpect(status().isOk());

        // Validate the Tournament in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTournamentUpdatableFieldsEquals(partialUpdatedTournament, getPersistedTournament(partialUpdatedTournament));
    }

    @Test
    @Transactional
    void patchNonExistingTournament() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tournament.setId(longCount.incrementAndGet());

        // Create the Tournament
        TournamentDTO tournamentDTO = tournamentMapper.toDto(tournament);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTournamentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, tournamentDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tournamentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tournament in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTournament() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tournament.setId(longCount.incrementAndGet());

        // Create the Tournament
        TournamentDTO tournamentDTO = tournamentMapper.toDto(tournament);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTournamentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tournamentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tournament in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTournament() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tournament.setId(longCount.incrementAndGet());

        // Create the Tournament
        TournamentDTO tournamentDTO = tournamentMapper.toDto(tournament);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTournamentMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(tournamentDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tournament in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTournament() throws Exception {
        // Initialize the database
        insertedTournament = tournamentRepository.saveAndFlush(tournament);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the tournament
        restTournamentMockMvc
            .perform(delete(ENTITY_API_URL_ID, tournament.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return tournamentRepository.count();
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

    protected Tournament getPersistedTournament(Tournament tournament) {
        return tournamentRepository.findById(tournament.getId()).orElseThrow();
    }

    protected void assertPersistedTournamentToMatchAllProperties(Tournament expectedTournament) {
        assertTournamentAllPropertiesEquals(expectedTournament, getPersistedTournament(expectedTournament));
    }

    protected void assertPersistedTournamentToMatchUpdatableProperties(Tournament expectedTournament) {
        assertTournamentAllUpdatablePropertiesEquals(expectedTournament, getPersistedTournament(expectedTournament));
    }
}
