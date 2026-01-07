package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.TeamAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.Country;
import com.shalash.escore.domain.Game;
import com.shalash.escore.domain.Match;
import com.shalash.escore.domain.News;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.repository.TeamRepository;
import com.shalash.escore.service.TeamService;
import com.shalash.escore.service.dto.TeamDTO;
import com.shalash.escore.service.mapper.TeamMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link TeamResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class TeamResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_REGION = "AAAAAAAAAA";
    private static final String UPDATED_REGION = "BBBBBBBBBB";

    private static final String DEFAULT_LOGO = "AAAAAAAAAA";
    private static final String UPDATED_LOGO = "BBBBBBBBBB";

    private static final String DEFAULT_LOGO_DARK = "AAAAAAAAAA";
    private static final String UPDATED_LOGO_DARK = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_FOUNDED_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_FOUNDED_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_FOUNDED_DATE = LocalDate.ofEpochDay(-1L);

    private static final Integer DEFAULT_WORLD_RANKING = 1;
    private static final Integer UPDATED_WORLD_RANKING = 2;
    private static final Integer SMALLER_WORLD_RANKING = 1 - 1;

    private static final Integer DEFAULT_NUMBER_OF_ACHIEVEMENTS = 1;
    private static final Integer UPDATED_NUMBER_OF_ACHIEVEMENTS = 2;
    private static final Integer SMALLER_NUMBER_OF_ACHIEVEMENTS = 1 - 1;

    private static final String ENTITY_API_URL = "/api/teams";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TeamRepository teamRepository;

    @Mock
    private TeamRepository teamRepositoryMock;

    @Autowired
    private TeamMapper teamMapper;

    @Mock
    private TeamService teamServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTeamMockMvc;

    private Team team;

    private Team insertedTeam;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Team createEntity() {
        return new Team()
            .name(DEFAULT_NAME)
            .region(DEFAULT_REGION)
            .logo(DEFAULT_LOGO)
            .logoDark(DEFAULT_LOGO_DARK)
            .description(DEFAULT_DESCRIPTION)
            .foundedDate(DEFAULT_FOUNDED_DATE)
            .worldRanking(DEFAULT_WORLD_RANKING)
            .numberOfAchievements(DEFAULT_NUMBER_OF_ACHIEVEMENTS);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Team createUpdatedEntity() {
        return new Team()
            .name(UPDATED_NAME)
            .region(UPDATED_REGION)
            .logo(UPDATED_LOGO)
            .logoDark(UPDATED_LOGO_DARK)
            .description(UPDATED_DESCRIPTION)
            .foundedDate(UPDATED_FOUNDED_DATE)
            .worldRanking(UPDATED_WORLD_RANKING)
            .numberOfAchievements(UPDATED_NUMBER_OF_ACHIEVEMENTS);
    }

    @BeforeEach
    void initTest() {
        team = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedTeam != null) {
            teamRepository.delete(insertedTeam);
            insertedTeam = null;
        }
    }

    @Test
    @Transactional
    void createTeam() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Team
        TeamDTO teamDTO = teamMapper.toDto(team);
        var returnedTeamDTO = om.readValue(
            restTeamMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(teamDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TeamDTO.class
        );

        // Validate the Team in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTeam = teamMapper.toEntity(returnedTeamDTO);
        assertTeamUpdatableFieldsEquals(returnedTeam, getPersistedTeam(returnedTeam));

        insertedTeam = returnedTeam;
    }

    @Test
    @Transactional
    void createTeamWithExistingId() throws Exception {
        // Create the Team with an existing ID
        team.setId(1L);
        TeamDTO teamDTO = teamMapper.toDto(team);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTeamMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(teamDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Team in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllTeams() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList
        restTeamMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(team.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].region").value(hasItem(DEFAULT_REGION)))
            .andExpect(jsonPath("$.[*].logo").value(hasItem(DEFAULT_LOGO)))
            .andExpect(jsonPath("$.[*].logoDark").value(hasItem(DEFAULT_LOGO_DARK)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].foundedDate").value(hasItem(DEFAULT_FOUNDED_DATE.toString())))
            .andExpect(jsonPath("$.[*].worldRanking").value(hasItem(DEFAULT_WORLD_RANKING)))
            .andExpect(jsonPath("$.[*].numberOfAchievements").value(hasItem(DEFAULT_NUMBER_OF_ACHIEVEMENTS)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTeamsWithEagerRelationshipsIsEnabled() throws Exception {
        when(teamServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTeamMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(teamServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTeamsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(teamServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTeamMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(teamRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getTeam() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get the team
        restTeamMockMvc
            .perform(get(ENTITY_API_URL_ID, team.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(team.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.region").value(DEFAULT_REGION))
            .andExpect(jsonPath("$.logo").value(DEFAULT_LOGO))
            .andExpect(jsonPath("$.logoDark").value(DEFAULT_LOGO_DARK))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.foundedDate").value(DEFAULT_FOUNDED_DATE.toString()))
            .andExpect(jsonPath("$.worldRanking").value(DEFAULT_WORLD_RANKING))
            .andExpect(jsonPath("$.numberOfAchievements").value(DEFAULT_NUMBER_OF_ACHIEVEMENTS));
    }

    @Test
    @Transactional
    void getTeamsByIdFiltering() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        Long id = team.getId();

        defaultTeamFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultTeamFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultTeamFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllTeamsByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where name equals to
        defaultTeamFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllTeamsByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where name in
        defaultTeamFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllTeamsByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where name is not null
        defaultTeamFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllTeamsByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where name contains
        defaultTeamFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllTeamsByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where name does not contain
        defaultTeamFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    @Test
    @Transactional
    void getAllTeamsByRegionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where region equals to
        defaultTeamFiltering("region.equals=" + DEFAULT_REGION, "region.equals=" + UPDATED_REGION);
    }

    @Test
    @Transactional
    void getAllTeamsByRegionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where region in
        defaultTeamFiltering("region.in=" + DEFAULT_REGION + "," + UPDATED_REGION, "region.in=" + UPDATED_REGION);
    }

    @Test
    @Transactional
    void getAllTeamsByRegionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where region is not null
        defaultTeamFiltering("region.specified=true", "region.specified=false");
    }

    @Test
    @Transactional
    void getAllTeamsByRegionContainsSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where region contains
        defaultTeamFiltering("region.contains=" + DEFAULT_REGION, "region.contains=" + UPDATED_REGION);
    }

    @Test
    @Transactional
    void getAllTeamsByRegionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where region does not contain
        defaultTeamFiltering("region.doesNotContain=" + UPDATED_REGION, "region.doesNotContain=" + DEFAULT_REGION);
    }

    @Test
    @Transactional
    void getAllTeamsByLogoIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where logo equals to
        defaultTeamFiltering("logo.equals=" + DEFAULT_LOGO, "logo.equals=" + UPDATED_LOGO);
    }

    @Test
    @Transactional
    void getAllTeamsByLogoIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where logo in
        defaultTeamFiltering("logo.in=" + DEFAULT_LOGO + "," + UPDATED_LOGO, "logo.in=" + UPDATED_LOGO);
    }

    @Test
    @Transactional
    void getAllTeamsByLogoIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where logo is not null
        defaultTeamFiltering("logo.specified=true", "logo.specified=false");
    }

    @Test
    @Transactional
    void getAllTeamsByLogoContainsSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where logo contains
        defaultTeamFiltering("logo.contains=" + DEFAULT_LOGO, "logo.contains=" + UPDATED_LOGO);
    }

    @Test
    @Transactional
    void getAllTeamsByLogoNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where logo does not contain
        defaultTeamFiltering("logo.doesNotContain=" + UPDATED_LOGO, "logo.doesNotContain=" + DEFAULT_LOGO);
    }

    @Test
    @Transactional
    void getAllTeamsByLogoDarkIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where logoDark equals to
        defaultTeamFiltering("logoDark.equals=" + DEFAULT_LOGO_DARK, "logoDark.equals=" + UPDATED_LOGO_DARK);
    }

    @Test
    @Transactional
    void getAllTeamsByLogoDarkIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where logoDark in
        defaultTeamFiltering("logoDark.in=" + DEFAULT_LOGO_DARK + "," + UPDATED_LOGO_DARK, "logoDark.in=" + UPDATED_LOGO_DARK);
    }

    @Test
    @Transactional
    void getAllTeamsByLogoDarkIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where logoDark is not null
        defaultTeamFiltering("logoDark.specified=true", "logoDark.specified=false");
    }

    @Test
    @Transactional
    void getAllTeamsByLogoDarkContainsSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where logoDark contains
        defaultTeamFiltering("logoDark.contains=" + DEFAULT_LOGO_DARK, "logoDark.contains=" + UPDATED_LOGO_DARK);
    }

    @Test
    @Transactional
    void getAllTeamsByLogoDarkNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where logoDark does not contain
        defaultTeamFiltering("logoDark.doesNotContain=" + UPDATED_LOGO_DARK, "logoDark.doesNotContain=" + DEFAULT_LOGO_DARK);
    }

    @Test
    @Transactional
    void getAllTeamsByFoundedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where foundedDate equals to
        defaultTeamFiltering("foundedDate.equals=" + DEFAULT_FOUNDED_DATE, "foundedDate.equals=" + UPDATED_FOUNDED_DATE);
    }

    @Test
    @Transactional
    void getAllTeamsByFoundedDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where foundedDate in
        defaultTeamFiltering(
            "foundedDate.in=" + DEFAULT_FOUNDED_DATE + "," + UPDATED_FOUNDED_DATE,
            "foundedDate.in=" + UPDATED_FOUNDED_DATE
        );
    }

    @Test
    @Transactional
    void getAllTeamsByFoundedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where foundedDate is not null
        defaultTeamFiltering("foundedDate.specified=true", "foundedDate.specified=false");
    }

    @Test
    @Transactional
    void getAllTeamsByFoundedDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where foundedDate is greater than or equal to
        defaultTeamFiltering(
            "foundedDate.greaterThanOrEqual=" + DEFAULT_FOUNDED_DATE,
            "foundedDate.greaterThanOrEqual=" + UPDATED_FOUNDED_DATE
        );
    }

    @Test
    @Transactional
    void getAllTeamsByFoundedDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where foundedDate is less than or equal to
        defaultTeamFiltering("foundedDate.lessThanOrEqual=" + DEFAULT_FOUNDED_DATE, "foundedDate.lessThanOrEqual=" + SMALLER_FOUNDED_DATE);
    }

    @Test
    @Transactional
    void getAllTeamsByFoundedDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where foundedDate is less than
        defaultTeamFiltering("foundedDate.lessThan=" + UPDATED_FOUNDED_DATE, "foundedDate.lessThan=" + DEFAULT_FOUNDED_DATE);
    }

    @Test
    @Transactional
    void getAllTeamsByFoundedDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where foundedDate is greater than
        defaultTeamFiltering("foundedDate.greaterThan=" + SMALLER_FOUNDED_DATE, "foundedDate.greaterThan=" + DEFAULT_FOUNDED_DATE);
    }

    @Test
    @Transactional
    void getAllTeamsByWorldRankingIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where worldRanking equals to
        defaultTeamFiltering("worldRanking.equals=" + DEFAULT_WORLD_RANKING, "worldRanking.equals=" + UPDATED_WORLD_RANKING);
    }

    @Test
    @Transactional
    void getAllTeamsByWorldRankingIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where worldRanking in
        defaultTeamFiltering(
            "worldRanking.in=" + DEFAULT_WORLD_RANKING + "," + UPDATED_WORLD_RANKING,
            "worldRanking.in=" + UPDATED_WORLD_RANKING
        );
    }

    @Test
    @Transactional
    void getAllTeamsByWorldRankingIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where worldRanking is not null
        defaultTeamFiltering("worldRanking.specified=true", "worldRanking.specified=false");
    }

    @Test
    @Transactional
    void getAllTeamsByWorldRankingIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where worldRanking is greater than or equal to
        defaultTeamFiltering(
            "worldRanking.greaterThanOrEqual=" + DEFAULT_WORLD_RANKING,
            "worldRanking.greaterThanOrEqual=" + UPDATED_WORLD_RANKING
        );
    }

    @Test
    @Transactional
    void getAllTeamsByWorldRankingIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where worldRanking is less than or equal to
        defaultTeamFiltering(
            "worldRanking.lessThanOrEqual=" + DEFAULT_WORLD_RANKING,
            "worldRanking.lessThanOrEqual=" + SMALLER_WORLD_RANKING
        );
    }

    @Test
    @Transactional
    void getAllTeamsByWorldRankingIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where worldRanking is less than
        defaultTeamFiltering("worldRanking.lessThan=" + UPDATED_WORLD_RANKING, "worldRanking.lessThan=" + DEFAULT_WORLD_RANKING);
    }

    @Test
    @Transactional
    void getAllTeamsByWorldRankingIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where worldRanking is greater than
        defaultTeamFiltering("worldRanking.greaterThan=" + SMALLER_WORLD_RANKING, "worldRanking.greaterThan=" + DEFAULT_WORLD_RANKING);
    }

    @Test
    @Transactional
    void getAllTeamsByNumberOfAchievementsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where numberOfAchievements equals to
        defaultTeamFiltering(
            "numberOfAchievements.equals=" + DEFAULT_NUMBER_OF_ACHIEVEMENTS,
            "numberOfAchievements.equals=" + UPDATED_NUMBER_OF_ACHIEVEMENTS
        );
    }

    @Test
    @Transactional
    void getAllTeamsByNumberOfAchievementsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where numberOfAchievements in
        defaultTeamFiltering(
            "numberOfAchievements.in=" + DEFAULT_NUMBER_OF_ACHIEVEMENTS + "," + UPDATED_NUMBER_OF_ACHIEVEMENTS,
            "numberOfAchievements.in=" + UPDATED_NUMBER_OF_ACHIEVEMENTS
        );
    }

    @Test
    @Transactional
    void getAllTeamsByNumberOfAchievementsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where numberOfAchievements is not null
        defaultTeamFiltering("numberOfAchievements.specified=true", "numberOfAchievements.specified=false");
    }

    @Test
    @Transactional
    void getAllTeamsByNumberOfAchievementsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where numberOfAchievements is greater than or equal to
        defaultTeamFiltering(
            "numberOfAchievements.greaterThanOrEqual=" + DEFAULT_NUMBER_OF_ACHIEVEMENTS,
            "numberOfAchievements.greaterThanOrEqual=" + UPDATED_NUMBER_OF_ACHIEVEMENTS
        );
    }

    @Test
    @Transactional
    void getAllTeamsByNumberOfAchievementsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where numberOfAchievements is less than or equal to
        defaultTeamFiltering(
            "numberOfAchievements.lessThanOrEqual=" + DEFAULT_NUMBER_OF_ACHIEVEMENTS,
            "numberOfAchievements.lessThanOrEqual=" + SMALLER_NUMBER_OF_ACHIEVEMENTS
        );
    }

    @Test
    @Transactional
    void getAllTeamsByNumberOfAchievementsIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where numberOfAchievements is less than
        defaultTeamFiltering(
            "numberOfAchievements.lessThan=" + UPDATED_NUMBER_OF_ACHIEVEMENTS,
            "numberOfAchievements.lessThan=" + DEFAULT_NUMBER_OF_ACHIEVEMENTS
        );
    }

    @Test
    @Transactional
    void getAllTeamsByNumberOfAchievementsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        // Get all the teamList where numberOfAchievements is greater than
        defaultTeamFiltering(
            "numberOfAchievements.greaterThan=" + SMALLER_NUMBER_OF_ACHIEVEMENTS,
            "numberOfAchievements.greaterThan=" + DEFAULT_NUMBER_OF_ACHIEVEMENTS
        );
    }

    @Test
    @Transactional
    void getAllTeamsByCaptainIsEqualToSomething() throws Exception {
        Player captain;
        if (TestUtil.findAll(em, Player.class).isEmpty()) {
            teamRepository.saveAndFlush(team);
            captain = PlayerResourceIT.createEntity();
        } else {
            captain = TestUtil.findAll(em, Player.class).get(0);
        }
        em.persist(captain);
        em.flush();
        team.setCaptain(captain);
        teamRepository.saveAndFlush(team);
        Long captainId = captain.getId();
        // Get all the teamList where captain equals to captainId
        defaultTeamShouldBeFound("captainId.equals=" + captainId);

        // Get all the teamList where captain equals to (captainId + 1)
        defaultTeamShouldNotBeFound("captainId.equals=" + (captainId + 1));
    }

    @Test
    @Transactional
    void getAllTeamsByCountryIsEqualToSomething() throws Exception {
        Country country;
        if (TestUtil.findAll(em, Country.class).isEmpty()) {
            teamRepository.saveAndFlush(team);
            country = CountryResourceIT.createEntity();
        } else {
            country = TestUtil.findAll(em, Country.class).get(0);
        }
        em.persist(country);
        em.flush();
        team.setCountry(country);
        teamRepository.saveAndFlush(team);
        Long countryId = country.getId();
        // Get all the teamList where country equals to countryId
        defaultTeamShouldBeFound("countryId.equals=" + countryId);

        // Get all the teamList where country equals to (countryId + 1)
        defaultTeamShouldNotBeFound("countryId.equals=" + (countryId + 1));
    }

    @Test
    @Transactional
    void getAllTeamsByTournamentIsEqualToSomething() throws Exception {
        Tournament tournament;
        if (TestUtil.findAll(em, Tournament.class).isEmpty()) {
            teamRepository.saveAndFlush(team);
            tournament = TournamentResourceIT.createEntity();
        } else {
            tournament = TestUtil.findAll(em, Tournament.class).get(0);
        }
        em.persist(tournament);
        em.flush();
        team.addTournament(tournament);
        teamRepository.saveAndFlush(team);
        Long tournamentId = tournament.getId();
        // Get all the teamList where tournament equals to tournamentId
        defaultTeamShouldBeFound("tournamentId.equals=" + tournamentId);

        // Get all the teamList where tournament equals to (tournamentId + 1)
        defaultTeamShouldNotBeFound("tournamentId.equals=" + (tournamentId + 1));
    }

    @Test
    @Transactional
    void getAllTeamsByGameIsEqualToSomething() throws Exception {
        Game game;
        if (TestUtil.findAll(em, Game.class).isEmpty()) {
            teamRepository.saveAndFlush(team);
            game = GameResourceIT.createEntity();
        } else {
            game = TestUtil.findAll(em, Game.class).get(0);
        }
        em.persist(game);
        em.flush();
        team.addGame(game);
        teamRepository.saveAndFlush(team);
        Long gameId = game.getId();
        // Get all the teamList where game equals to gameId
        defaultTeamShouldBeFound("gameId.equals=" + gameId);

        // Get all the teamList where game equals to (gameId + 1)
        defaultTeamShouldNotBeFound("gameId.equals=" + (gameId + 1));
    }

    @Test
    @Transactional
    void getAllTeamsByMatchIsEqualToSomething() throws Exception {
        Match match;
        if (TestUtil.findAll(em, Match.class).isEmpty()) {
            teamRepository.saveAndFlush(team);
            match = MatchResourceIT.createEntity();
        } else {
            match = TestUtil.findAll(em, Match.class).get(0);
        }
        em.persist(match);
        em.flush();
        team.addMatch(match);
        teamRepository.saveAndFlush(team);
        Long matchId = match.getId();
        // Get all the teamList where match equals to matchId
        defaultTeamShouldBeFound("matchId.equals=" + matchId);

        // Get all the teamList where match equals to (matchId + 1)
        defaultTeamShouldNotBeFound("matchId.equals=" + (matchId + 1));
    }

    @Test
    @Transactional
    void getAllTeamsByPlayerIsEqualToSomething() throws Exception {
        Player player;
        if (TestUtil.findAll(em, Player.class).isEmpty()) {
            teamRepository.saveAndFlush(team);
            player = PlayerResourceIT.createEntity();
        } else {
            player = TestUtil.findAll(em, Player.class).get(0);
        }
        em.persist(player);
        em.flush();
        team.addPlayer(player);
        teamRepository.saveAndFlush(team);
        Long playerId = player.getId();
        // Get all the teamList where player equals to playerId
        defaultTeamShouldBeFound("playerId.equals=" + playerId);

        // Get all the teamList where player equals to (playerId + 1)
        defaultTeamShouldNotBeFound("playerId.equals=" + (playerId + 1));
    }

    @Test
    @Transactional
    void getAllTeamsByNewsIsEqualToSomething() throws Exception {
        News news;
        if (TestUtil.findAll(em, News.class).isEmpty()) {
            teamRepository.saveAndFlush(team);
            news = NewsResourceIT.createEntity();
        } else {
            news = TestUtil.findAll(em, News.class).get(0);
        }
        em.persist(news);
        em.flush();
        team.addNews(news);
        teamRepository.saveAndFlush(team);
        Long newsId = news.getId();
        // Get all the teamList where news equals to newsId
        defaultTeamShouldBeFound("newsId.equals=" + newsId);

        // Get all the teamList where news equals to (newsId + 1)
        defaultTeamShouldNotBeFound("newsId.equals=" + (newsId + 1));
    }

    private void defaultTeamFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultTeamShouldBeFound(shouldBeFound);
        defaultTeamShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultTeamShouldBeFound(String filter) throws Exception {
        restTeamMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(team.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].region").value(hasItem(DEFAULT_REGION)))
            .andExpect(jsonPath("$.[*].logo").value(hasItem(DEFAULT_LOGO)))
            .andExpect(jsonPath("$.[*].logoDark").value(hasItem(DEFAULT_LOGO_DARK)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].foundedDate").value(hasItem(DEFAULT_FOUNDED_DATE.toString())))
            .andExpect(jsonPath("$.[*].worldRanking").value(hasItem(DEFAULT_WORLD_RANKING)))
            .andExpect(jsonPath("$.[*].numberOfAchievements").value(hasItem(DEFAULT_NUMBER_OF_ACHIEVEMENTS)));

        // Check, that the count call also returns 1
        restTeamMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultTeamShouldNotBeFound(String filter) throws Exception {
        restTeamMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restTeamMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingTeam() throws Exception {
        // Get the team
        restTeamMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTeam() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the team
        Team updatedTeam = teamRepository.findById(team.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTeam are not directly saved in db
        em.detach(updatedTeam);
        updatedTeam
            .name(UPDATED_NAME)
            .region(UPDATED_REGION)
            .logo(UPDATED_LOGO)
            .logoDark(UPDATED_LOGO_DARK)
            .description(UPDATED_DESCRIPTION)
            .foundedDate(UPDATED_FOUNDED_DATE)
            .worldRanking(UPDATED_WORLD_RANKING)
            .numberOfAchievements(UPDATED_NUMBER_OF_ACHIEVEMENTS);
        TeamDTO teamDTO = teamMapper.toDto(updatedTeam);

        restTeamMockMvc
            .perform(put(ENTITY_API_URL_ID, teamDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(teamDTO)))
            .andExpect(status().isOk());

        // Validate the Team in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTeamToMatchAllProperties(updatedTeam);
    }

    @Test
    @Transactional
    void putNonExistingTeam() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        team.setId(longCount.incrementAndGet());

        // Create the Team
        TeamDTO teamDTO = teamMapper.toDto(team);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTeamMockMvc
            .perform(put(ENTITY_API_URL_ID, teamDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(teamDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Team in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTeam() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        team.setId(longCount.incrementAndGet());

        // Create the Team
        TeamDTO teamDTO = teamMapper.toDto(team);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTeamMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(teamDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Team in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTeam() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        team.setId(longCount.incrementAndGet());

        // Create the Team
        TeamDTO teamDTO = teamMapper.toDto(team);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTeamMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(teamDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Team in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTeamWithPatch() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the team using partial update
        Team partialUpdatedTeam = new Team();
        partialUpdatedTeam.setId(team.getId());

        partialUpdatedTeam.name(UPDATED_NAME).logo(UPDATED_LOGO).numberOfAchievements(UPDATED_NUMBER_OF_ACHIEVEMENTS);

        restTeamMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTeam.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTeam))
            )
            .andExpect(status().isOk());

        // Validate the Team in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTeamUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedTeam, team), getPersistedTeam(team));
    }

    @Test
    @Transactional
    void fullUpdateTeamWithPatch() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the team using partial update
        Team partialUpdatedTeam = new Team();
        partialUpdatedTeam.setId(team.getId());

        partialUpdatedTeam
            .name(UPDATED_NAME)
            .region(UPDATED_REGION)
            .logo(UPDATED_LOGO)
            .logoDark(UPDATED_LOGO_DARK)
            .description(UPDATED_DESCRIPTION)
            .foundedDate(UPDATED_FOUNDED_DATE)
            .worldRanking(UPDATED_WORLD_RANKING)
            .numberOfAchievements(UPDATED_NUMBER_OF_ACHIEVEMENTS);

        restTeamMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTeam.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTeam))
            )
            .andExpect(status().isOk());

        // Validate the Team in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTeamUpdatableFieldsEquals(partialUpdatedTeam, getPersistedTeam(partialUpdatedTeam));
    }

    @Test
    @Transactional
    void patchNonExistingTeam() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        team.setId(longCount.incrementAndGet());

        // Create the Team
        TeamDTO teamDTO = teamMapper.toDto(team);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTeamMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, teamDTO.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(teamDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Team in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTeam() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        team.setId(longCount.incrementAndGet());

        // Create the Team
        TeamDTO teamDTO = teamMapper.toDto(team);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTeamMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(teamDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Team in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTeam() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        team.setId(longCount.incrementAndGet());

        // Create the Team
        TeamDTO teamDTO = teamMapper.toDto(team);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTeamMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(teamDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Team in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTeam() throws Exception {
        // Initialize the database
        insertedTeam = teamRepository.saveAndFlush(team);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the team
        restTeamMockMvc
            .perform(delete(ENTITY_API_URL_ID, team.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return teamRepository.count();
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

    protected Team getPersistedTeam(Team team) {
        return teamRepository.findById(team.getId()).orElseThrow();
    }

    protected void assertPersistedTeamToMatchAllProperties(Team expectedTeam) {
        assertTeamAllPropertiesEquals(expectedTeam, getPersistedTeam(expectedTeam));
    }

    protected void assertPersistedTeamToMatchUpdatableProperties(Team expectedTeam) {
        assertTeamAllUpdatablePropertiesEquals(expectedTeam, getPersistedTeam(expectedTeam));
    }
}
