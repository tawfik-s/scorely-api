package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.GameAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.Game;
import com.shalash.escore.domain.News;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.repository.GameRepository;
import com.shalash.escore.service.dto.GameDTO;
import com.shalash.escore.service.mapper.GameMapper;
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
 * Integration tests for the {@link GameResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class GameResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_ICON = "AAAAAAAAAA";
    private static final String UPDATED_ICON = "BBBBBBBBBB";

    private static final String DEFAULT_ICON_DARK = "AAAAAAAAAA";
    private static final String UPDATED_ICON_DARK = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/games";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private GameMapper gameMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restGameMockMvc;

    private Game game;

    private Game insertedGame;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Game createEntity() {
        return new Game().name(DEFAULT_NAME).icon(DEFAULT_ICON).iconDark(DEFAULT_ICON_DARK).description(DEFAULT_DESCRIPTION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Game createUpdatedEntity() {
        return new Game().name(UPDATED_NAME).icon(UPDATED_ICON).iconDark(UPDATED_ICON_DARK).description(UPDATED_DESCRIPTION);
    }

    @BeforeEach
    void initTest() {
        game = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedGame != null) {
            gameRepository.delete(insertedGame);
            insertedGame = null;
        }
    }

    @Test
    @Transactional
    void createGame() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Game
        GameDTO gameDTO = gameMapper.toDto(game);
        var returnedGameDTO = om.readValue(
            restGameMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gameDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            GameDTO.class
        );

        // Validate the Game in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedGame = gameMapper.toEntity(returnedGameDTO);
        assertGameUpdatableFieldsEquals(returnedGame, getPersistedGame(returnedGame));

        insertedGame = returnedGame;
    }

    @Test
    @Transactional
    void createGameWithExistingId() throws Exception {
        // Create the Game with an existing ID
        game.setId(1L);
        GameDTO gameDTO = gameMapper.toDto(game);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restGameMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gameDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Game in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        game.setName(null);

        // Create the Game, which fails.
        GameDTO gameDTO = gameMapper.toDto(game);

        restGameMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gameDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllGames() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList
        restGameMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(game.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].icon").value(hasItem(DEFAULT_ICON)))
            .andExpect(jsonPath("$.[*].iconDark").value(hasItem(DEFAULT_ICON_DARK)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)));
    }

    @Test
    @Transactional
    void getGame() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get the game
        restGameMockMvc
            .perform(get(ENTITY_API_URL_ID, game.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(game.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.icon").value(DEFAULT_ICON))
            .andExpect(jsonPath("$.iconDark").value(DEFAULT_ICON_DARK))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION));
    }

    @Test
    @Transactional
    void getGamesByIdFiltering() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        Long id = game.getId();

        defaultGameFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultGameFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultGameFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllGamesByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where name equals to
        defaultGameFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllGamesByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where name in
        defaultGameFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllGamesByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where name is not null
        defaultGameFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllGamesByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where name contains
        defaultGameFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllGamesByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where name does not contain
        defaultGameFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    @Test
    @Transactional
    void getAllGamesByIconIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where icon equals to
        defaultGameFiltering("icon.equals=" + DEFAULT_ICON, "icon.equals=" + UPDATED_ICON);
    }

    @Test
    @Transactional
    void getAllGamesByIconIsInShouldWork() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where icon in
        defaultGameFiltering("icon.in=" + DEFAULT_ICON + "," + UPDATED_ICON, "icon.in=" + UPDATED_ICON);
    }

    @Test
    @Transactional
    void getAllGamesByIconIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where icon is not null
        defaultGameFiltering("icon.specified=true", "icon.specified=false");
    }

    @Test
    @Transactional
    void getAllGamesByIconContainsSomething() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where icon contains
        defaultGameFiltering("icon.contains=" + DEFAULT_ICON, "icon.contains=" + UPDATED_ICON);
    }

    @Test
    @Transactional
    void getAllGamesByIconNotContainsSomething() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where icon does not contain
        defaultGameFiltering("icon.doesNotContain=" + UPDATED_ICON, "icon.doesNotContain=" + DEFAULT_ICON);
    }

    @Test
    @Transactional
    void getAllGamesByIconDarkIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where iconDark equals to
        defaultGameFiltering("iconDark.equals=" + DEFAULT_ICON_DARK, "iconDark.equals=" + UPDATED_ICON_DARK);
    }

    @Test
    @Transactional
    void getAllGamesByIconDarkIsInShouldWork() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where iconDark in
        defaultGameFiltering("iconDark.in=" + DEFAULT_ICON_DARK + "," + UPDATED_ICON_DARK, "iconDark.in=" + UPDATED_ICON_DARK);
    }

    @Test
    @Transactional
    void getAllGamesByIconDarkIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where iconDark is not null
        defaultGameFiltering("iconDark.specified=true", "iconDark.specified=false");
    }

    @Test
    @Transactional
    void getAllGamesByIconDarkContainsSomething() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where iconDark contains
        defaultGameFiltering("iconDark.contains=" + DEFAULT_ICON_DARK, "iconDark.contains=" + UPDATED_ICON_DARK);
    }

    @Test
    @Transactional
    void getAllGamesByIconDarkNotContainsSomething() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        // Get all the gameList where iconDark does not contain
        defaultGameFiltering("iconDark.doesNotContain=" + UPDATED_ICON_DARK, "iconDark.doesNotContain=" + DEFAULT_ICON_DARK);
    }

    @Test
    @Transactional
    void getAllGamesByTeamIsEqualToSomething() throws Exception {
        Team team;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            gameRepository.saveAndFlush(game);
            team = TeamResourceIT.createEntity();
        } else {
            team = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(team);
        em.flush();
        game.addTeam(team);
        gameRepository.saveAndFlush(game);
        Long teamId = team.getId();
        // Get all the gameList where team equals to teamId
        defaultGameShouldBeFound("teamId.equals=" + teamId);

        // Get all the gameList where team equals to (teamId + 1)
        defaultGameShouldNotBeFound("teamId.equals=" + (teamId + 1));
    }

    @Test
    @Transactional
    void getAllGamesByPlayerIsEqualToSomething() throws Exception {
        Player player;
        if (TestUtil.findAll(em, Player.class).isEmpty()) {
            gameRepository.saveAndFlush(game);
            player = PlayerResourceIT.createEntity();
        } else {
            player = TestUtil.findAll(em, Player.class).get(0);
        }
        em.persist(player);
        em.flush();
        game.addPlayer(player);
        gameRepository.saveAndFlush(game);
        Long playerId = player.getId();
        // Get all the gameList where player equals to playerId
        defaultGameShouldBeFound("playerId.equals=" + playerId);

        // Get all the gameList where player equals to (playerId + 1)
        defaultGameShouldNotBeFound("playerId.equals=" + (playerId + 1));
    }

    @Test
    @Transactional
    void getAllGamesByTournamentIsEqualToSomething() throws Exception {
        Tournament tournament;
        if (TestUtil.findAll(em, Tournament.class).isEmpty()) {
            gameRepository.saveAndFlush(game);
            tournament = TournamentResourceIT.createEntity();
        } else {
            tournament = TestUtil.findAll(em, Tournament.class).get(0);
        }
        em.persist(tournament);
        em.flush();
        game.addTournament(tournament);
        gameRepository.saveAndFlush(game);
        Long tournamentId = tournament.getId();
        // Get all the gameList where tournament equals to tournamentId
        defaultGameShouldBeFound("tournamentId.equals=" + tournamentId);

        // Get all the gameList where tournament equals to (tournamentId + 1)
        defaultGameShouldNotBeFound("tournamentId.equals=" + (tournamentId + 1));
    }

    @Test
    @Transactional
    void getAllGamesByNewsIsEqualToSomething() throws Exception {
        News news;
        if (TestUtil.findAll(em, News.class).isEmpty()) {
            gameRepository.saveAndFlush(game);
            news = NewsResourceIT.createEntity();
        } else {
            news = TestUtil.findAll(em, News.class).get(0);
        }
        em.persist(news);
        em.flush();
        game.addNews(news);
        gameRepository.saveAndFlush(game);
        Long newsId = news.getId();
        // Get all the gameList where news equals to newsId
        defaultGameShouldBeFound("newsId.equals=" + newsId);

        // Get all the gameList where news equals to (newsId + 1)
        defaultGameShouldNotBeFound("newsId.equals=" + (newsId + 1));
    }

    private void defaultGameFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultGameShouldBeFound(shouldBeFound);
        defaultGameShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultGameShouldBeFound(String filter) throws Exception {
        restGameMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(game.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].icon").value(hasItem(DEFAULT_ICON)))
            .andExpect(jsonPath("$.[*].iconDark").value(hasItem(DEFAULT_ICON_DARK)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)));

        // Check, that the count call also returns 1
        restGameMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultGameShouldNotBeFound(String filter) throws Exception {
        restGameMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restGameMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingGame() throws Exception {
        // Get the game
        restGameMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingGame() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the game
        Game updatedGame = gameRepository.findById(game.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedGame are not directly saved in db
        em.detach(updatedGame);
        updatedGame.name(UPDATED_NAME).icon(UPDATED_ICON).iconDark(UPDATED_ICON_DARK).description(UPDATED_DESCRIPTION);
        GameDTO gameDTO = gameMapper.toDto(updatedGame);

        restGameMockMvc
            .perform(put(ENTITY_API_URL_ID, gameDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gameDTO)))
            .andExpect(status().isOk());

        // Validate the Game in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedGameToMatchAllProperties(updatedGame);
    }

    @Test
    @Transactional
    void putNonExistingGame() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        game.setId(longCount.incrementAndGet());

        // Create the Game
        GameDTO gameDTO = gameMapper.toDto(game);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGameMockMvc
            .perform(put(ENTITY_API_URL_ID, gameDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gameDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Game in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchGame() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        game.setId(longCount.incrementAndGet());

        // Create the Game
        GameDTO gameDTO = gameMapper.toDto(game);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGameMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(gameDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Game in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamGame() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        game.setId(longCount.incrementAndGet());

        // Create the Game
        GameDTO gameDTO = gameMapper.toDto(game);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGameMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gameDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Game in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateGameWithPatch() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the game using partial update
        Game partialUpdatedGame = new Game();
        partialUpdatedGame.setId(game.getId());

        partialUpdatedGame.name(UPDATED_NAME).description(UPDATED_DESCRIPTION);

        restGameMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGame.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGame))
            )
            .andExpect(status().isOk());

        // Validate the Game in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGameUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedGame, game), getPersistedGame(game));
    }

    @Test
    @Transactional
    void fullUpdateGameWithPatch() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the game using partial update
        Game partialUpdatedGame = new Game();
        partialUpdatedGame.setId(game.getId());

        partialUpdatedGame.name(UPDATED_NAME).icon(UPDATED_ICON).iconDark(UPDATED_ICON_DARK).description(UPDATED_DESCRIPTION);

        restGameMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGame.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGame))
            )
            .andExpect(status().isOk());

        // Validate the Game in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGameUpdatableFieldsEquals(partialUpdatedGame, getPersistedGame(partialUpdatedGame));
    }

    @Test
    @Transactional
    void patchNonExistingGame() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        game.setId(longCount.incrementAndGet());

        // Create the Game
        GameDTO gameDTO = gameMapper.toDto(game);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGameMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, gameDTO.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(gameDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Game in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchGame() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        game.setId(longCount.incrementAndGet());

        // Create the Game
        GameDTO gameDTO = gameMapper.toDto(game);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGameMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(gameDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Game in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamGame() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        game.setId(longCount.incrementAndGet());

        // Create the Game
        GameDTO gameDTO = gameMapper.toDto(game);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGameMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(gameDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Game in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteGame() throws Exception {
        // Initialize the database
        insertedGame = gameRepository.saveAndFlush(game);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the game
        restGameMockMvc
            .perform(delete(ENTITY_API_URL_ID, game.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return gameRepository.count();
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

    protected Game getPersistedGame(Game game) {
        return gameRepository.findById(game.getId()).orElseThrow();
    }

    protected void assertPersistedGameToMatchAllProperties(Game expectedGame) {
        assertGameAllPropertiesEquals(expectedGame, getPersistedGame(expectedGame));
    }

    protected void assertPersistedGameToMatchUpdatableProperties(Game expectedGame) {
        assertGameAllUpdatablePropertiesEquals(expectedGame, getPersistedGame(expectedGame));
    }
}
