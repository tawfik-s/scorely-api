package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.FavoriteCharacterAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.FavoriteCharacter;
import com.shalash.escore.domain.Player;
import com.shalash.escore.repository.FavoriteCharacterRepository;
import com.shalash.escore.service.dto.FavoriteCharacterDTO;
import com.shalash.escore.service.mapper.FavoriteCharacterMapper;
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
 * Integration tests for the {@link FavoriteCharacterResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class FavoriteCharacterResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_ICON = "AAAAAAAAAA";
    private static final String UPDATED_ICON = "BBBBBBBBBB";

    private static final String DEFAULT_GAME_NAME = "AAAAAAAAAA";
    private static final String UPDATED_GAME_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/favorite-characters";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private FavoriteCharacterRepository favoriteCharacterRepository;

    @Autowired
    private FavoriteCharacterMapper favoriteCharacterMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restFavoriteCharacterMockMvc;

    private FavoriteCharacter favoriteCharacter;

    private FavoriteCharacter insertedFavoriteCharacter;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static FavoriteCharacter createEntity() {
        return new FavoriteCharacter().name(DEFAULT_NAME).icon(DEFAULT_ICON).gameName(DEFAULT_GAME_NAME);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static FavoriteCharacter createUpdatedEntity() {
        return new FavoriteCharacter().name(UPDATED_NAME).icon(UPDATED_ICON).gameName(UPDATED_GAME_NAME);
    }

    @BeforeEach
    void initTest() {
        favoriteCharacter = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedFavoriteCharacter != null) {
            favoriteCharacterRepository.delete(insertedFavoriteCharacter);
            insertedFavoriteCharacter = null;
        }
    }

    @Test
    @Transactional
    void createFavoriteCharacter() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the FavoriteCharacter
        FavoriteCharacterDTO favoriteCharacterDTO = favoriteCharacterMapper.toDto(favoriteCharacter);
        var returnedFavoriteCharacterDTO = om.readValue(
            restFavoriteCharacterMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(favoriteCharacterDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            FavoriteCharacterDTO.class
        );

        // Validate the FavoriteCharacter in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedFavoriteCharacter = favoriteCharacterMapper.toEntity(returnedFavoriteCharacterDTO);
        assertFavoriteCharacterUpdatableFieldsEquals(returnedFavoriteCharacter, getPersistedFavoriteCharacter(returnedFavoriteCharacter));

        insertedFavoriteCharacter = returnedFavoriteCharacter;
    }

    @Test
    @Transactional
    void createFavoriteCharacterWithExistingId() throws Exception {
        // Create the FavoriteCharacter with an existing ID
        favoriteCharacter.setId(1L);
        FavoriteCharacterDTO favoriteCharacterDTO = favoriteCharacterMapper.toDto(favoriteCharacter);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restFavoriteCharacterMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(favoriteCharacterDTO)))
            .andExpect(status().isBadRequest());

        // Validate the FavoriteCharacter in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        favoriteCharacter.setName(null);

        // Create the FavoriteCharacter, which fails.
        FavoriteCharacterDTO favoriteCharacterDTO = favoriteCharacterMapper.toDto(favoriteCharacter);

        restFavoriteCharacterMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(favoriteCharacterDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllFavoriteCharacters() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList
        restFavoriteCharacterMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(favoriteCharacter.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].icon").value(hasItem(DEFAULT_ICON)))
            .andExpect(jsonPath("$.[*].gameName").value(hasItem(DEFAULT_GAME_NAME)));
    }

    @Test
    @Transactional
    void getFavoriteCharacter() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get the favoriteCharacter
        restFavoriteCharacterMockMvc
            .perform(get(ENTITY_API_URL_ID, favoriteCharacter.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(favoriteCharacter.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.icon").value(DEFAULT_ICON))
            .andExpect(jsonPath("$.gameName").value(DEFAULT_GAME_NAME));
    }

    @Test
    @Transactional
    void getFavoriteCharactersByIdFiltering() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        Long id = favoriteCharacter.getId();

        defaultFavoriteCharacterFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultFavoriteCharacterFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultFavoriteCharacterFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where name equals to
        defaultFavoriteCharacterFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where name in
        defaultFavoriteCharacterFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where name is not null
        defaultFavoriteCharacterFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where name contains
        defaultFavoriteCharacterFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where name does not contain
        defaultFavoriteCharacterFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByIconIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where icon equals to
        defaultFavoriteCharacterFiltering("icon.equals=" + DEFAULT_ICON, "icon.equals=" + UPDATED_ICON);
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByIconIsInShouldWork() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where icon in
        defaultFavoriteCharacterFiltering("icon.in=" + DEFAULT_ICON + "," + UPDATED_ICON, "icon.in=" + UPDATED_ICON);
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByIconIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where icon is not null
        defaultFavoriteCharacterFiltering("icon.specified=true", "icon.specified=false");
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByIconContainsSomething() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where icon contains
        defaultFavoriteCharacterFiltering("icon.contains=" + DEFAULT_ICON, "icon.contains=" + UPDATED_ICON);
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByIconNotContainsSomething() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where icon does not contain
        defaultFavoriteCharacterFiltering("icon.doesNotContain=" + UPDATED_ICON, "icon.doesNotContain=" + DEFAULT_ICON);
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByGameNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where gameName equals to
        defaultFavoriteCharacterFiltering("gameName.equals=" + DEFAULT_GAME_NAME, "gameName.equals=" + UPDATED_GAME_NAME);
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByGameNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where gameName in
        defaultFavoriteCharacterFiltering("gameName.in=" + DEFAULT_GAME_NAME + "," + UPDATED_GAME_NAME, "gameName.in=" + UPDATED_GAME_NAME);
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByGameNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where gameName is not null
        defaultFavoriteCharacterFiltering("gameName.specified=true", "gameName.specified=false");
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByGameNameContainsSomething() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where gameName contains
        defaultFavoriteCharacterFiltering("gameName.contains=" + DEFAULT_GAME_NAME, "gameName.contains=" + UPDATED_GAME_NAME);
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByGameNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        // Get all the favoriteCharacterList where gameName does not contain
        defaultFavoriteCharacterFiltering("gameName.doesNotContain=" + UPDATED_GAME_NAME, "gameName.doesNotContain=" + DEFAULT_GAME_NAME);
    }

    @Test
    @Transactional
    void getAllFavoriteCharactersByPlayerIsEqualToSomething() throws Exception {
        Player player;
        if (TestUtil.findAll(em, Player.class).isEmpty()) {
            favoriteCharacterRepository.saveAndFlush(favoriteCharacter);
            player = PlayerResourceIT.createEntity();
        } else {
            player = TestUtil.findAll(em, Player.class).get(0);
        }
        em.persist(player);
        em.flush();
        favoriteCharacter.setPlayer(player);
        favoriteCharacterRepository.saveAndFlush(favoriteCharacter);
        Long playerId = player.getId();
        // Get all the favoriteCharacterList where player equals to playerId
        defaultFavoriteCharacterShouldBeFound("playerId.equals=" + playerId);

        // Get all the favoriteCharacterList where player equals to (playerId + 1)
        defaultFavoriteCharacterShouldNotBeFound("playerId.equals=" + (playerId + 1));
    }

    private void defaultFavoriteCharacterFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultFavoriteCharacterShouldBeFound(shouldBeFound);
        defaultFavoriteCharacterShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultFavoriteCharacterShouldBeFound(String filter) throws Exception {
        restFavoriteCharacterMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(favoriteCharacter.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].icon").value(hasItem(DEFAULT_ICON)))
            .andExpect(jsonPath("$.[*].gameName").value(hasItem(DEFAULT_GAME_NAME)));

        // Check, that the count call also returns 1
        restFavoriteCharacterMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultFavoriteCharacterShouldNotBeFound(String filter) throws Exception {
        restFavoriteCharacterMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restFavoriteCharacterMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingFavoriteCharacter() throws Exception {
        // Get the favoriteCharacter
        restFavoriteCharacterMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingFavoriteCharacter() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the favoriteCharacter
        FavoriteCharacter updatedFavoriteCharacter = favoriteCharacterRepository.findById(favoriteCharacter.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedFavoriteCharacter are not directly saved in db
        em.detach(updatedFavoriteCharacter);
        updatedFavoriteCharacter.name(UPDATED_NAME).icon(UPDATED_ICON).gameName(UPDATED_GAME_NAME);
        FavoriteCharacterDTO favoriteCharacterDTO = favoriteCharacterMapper.toDto(updatedFavoriteCharacter);

        restFavoriteCharacterMockMvc
            .perform(
                put(ENTITY_API_URL_ID, favoriteCharacterDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(favoriteCharacterDTO))
            )
            .andExpect(status().isOk());

        // Validate the FavoriteCharacter in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedFavoriteCharacterToMatchAllProperties(updatedFavoriteCharacter);
    }

    @Test
    @Transactional
    void putNonExistingFavoriteCharacter() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        favoriteCharacter.setId(longCount.incrementAndGet());

        // Create the FavoriteCharacter
        FavoriteCharacterDTO favoriteCharacterDTO = favoriteCharacterMapper.toDto(favoriteCharacter);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFavoriteCharacterMockMvc
            .perform(
                put(ENTITY_API_URL_ID, favoriteCharacterDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(favoriteCharacterDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FavoriteCharacter in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchFavoriteCharacter() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        favoriteCharacter.setId(longCount.incrementAndGet());

        // Create the FavoriteCharacter
        FavoriteCharacterDTO favoriteCharacterDTO = favoriteCharacterMapper.toDto(favoriteCharacter);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFavoriteCharacterMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(favoriteCharacterDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FavoriteCharacter in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamFavoriteCharacter() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        favoriteCharacter.setId(longCount.incrementAndGet());

        // Create the FavoriteCharacter
        FavoriteCharacterDTO favoriteCharacterDTO = favoriteCharacterMapper.toDto(favoriteCharacter);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFavoriteCharacterMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(favoriteCharacterDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the FavoriteCharacter in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateFavoriteCharacterWithPatch() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the favoriteCharacter using partial update
        FavoriteCharacter partialUpdatedFavoriteCharacter = new FavoriteCharacter();
        partialUpdatedFavoriteCharacter.setId(favoriteCharacter.getId());

        partialUpdatedFavoriteCharacter.icon(UPDATED_ICON);

        restFavoriteCharacterMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFavoriteCharacter.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedFavoriteCharacter))
            )
            .andExpect(status().isOk());

        // Validate the FavoriteCharacter in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertFavoriteCharacterUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedFavoriteCharacter, favoriteCharacter),
            getPersistedFavoriteCharacter(favoriteCharacter)
        );
    }

    @Test
    @Transactional
    void fullUpdateFavoriteCharacterWithPatch() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the favoriteCharacter using partial update
        FavoriteCharacter partialUpdatedFavoriteCharacter = new FavoriteCharacter();
        partialUpdatedFavoriteCharacter.setId(favoriteCharacter.getId());

        partialUpdatedFavoriteCharacter.name(UPDATED_NAME).icon(UPDATED_ICON).gameName(UPDATED_GAME_NAME);

        restFavoriteCharacterMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFavoriteCharacter.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedFavoriteCharacter))
            )
            .andExpect(status().isOk());

        // Validate the FavoriteCharacter in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertFavoriteCharacterUpdatableFieldsEquals(
            partialUpdatedFavoriteCharacter,
            getPersistedFavoriteCharacter(partialUpdatedFavoriteCharacter)
        );
    }

    @Test
    @Transactional
    void patchNonExistingFavoriteCharacter() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        favoriteCharacter.setId(longCount.incrementAndGet());

        // Create the FavoriteCharacter
        FavoriteCharacterDTO favoriteCharacterDTO = favoriteCharacterMapper.toDto(favoriteCharacter);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFavoriteCharacterMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, favoriteCharacterDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(favoriteCharacterDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FavoriteCharacter in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchFavoriteCharacter() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        favoriteCharacter.setId(longCount.incrementAndGet());

        // Create the FavoriteCharacter
        FavoriteCharacterDTO favoriteCharacterDTO = favoriteCharacterMapper.toDto(favoriteCharacter);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFavoriteCharacterMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(favoriteCharacterDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FavoriteCharacter in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamFavoriteCharacter() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        favoriteCharacter.setId(longCount.incrementAndGet());

        // Create the FavoriteCharacter
        FavoriteCharacterDTO favoriteCharacterDTO = favoriteCharacterMapper.toDto(favoriteCharacter);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFavoriteCharacterMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(favoriteCharacterDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the FavoriteCharacter in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteFavoriteCharacter() throws Exception {
        // Initialize the database
        insertedFavoriteCharacter = favoriteCharacterRepository.saveAndFlush(favoriteCharacter);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the favoriteCharacter
        restFavoriteCharacterMockMvc
            .perform(delete(ENTITY_API_URL_ID, favoriteCharacter.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return favoriteCharacterRepository.count();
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

    protected FavoriteCharacter getPersistedFavoriteCharacter(FavoriteCharacter favoriteCharacter) {
        return favoriteCharacterRepository.findById(favoriteCharacter.getId()).orElseThrow();
    }

    protected void assertPersistedFavoriteCharacterToMatchAllProperties(FavoriteCharacter expectedFavoriteCharacter) {
        assertFavoriteCharacterAllPropertiesEquals(expectedFavoriteCharacter, getPersistedFavoriteCharacter(expectedFavoriteCharacter));
    }

    protected void assertPersistedFavoriteCharacterToMatchUpdatableProperties(FavoriteCharacter expectedFavoriteCharacter) {
        assertFavoriteCharacterAllUpdatablePropertiesEquals(
            expectedFavoriteCharacter,
            getPersistedFavoriteCharacter(expectedFavoriteCharacter)
        );
    }
}
