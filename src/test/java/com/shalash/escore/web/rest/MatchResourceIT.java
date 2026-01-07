package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.MatchAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static com.shalash.escore.web.rest.TestUtil.sameInstant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.Match;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.domain.enumeration.MatchStatus;
import com.shalash.escore.domain.enumeration.MatchType;
import com.shalash.escore.domain.enumeration.VenueType;
import com.shalash.escore.repository.MatchRepository;
import com.shalash.escore.service.MatchService;
import com.shalash.escore.service.dto.MatchDTO;
import com.shalash.escore.service.mapper.MatchMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link MatchResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class MatchResourceIT {

    private static final ZonedDateTime DEFAULT_MATCH_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
    private static final ZonedDateTime UPDATED_MATCH_DATE = ZonedDateTime.now(ZoneId.systemDefault()).withNano(0);
    private static final ZonedDateTime SMALLER_MATCH_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(-1L), ZoneOffset.UTC);

    private static final String DEFAULT_MATCH_TIME = "AAAAAAAAAA";
    private static final String UPDATED_MATCH_TIME = "BBBBBBBBBB";

    private static final MatchStatus DEFAULT_STATUS = MatchStatus.UPCOMING;
    private static final MatchStatus UPDATED_STATUS = MatchStatus.LIVE;

    private static final MatchType DEFAULT_MATCH_TYPE = MatchType.TEAM;
    private static final MatchType UPDATED_MATCH_TYPE = MatchType.SOLO;

    private static final String DEFAULT_SERIES_FORMAT = "AAAAAAAAAA";
    private static final String UPDATED_SERIES_FORMAT = "BBBBBBBBBB";

    private static final VenueType DEFAULT_VENUE_TYPE = VenueType.ONLINE;
    private static final VenueType UPDATED_VENUE_TYPE = VenueType.OFFLINE;

    private static final Integer DEFAULT_PLAYER_1_SCORE = 1;
    private static final Integer UPDATED_PLAYER_1_SCORE = 2;
    private static final Integer SMALLER_PLAYER_1_SCORE = 1 - 1;

    private static final Integer DEFAULT_PLAYER_2_SCORE = 1;
    private static final Integer UPDATED_PLAYER_2_SCORE = 2;
    private static final Integer SMALLER_PLAYER_2_SCORE = 1 - 1;

    private static final String DEFAULT_SUMMARY = "AAAAAAAAAA";
    private static final String UPDATED_SUMMARY = "BBBBBBBBBB";

    private static final String DEFAULT_VENUE = "AAAAAAAAAA";
    private static final String UPDATED_VENUE = "BBBBBBBBBB";

    private static final String DEFAULT_STREAM_URL = "AAAAAAAAAA";
    private static final String UPDATED_STREAM_URL = "BBBBBBBBBB";

    private static final String DEFAULT_VOD_URL = "AAAAAAAAAA";
    private static final String UPDATED_VOD_URL = "BBBBBBBBBB";

    private static final String DEFAULT_STAGE = "AAAAAAAAAA";
    private static final String UPDATED_STAGE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/matches";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private MatchRepository matchRepository;

    @Mock
    private MatchRepository matchRepositoryMock;

    @Autowired
    private MatchMapper matchMapper;

    @Mock
    private MatchService matchServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restMatchMockMvc;

    private Match match;

    private Match insertedMatch;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Match createEntity() {
        return new Match()
            .matchDate(DEFAULT_MATCH_DATE)
            .matchTime(DEFAULT_MATCH_TIME)
            .status(DEFAULT_STATUS)
            .matchType(DEFAULT_MATCH_TYPE)
            .seriesFormat(DEFAULT_SERIES_FORMAT)
            .venueType(DEFAULT_VENUE_TYPE)
            .player1Score(DEFAULT_PLAYER_1_SCORE)
            .player2Score(DEFAULT_PLAYER_2_SCORE)
            .summary(DEFAULT_SUMMARY)
            .venue(DEFAULT_VENUE)
            .streamUrl(DEFAULT_STREAM_URL)
            .vodUrl(DEFAULT_VOD_URL)
            .stage(DEFAULT_STAGE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Match createUpdatedEntity() {
        return new Match()
            .matchDate(UPDATED_MATCH_DATE)
            .matchTime(UPDATED_MATCH_TIME)
            .status(UPDATED_STATUS)
            .matchType(UPDATED_MATCH_TYPE)
            .seriesFormat(UPDATED_SERIES_FORMAT)
            .venueType(UPDATED_VENUE_TYPE)
            .player1Score(UPDATED_PLAYER_1_SCORE)
            .player2Score(UPDATED_PLAYER_2_SCORE)
            .summary(UPDATED_SUMMARY)
            .venue(UPDATED_VENUE)
            .streamUrl(UPDATED_STREAM_URL)
            .vodUrl(UPDATED_VOD_URL)
            .stage(UPDATED_STAGE);
    }

    @BeforeEach
    void initTest() {
        match = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedMatch != null) {
            matchRepository.delete(insertedMatch);
            insertedMatch = null;
        }
    }

    @Test
    @Transactional
    void createMatch() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Match
        MatchDTO matchDTO = matchMapper.toDto(match);
        var returnedMatchDTO = om.readValue(
            restMatchMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(matchDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            MatchDTO.class
        );

        // Validate the Match in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedMatch = matchMapper.toEntity(returnedMatchDTO);
        assertMatchUpdatableFieldsEquals(returnedMatch, getPersistedMatch(returnedMatch));

        insertedMatch = returnedMatch;
    }

    @Test
    @Transactional
    void createMatchWithExistingId() throws Exception {
        // Create the Match with an existing ID
        match.setId(1L);
        MatchDTO matchDTO = matchMapper.toDto(match);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restMatchMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(matchDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Match in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkMatchDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        match.setMatchDate(null);

        // Create the Match, which fails.
        MatchDTO matchDTO = matchMapper.toDto(match);

        restMatchMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(matchDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkMatchTimeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        match.setMatchTime(null);

        // Create the Match, which fails.
        MatchDTO matchDTO = matchMapper.toDto(match);

        restMatchMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(matchDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        match.setStatus(null);

        // Create the Match, which fails.
        MatchDTO matchDTO = matchMapper.toDto(match);

        restMatchMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(matchDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkMatchTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        match.setMatchType(null);

        // Create the Match, which fails.
        MatchDTO matchDTO = matchMapper.toDto(match);

        restMatchMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(matchDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllMatches() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList
        restMatchMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(match.getId().intValue())))
            .andExpect(jsonPath("$.[*].matchDate").value(hasItem(sameInstant(DEFAULT_MATCH_DATE))))
            .andExpect(jsonPath("$.[*].matchTime").value(hasItem(DEFAULT_MATCH_TIME)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].matchType").value(hasItem(DEFAULT_MATCH_TYPE.toString())))
            .andExpect(jsonPath("$.[*].seriesFormat").value(hasItem(DEFAULT_SERIES_FORMAT)))
            .andExpect(jsonPath("$.[*].venueType").value(hasItem(DEFAULT_VENUE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].player1Score").value(hasItem(DEFAULT_PLAYER_1_SCORE)))
            .andExpect(jsonPath("$.[*].player2Score").value(hasItem(DEFAULT_PLAYER_2_SCORE)))
            .andExpect(jsonPath("$.[*].summary").value(hasItem(DEFAULT_SUMMARY)))
            .andExpect(jsonPath("$.[*].venue").value(hasItem(DEFAULT_VENUE)))
            .andExpect(jsonPath("$.[*].streamUrl").value(hasItem(DEFAULT_STREAM_URL)))
            .andExpect(jsonPath("$.[*].vodUrl").value(hasItem(DEFAULT_VOD_URL)))
            .andExpect(jsonPath("$.[*].stage").value(hasItem(DEFAULT_STAGE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllMatchesWithEagerRelationshipsIsEnabled() throws Exception {
        when(matchServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restMatchMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(matchServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllMatchesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(matchServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restMatchMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(matchRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getMatch() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get the match
        restMatchMockMvc
            .perform(get(ENTITY_API_URL_ID, match.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(match.getId().intValue()))
            .andExpect(jsonPath("$.matchDate").value(sameInstant(DEFAULT_MATCH_DATE)))
            .andExpect(jsonPath("$.matchTime").value(DEFAULT_MATCH_TIME))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.matchType").value(DEFAULT_MATCH_TYPE.toString()))
            .andExpect(jsonPath("$.seriesFormat").value(DEFAULT_SERIES_FORMAT))
            .andExpect(jsonPath("$.venueType").value(DEFAULT_VENUE_TYPE.toString()))
            .andExpect(jsonPath("$.player1Score").value(DEFAULT_PLAYER_1_SCORE))
            .andExpect(jsonPath("$.player2Score").value(DEFAULT_PLAYER_2_SCORE))
            .andExpect(jsonPath("$.summary").value(DEFAULT_SUMMARY))
            .andExpect(jsonPath("$.venue").value(DEFAULT_VENUE))
            .andExpect(jsonPath("$.streamUrl").value(DEFAULT_STREAM_URL))
            .andExpect(jsonPath("$.vodUrl").value(DEFAULT_VOD_URL))
            .andExpect(jsonPath("$.stage").value(DEFAULT_STAGE));
    }

    @Test
    @Transactional
    void getMatchesByIdFiltering() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        Long id = match.getId();

        defaultMatchFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultMatchFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultMatchFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllMatchesByMatchDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchDate equals to
        defaultMatchFiltering("matchDate.equals=" + DEFAULT_MATCH_DATE, "matchDate.equals=" + UPDATED_MATCH_DATE);
    }

    @Test
    @Transactional
    void getAllMatchesByMatchDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchDate in
        defaultMatchFiltering("matchDate.in=" + DEFAULT_MATCH_DATE + "," + UPDATED_MATCH_DATE, "matchDate.in=" + UPDATED_MATCH_DATE);
    }

    @Test
    @Transactional
    void getAllMatchesByMatchDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchDate is not null
        defaultMatchFiltering("matchDate.specified=true", "matchDate.specified=false");
    }

    @Test
    @Transactional
    void getAllMatchesByMatchDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchDate is greater than or equal to
        defaultMatchFiltering("matchDate.greaterThanOrEqual=" + DEFAULT_MATCH_DATE, "matchDate.greaterThanOrEqual=" + UPDATED_MATCH_DATE);
    }

    @Test
    @Transactional
    void getAllMatchesByMatchDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchDate is less than or equal to
        defaultMatchFiltering("matchDate.lessThanOrEqual=" + DEFAULT_MATCH_DATE, "matchDate.lessThanOrEqual=" + SMALLER_MATCH_DATE);
    }

    @Test
    @Transactional
    void getAllMatchesByMatchDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchDate is less than
        defaultMatchFiltering("matchDate.lessThan=" + UPDATED_MATCH_DATE, "matchDate.lessThan=" + DEFAULT_MATCH_DATE);
    }

    @Test
    @Transactional
    void getAllMatchesByMatchDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchDate is greater than
        defaultMatchFiltering("matchDate.greaterThan=" + SMALLER_MATCH_DATE, "matchDate.greaterThan=" + DEFAULT_MATCH_DATE);
    }

    @Test
    @Transactional
    void getAllMatchesByMatchTimeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchTime equals to
        defaultMatchFiltering("matchTime.equals=" + DEFAULT_MATCH_TIME, "matchTime.equals=" + UPDATED_MATCH_TIME);
    }

    @Test
    @Transactional
    void getAllMatchesByMatchTimeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchTime in
        defaultMatchFiltering("matchTime.in=" + DEFAULT_MATCH_TIME + "," + UPDATED_MATCH_TIME, "matchTime.in=" + UPDATED_MATCH_TIME);
    }

    @Test
    @Transactional
    void getAllMatchesByMatchTimeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchTime is not null
        defaultMatchFiltering("matchTime.specified=true", "matchTime.specified=false");
    }

    @Test
    @Transactional
    void getAllMatchesByMatchTimeContainsSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchTime contains
        defaultMatchFiltering("matchTime.contains=" + DEFAULT_MATCH_TIME, "matchTime.contains=" + UPDATED_MATCH_TIME);
    }

    @Test
    @Transactional
    void getAllMatchesByMatchTimeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchTime does not contain
        defaultMatchFiltering("matchTime.doesNotContain=" + UPDATED_MATCH_TIME, "matchTime.doesNotContain=" + DEFAULT_MATCH_TIME);
    }

    @Test
    @Transactional
    void getAllMatchesByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where status equals to
        defaultMatchFiltering("status.equals=" + DEFAULT_STATUS, "status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllMatchesByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where status in
        defaultMatchFiltering("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS, "status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllMatchesByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where status is not null
        defaultMatchFiltering("status.specified=true", "status.specified=false");
    }

    @Test
    @Transactional
    void getAllMatchesByMatchTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchType equals to
        defaultMatchFiltering("matchType.equals=" + DEFAULT_MATCH_TYPE, "matchType.equals=" + UPDATED_MATCH_TYPE);
    }

    @Test
    @Transactional
    void getAllMatchesByMatchTypeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchType in
        defaultMatchFiltering("matchType.in=" + DEFAULT_MATCH_TYPE + "," + UPDATED_MATCH_TYPE, "matchType.in=" + UPDATED_MATCH_TYPE);
    }

    @Test
    @Transactional
    void getAllMatchesByMatchTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where matchType is not null
        defaultMatchFiltering("matchType.specified=true", "matchType.specified=false");
    }

    @Test
    @Transactional
    void getAllMatchesBySeriesFormatIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where seriesFormat equals to
        defaultMatchFiltering("seriesFormat.equals=" + DEFAULT_SERIES_FORMAT, "seriesFormat.equals=" + UPDATED_SERIES_FORMAT);
    }

    @Test
    @Transactional
    void getAllMatchesBySeriesFormatIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where seriesFormat in
        defaultMatchFiltering(
            "seriesFormat.in=" + DEFAULT_SERIES_FORMAT + "," + UPDATED_SERIES_FORMAT,
            "seriesFormat.in=" + UPDATED_SERIES_FORMAT
        );
    }

    @Test
    @Transactional
    void getAllMatchesBySeriesFormatIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where seriesFormat is not null
        defaultMatchFiltering("seriesFormat.specified=true", "seriesFormat.specified=false");
    }

    @Test
    @Transactional
    void getAllMatchesBySeriesFormatContainsSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where seriesFormat contains
        defaultMatchFiltering("seriesFormat.contains=" + DEFAULT_SERIES_FORMAT, "seriesFormat.contains=" + UPDATED_SERIES_FORMAT);
    }

    @Test
    @Transactional
    void getAllMatchesBySeriesFormatNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where seriesFormat does not contain
        defaultMatchFiltering(
            "seriesFormat.doesNotContain=" + UPDATED_SERIES_FORMAT,
            "seriesFormat.doesNotContain=" + DEFAULT_SERIES_FORMAT
        );
    }

    @Test
    @Transactional
    void getAllMatchesByVenueTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where venueType equals to
        defaultMatchFiltering("venueType.equals=" + DEFAULT_VENUE_TYPE, "venueType.equals=" + UPDATED_VENUE_TYPE);
    }

    @Test
    @Transactional
    void getAllMatchesByVenueTypeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where venueType in
        defaultMatchFiltering("venueType.in=" + DEFAULT_VENUE_TYPE + "," + UPDATED_VENUE_TYPE, "venueType.in=" + UPDATED_VENUE_TYPE);
    }

    @Test
    @Transactional
    void getAllMatchesByVenueTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where venueType is not null
        defaultMatchFiltering("venueType.specified=true", "venueType.specified=false");
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer1ScoreIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player1Score equals to
        defaultMatchFiltering("player1Score.equals=" + DEFAULT_PLAYER_1_SCORE, "player1Score.equals=" + UPDATED_PLAYER_1_SCORE);
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer1ScoreIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player1Score in
        defaultMatchFiltering(
            "player1Score.in=" + DEFAULT_PLAYER_1_SCORE + "," + UPDATED_PLAYER_1_SCORE,
            "player1Score.in=" + UPDATED_PLAYER_1_SCORE
        );
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer1ScoreIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player1Score is not null
        defaultMatchFiltering("player1Score.specified=true", "player1Score.specified=false");
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer1ScoreIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player1Score is greater than or equal to
        defaultMatchFiltering(
            "player1Score.greaterThanOrEqual=" + DEFAULT_PLAYER_1_SCORE,
            "player1Score.greaterThanOrEqual=" + UPDATED_PLAYER_1_SCORE
        );
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer1ScoreIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player1Score is less than or equal to
        defaultMatchFiltering(
            "player1Score.lessThanOrEqual=" + DEFAULT_PLAYER_1_SCORE,
            "player1Score.lessThanOrEqual=" + SMALLER_PLAYER_1_SCORE
        );
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer1ScoreIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player1Score is less than
        defaultMatchFiltering("player1Score.lessThan=" + UPDATED_PLAYER_1_SCORE, "player1Score.lessThan=" + DEFAULT_PLAYER_1_SCORE);
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer1ScoreIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player1Score is greater than
        defaultMatchFiltering("player1Score.greaterThan=" + SMALLER_PLAYER_1_SCORE, "player1Score.greaterThan=" + DEFAULT_PLAYER_1_SCORE);
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer2ScoreIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player2Score equals to
        defaultMatchFiltering("player2Score.equals=" + DEFAULT_PLAYER_2_SCORE, "player2Score.equals=" + UPDATED_PLAYER_2_SCORE);
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer2ScoreIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player2Score in
        defaultMatchFiltering(
            "player2Score.in=" + DEFAULT_PLAYER_2_SCORE + "," + UPDATED_PLAYER_2_SCORE,
            "player2Score.in=" + UPDATED_PLAYER_2_SCORE
        );
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer2ScoreIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player2Score is not null
        defaultMatchFiltering("player2Score.specified=true", "player2Score.specified=false");
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer2ScoreIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player2Score is greater than or equal to
        defaultMatchFiltering(
            "player2Score.greaterThanOrEqual=" + DEFAULT_PLAYER_2_SCORE,
            "player2Score.greaterThanOrEqual=" + UPDATED_PLAYER_2_SCORE
        );
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer2ScoreIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player2Score is less than or equal to
        defaultMatchFiltering(
            "player2Score.lessThanOrEqual=" + DEFAULT_PLAYER_2_SCORE,
            "player2Score.lessThanOrEqual=" + SMALLER_PLAYER_2_SCORE
        );
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer2ScoreIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player2Score is less than
        defaultMatchFiltering("player2Score.lessThan=" + UPDATED_PLAYER_2_SCORE, "player2Score.lessThan=" + DEFAULT_PLAYER_2_SCORE);
    }

    @Test
    @Transactional
    void getAllMatchesByPlayer2ScoreIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where player2Score is greater than
        defaultMatchFiltering("player2Score.greaterThan=" + SMALLER_PLAYER_2_SCORE, "player2Score.greaterThan=" + DEFAULT_PLAYER_2_SCORE);
    }

    @Test
    @Transactional
    void getAllMatchesByVenueIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where venue equals to
        defaultMatchFiltering("venue.equals=" + DEFAULT_VENUE, "venue.equals=" + UPDATED_VENUE);
    }

    @Test
    @Transactional
    void getAllMatchesByVenueIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where venue in
        defaultMatchFiltering("venue.in=" + DEFAULT_VENUE + "," + UPDATED_VENUE, "venue.in=" + UPDATED_VENUE);
    }

    @Test
    @Transactional
    void getAllMatchesByVenueIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where venue is not null
        defaultMatchFiltering("venue.specified=true", "venue.specified=false");
    }

    @Test
    @Transactional
    void getAllMatchesByVenueContainsSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where venue contains
        defaultMatchFiltering("venue.contains=" + DEFAULT_VENUE, "venue.contains=" + UPDATED_VENUE);
    }

    @Test
    @Transactional
    void getAllMatchesByVenueNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where venue does not contain
        defaultMatchFiltering("venue.doesNotContain=" + UPDATED_VENUE, "venue.doesNotContain=" + DEFAULT_VENUE);
    }

    @Test
    @Transactional
    void getAllMatchesByStreamUrlIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where streamUrl equals to
        defaultMatchFiltering("streamUrl.equals=" + DEFAULT_STREAM_URL, "streamUrl.equals=" + UPDATED_STREAM_URL);
    }

    @Test
    @Transactional
    void getAllMatchesByStreamUrlIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where streamUrl in
        defaultMatchFiltering("streamUrl.in=" + DEFAULT_STREAM_URL + "," + UPDATED_STREAM_URL, "streamUrl.in=" + UPDATED_STREAM_URL);
    }

    @Test
    @Transactional
    void getAllMatchesByStreamUrlIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where streamUrl is not null
        defaultMatchFiltering("streamUrl.specified=true", "streamUrl.specified=false");
    }

    @Test
    @Transactional
    void getAllMatchesByStreamUrlContainsSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where streamUrl contains
        defaultMatchFiltering("streamUrl.contains=" + DEFAULT_STREAM_URL, "streamUrl.contains=" + UPDATED_STREAM_URL);
    }

    @Test
    @Transactional
    void getAllMatchesByStreamUrlNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where streamUrl does not contain
        defaultMatchFiltering("streamUrl.doesNotContain=" + UPDATED_STREAM_URL, "streamUrl.doesNotContain=" + DEFAULT_STREAM_URL);
    }

    @Test
    @Transactional
    void getAllMatchesByVodUrlIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where vodUrl equals to
        defaultMatchFiltering("vodUrl.equals=" + DEFAULT_VOD_URL, "vodUrl.equals=" + UPDATED_VOD_URL);
    }

    @Test
    @Transactional
    void getAllMatchesByVodUrlIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where vodUrl in
        defaultMatchFiltering("vodUrl.in=" + DEFAULT_VOD_URL + "," + UPDATED_VOD_URL, "vodUrl.in=" + UPDATED_VOD_URL);
    }

    @Test
    @Transactional
    void getAllMatchesByVodUrlIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where vodUrl is not null
        defaultMatchFiltering("vodUrl.specified=true", "vodUrl.specified=false");
    }

    @Test
    @Transactional
    void getAllMatchesByVodUrlContainsSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where vodUrl contains
        defaultMatchFiltering("vodUrl.contains=" + DEFAULT_VOD_URL, "vodUrl.contains=" + UPDATED_VOD_URL);
    }

    @Test
    @Transactional
    void getAllMatchesByVodUrlNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where vodUrl does not contain
        defaultMatchFiltering("vodUrl.doesNotContain=" + UPDATED_VOD_URL, "vodUrl.doesNotContain=" + DEFAULT_VOD_URL);
    }

    @Test
    @Transactional
    void getAllMatchesByStageIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where stage equals to
        defaultMatchFiltering("stage.equals=" + DEFAULT_STAGE, "stage.equals=" + UPDATED_STAGE);
    }

    @Test
    @Transactional
    void getAllMatchesByStageIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where stage in
        defaultMatchFiltering("stage.in=" + DEFAULT_STAGE + "," + UPDATED_STAGE, "stage.in=" + UPDATED_STAGE);
    }

    @Test
    @Transactional
    void getAllMatchesByStageIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where stage is not null
        defaultMatchFiltering("stage.specified=true", "stage.specified=false");
    }

    @Test
    @Transactional
    void getAllMatchesByStageContainsSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where stage contains
        defaultMatchFiltering("stage.contains=" + DEFAULT_STAGE, "stage.contains=" + UPDATED_STAGE);
    }

    @Test
    @Transactional
    void getAllMatchesByStageNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        // Get all the matchList where stage does not contain
        defaultMatchFiltering("stage.doesNotContain=" + UPDATED_STAGE, "stage.doesNotContain=" + DEFAULT_STAGE);
    }

    @Test
    @Transactional
    void getAllMatchesByTournamentIsEqualToSomething() throws Exception {
        Tournament tournament;
        if (TestUtil.findAll(em, Tournament.class).isEmpty()) {
            matchRepository.saveAndFlush(match);
            tournament = TournamentResourceIT.createEntity();
        } else {
            tournament = TestUtil.findAll(em, Tournament.class).get(0);
        }
        em.persist(tournament);
        em.flush();
        match.setTournament(tournament);
        matchRepository.saveAndFlush(match);
        Long tournamentId = tournament.getId();
        // Get all the matchList where tournament equals to tournamentId
        defaultMatchShouldBeFound("tournamentId.equals=" + tournamentId);

        // Get all the matchList where tournament equals to (tournamentId + 1)
        defaultMatchShouldNotBeFound("tournamentId.equals=" + (tournamentId + 1));
    }

    @Test
    @Transactional
    void getAllMatchesByWinningTeamIsEqualToSomething() throws Exception {
        Team winningTeam;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            matchRepository.saveAndFlush(match);
            winningTeam = TeamResourceIT.createEntity();
        } else {
            winningTeam = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(winningTeam);
        em.flush();
        match.setWinningTeam(winningTeam);
        matchRepository.saveAndFlush(match);
        Long winningTeamId = winningTeam.getId();
        // Get all the matchList where winningTeam equals to winningTeamId
        defaultMatchShouldBeFound("winningTeamId.equals=" + winningTeamId);

        // Get all the matchList where winningTeam equals to (winningTeamId + 1)
        defaultMatchShouldNotBeFound("winningTeamId.equals=" + (winningTeamId + 1));
    }

    @Test
    @Transactional
    void getAllMatchesByTeamIsEqualToSomething() throws Exception {
        Team team;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            matchRepository.saveAndFlush(match);
            team = TeamResourceIT.createEntity();
        } else {
            team = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(team);
        em.flush();
        match.addTeam(team);
        matchRepository.saveAndFlush(match);
        Long teamId = team.getId();
        // Get all the matchList where team equals to teamId
        defaultMatchShouldBeFound("teamId.equals=" + teamId);

        // Get all the matchList where team equals to (teamId + 1)
        defaultMatchShouldNotBeFound("teamId.equals=" + (teamId + 1));
    }

    private void defaultMatchFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultMatchShouldBeFound(shouldBeFound);
        defaultMatchShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultMatchShouldBeFound(String filter) throws Exception {
        restMatchMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(match.getId().intValue())))
            .andExpect(jsonPath("$.[*].matchDate").value(hasItem(sameInstant(DEFAULT_MATCH_DATE))))
            .andExpect(jsonPath("$.[*].matchTime").value(hasItem(DEFAULT_MATCH_TIME)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].matchType").value(hasItem(DEFAULT_MATCH_TYPE.toString())))
            .andExpect(jsonPath("$.[*].seriesFormat").value(hasItem(DEFAULT_SERIES_FORMAT)))
            .andExpect(jsonPath("$.[*].venueType").value(hasItem(DEFAULT_VENUE_TYPE.toString())))
            .andExpect(jsonPath("$.[*].player1Score").value(hasItem(DEFAULT_PLAYER_1_SCORE)))
            .andExpect(jsonPath("$.[*].player2Score").value(hasItem(DEFAULT_PLAYER_2_SCORE)))
            .andExpect(jsonPath("$.[*].summary").value(hasItem(DEFAULT_SUMMARY)))
            .andExpect(jsonPath("$.[*].venue").value(hasItem(DEFAULT_VENUE)))
            .andExpect(jsonPath("$.[*].streamUrl").value(hasItem(DEFAULT_STREAM_URL)))
            .andExpect(jsonPath("$.[*].vodUrl").value(hasItem(DEFAULT_VOD_URL)))
            .andExpect(jsonPath("$.[*].stage").value(hasItem(DEFAULT_STAGE)));

        // Check, that the count call also returns 1
        restMatchMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultMatchShouldNotBeFound(String filter) throws Exception {
        restMatchMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restMatchMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingMatch() throws Exception {
        // Get the match
        restMatchMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingMatch() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the match
        Match updatedMatch = matchRepository.findById(match.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedMatch are not directly saved in db
        em.detach(updatedMatch);
        updatedMatch
            .matchDate(UPDATED_MATCH_DATE)
            .matchTime(UPDATED_MATCH_TIME)
            .status(UPDATED_STATUS)
            .matchType(UPDATED_MATCH_TYPE)
            .seriesFormat(UPDATED_SERIES_FORMAT)
            .venueType(UPDATED_VENUE_TYPE)
            .player1Score(UPDATED_PLAYER_1_SCORE)
            .player2Score(UPDATED_PLAYER_2_SCORE)
            .summary(UPDATED_SUMMARY)
            .venue(UPDATED_VENUE)
            .streamUrl(UPDATED_STREAM_URL)
            .vodUrl(UPDATED_VOD_URL)
            .stage(UPDATED_STAGE);
        MatchDTO matchDTO = matchMapper.toDto(updatedMatch);

        restMatchMockMvc
            .perform(
                put(ENTITY_API_URL_ID, matchDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(matchDTO))
            )
            .andExpect(status().isOk());

        // Validate the Match in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedMatchToMatchAllProperties(updatedMatch);
    }

    @Test
    @Transactional
    void putNonExistingMatch() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        match.setId(longCount.incrementAndGet());

        // Create the Match
        MatchDTO matchDTO = matchMapper.toDto(match);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMatchMockMvc
            .perform(
                put(ENTITY_API_URL_ID, matchDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(matchDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Match in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchMatch() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        match.setId(longCount.incrementAndGet());

        // Create the Match
        MatchDTO matchDTO = matchMapper.toDto(match);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMatchMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(matchDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Match in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamMatch() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        match.setId(longCount.incrementAndGet());

        // Create the Match
        MatchDTO matchDTO = matchMapper.toDto(match);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMatchMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(matchDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Match in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateMatchWithPatch() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the match using partial update
        Match partialUpdatedMatch = new Match();
        partialUpdatedMatch.setId(match.getId());

        partialUpdatedMatch
            .matchDate(UPDATED_MATCH_DATE)
            .matchTime(UPDATED_MATCH_TIME)
            .status(UPDATED_STATUS)
            .matchType(UPDATED_MATCH_TYPE)
            .seriesFormat(UPDATED_SERIES_FORMAT)
            .venueType(UPDATED_VENUE_TYPE)
            .summary(UPDATED_SUMMARY);

        restMatchMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMatch.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMatch))
            )
            .andExpect(status().isOk());

        // Validate the Match in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMatchUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedMatch, match), getPersistedMatch(match));
    }

    @Test
    @Transactional
    void fullUpdateMatchWithPatch() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the match using partial update
        Match partialUpdatedMatch = new Match();
        partialUpdatedMatch.setId(match.getId());

        partialUpdatedMatch
            .matchDate(UPDATED_MATCH_DATE)
            .matchTime(UPDATED_MATCH_TIME)
            .status(UPDATED_STATUS)
            .matchType(UPDATED_MATCH_TYPE)
            .seriesFormat(UPDATED_SERIES_FORMAT)
            .venueType(UPDATED_VENUE_TYPE)
            .player1Score(UPDATED_PLAYER_1_SCORE)
            .player2Score(UPDATED_PLAYER_2_SCORE)
            .summary(UPDATED_SUMMARY)
            .venue(UPDATED_VENUE)
            .streamUrl(UPDATED_STREAM_URL)
            .vodUrl(UPDATED_VOD_URL)
            .stage(UPDATED_STAGE);

        restMatchMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMatch.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMatch))
            )
            .andExpect(status().isOk());

        // Validate the Match in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMatchUpdatableFieldsEquals(partialUpdatedMatch, getPersistedMatch(partialUpdatedMatch));
    }

    @Test
    @Transactional
    void patchNonExistingMatch() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        match.setId(longCount.incrementAndGet());

        // Create the Match
        MatchDTO matchDTO = matchMapper.toDto(match);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMatchMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, matchDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(matchDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Match in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchMatch() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        match.setId(longCount.incrementAndGet());

        // Create the Match
        MatchDTO matchDTO = matchMapper.toDto(match);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMatchMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(matchDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Match in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamMatch() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        match.setId(longCount.incrementAndGet());

        // Create the Match
        MatchDTO matchDTO = matchMapper.toDto(match);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMatchMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(matchDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Match in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteMatch() throws Exception {
        // Initialize the database
        insertedMatch = matchRepository.saveAndFlush(match);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the match
        restMatchMockMvc
            .perform(delete(ENTITY_API_URL_ID, match.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return matchRepository.count();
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

    protected Match getPersistedMatch(Match match) {
        return matchRepository.findById(match.getId()).orElseThrow();
    }

    protected void assertPersistedMatchToMatchAllProperties(Match expectedMatch) {
        assertMatchAllPropertiesEquals(expectedMatch, getPersistedMatch(expectedMatch));
    }

    protected void assertPersistedMatchToMatchUpdatableProperties(Match expectedMatch) {
        assertMatchAllUpdatablePropertiesEquals(expectedMatch, getPersistedMatch(expectedMatch));
    }
}
