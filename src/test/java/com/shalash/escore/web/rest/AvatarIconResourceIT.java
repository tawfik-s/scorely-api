package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.AvatarIconAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.AvatarIcon;
import com.shalash.escore.repository.AvatarIconRepository;
import com.shalash.escore.service.dto.AvatarIconDTO;
import com.shalash.escore.service.mapper.AvatarIconMapper;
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
 * Integration tests for the {@link AvatarIconResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class AvatarIconResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_ICON = "AAAAAAAAAA";
    private static final String UPDATED_ICON = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/avatar-icons";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AvatarIconRepository avatarIconRepository;

    @Autowired
    private AvatarIconMapper avatarIconMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAvatarIconMockMvc;

    private AvatarIcon avatarIcon;

    private AvatarIcon insertedAvatarIcon;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AvatarIcon createEntity() {
        return new AvatarIcon().name(DEFAULT_NAME).icon(DEFAULT_ICON);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AvatarIcon createUpdatedEntity() {
        return new AvatarIcon().name(UPDATED_NAME).icon(UPDATED_ICON);
    }

    @BeforeEach
    void initTest() {
        avatarIcon = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAvatarIcon != null) {
            avatarIconRepository.delete(insertedAvatarIcon);
            insertedAvatarIcon = null;
        }
    }

    @Test
    @Transactional
    void createAvatarIcon() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the AvatarIcon
        AvatarIconDTO avatarIconDTO = avatarIconMapper.toDto(avatarIcon);
        var returnedAvatarIconDTO = om.readValue(
            restAvatarIconMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(avatarIconDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AvatarIconDTO.class
        );

        // Validate the AvatarIcon in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAvatarIcon = avatarIconMapper.toEntity(returnedAvatarIconDTO);
        assertAvatarIconUpdatableFieldsEquals(returnedAvatarIcon, getPersistedAvatarIcon(returnedAvatarIcon));

        insertedAvatarIcon = returnedAvatarIcon;
    }

    @Test
    @Transactional
    void createAvatarIconWithExistingId() throws Exception {
        // Create the AvatarIcon with an existing ID
        avatarIcon.setId(1L);
        AvatarIconDTO avatarIconDTO = avatarIconMapper.toDto(avatarIcon);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAvatarIconMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(avatarIconDTO)))
            .andExpect(status().isBadRequest());

        // Validate the AvatarIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        avatarIcon.setName(null);

        // Create the AvatarIcon, which fails.
        AvatarIconDTO avatarIconDTO = avatarIconMapper.toDto(avatarIcon);

        restAvatarIconMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(avatarIconDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkIconIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        avatarIcon.setIcon(null);

        // Create the AvatarIcon, which fails.
        AvatarIconDTO avatarIconDTO = avatarIconMapper.toDto(avatarIcon);

        restAvatarIconMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(avatarIconDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAvatarIcons() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        // Get all the avatarIconList
        restAvatarIconMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(avatarIcon.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].icon").value(hasItem(DEFAULT_ICON)));
    }

    @Test
    @Transactional
    void getAvatarIcon() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        // Get the avatarIcon
        restAvatarIconMockMvc
            .perform(get(ENTITY_API_URL_ID, avatarIcon.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(avatarIcon.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.icon").value(DEFAULT_ICON));
    }

    @Test
    @Transactional
    void getAvatarIconsByIdFiltering() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        Long id = avatarIcon.getId();

        defaultAvatarIconFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAvatarIconFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAvatarIconFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAvatarIconsByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        // Get all the avatarIconList where name equals to
        defaultAvatarIconFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAvatarIconsByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        // Get all the avatarIconList where name in
        defaultAvatarIconFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAvatarIconsByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        // Get all the avatarIconList where name is not null
        defaultAvatarIconFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllAvatarIconsByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        // Get all the avatarIconList where name contains
        defaultAvatarIconFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAvatarIconsByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        // Get all the avatarIconList where name does not contain
        defaultAvatarIconFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    @Test
    @Transactional
    void getAllAvatarIconsByIconIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        // Get all the avatarIconList where icon equals to
        defaultAvatarIconFiltering("icon.equals=" + DEFAULT_ICON, "icon.equals=" + UPDATED_ICON);
    }

    @Test
    @Transactional
    void getAllAvatarIconsByIconIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        // Get all the avatarIconList where icon in
        defaultAvatarIconFiltering("icon.in=" + DEFAULT_ICON + "," + UPDATED_ICON, "icon.in=" + UPDATED_ICON);
    }

    @Test
    @Transactional
    void getAllAvatarIconsByIconIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        // Get all the avatarIconList where icon is not null
        defaultAvatarIconFiltering("icon.specified=true", "icon.specified=false");
    }

    @Test
    @Transactional
    void getAllAvatarIconsByIconContainsSomething() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        // Get all the avatarIconList where icon contains
        defaultAvatarIconFiltering("icon.contains=" + DEFAULT_ICON, "icon.contains=" + UPDATED_ICON);
    }

    @Test
    @Transactional
    void getAllAvatarIconsByIconNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        // Get all the avatarIconList where icon does not contain
        defaultAvatarIconFiltering("icon.doesNotContain=" + UPDATED_ICON, "icon.doesNotContain=" + DEFAULT_ICON);
    }

    private void defaultAvatarIconFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAvatarIconShouldBeFound(shouldBeFound);
        defaultAvatarIconShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAvatarIconShouldBeFound(String filter) throws Exception {
        restAvatarIconMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(avatarIcon.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].icon").value(hasItem(DEFAULT_ICON)));

        // Check, that the count call also returns 1
        restAvatarIconMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAvatarIconShouldNotBeFound(String filter) throws Exception {
        restAvatarIconMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAvatarIconMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAvatarIcon() throws Exception {
        // Get the avatarIcon
        restAvatarIconMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAvatarIcon() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the avatarIcon
        AvatarIcon updatedAvatarIcon = avatarIconRepository.findById(avatarIcon.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAvatarIcon are not directly saved in db
        em.detach(updatedAvatarIcon);
        updatedAvatarIcon.name(UPDATED_NAME).icon(UPDATED_ICON);
        AvatarIconDTO avatarIconDTO = avatarIconMapper.toDto(updatedAvatarIcon);

        restAvatarIconMockMvc
            .perform(
                put(ENTITY_API_URL_ID, avatarIconDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(avatarIconDTO))
            )
            .andExpect(status().isOk());

        // Validate the AvatarIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAvatarIconToMatchAllProperties(updatedAvatarIcon);
    }

    @Test
    @Transactional
    void putNonExistingAvatarIcon() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        avatarIcon.setId(longCount.incrementAndGet());

        // Create the AvatarIcon
        AvatarIconDTO avatarIconDTO = avatarIconMapper.toDto(avatarIcon);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAvatarIconMockMvc
            .perform(
                put(ENTITY_API_URL_ID, avatarIconDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(avatarIconDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AvatarIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAvatarIcon() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        avatarIcon.setId(longCount.incrementAndGet());

        // Create the AvatarIcon
        AvatarIconDTO avatarIconDTO = avatarIconMapper.toDto(avatarIcon);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAvatarIconMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(avatarIconDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AvatarIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAvatarIcon() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        avatarIcon.setId(longCount.incrementAndGet());

        // Create the AvatarIcon
        AvatarIconDTO avatarIconDTO = avatarIconMapper.toDto(avatarIcon);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAvatarIconMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(avatarIconDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AvatarIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAvatarIconWithPatch() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the avatarIcon using partial update
        AvatarIcon partialUpdatedAvatarIcon = new AvatarIcon();
        partialUpdatedAvatarIcon.setId(avatarIcon.getId());

        partialUpdatedAvatarIcon.name(UPDATED_NAME);

        restAvatarIconMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAvatarIcon.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAvatarIcon))
            )
            .andExpect(status().isOk());

        // Validate the AvatarIcon in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAvatarIconUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedAvatarIcon, avatarIcon),
            getPersistedAvatarIcon(avatarIcon)
        );
    }

    @Test
    @Transactional
    void fullUpdateAvatarIconWithPatch() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the avatarIcon using partial update
        AvatarIcon partialUpdatedAvatarIcon = new AvatarIcon();
        partialUpdatedAvatarIcon.setId(avatarIcon.getId());

        partialUpdatedAvatarIcon.name(UPDATED_NAME).icon(UPDATED_ICON);

        restAvatarIconMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAvatarIcon.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAvatarIcon))
            )
            .andExpect(status().isOk());

        // Validate the AvatarIcon in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAvatarIconUpdatableFieldsEquals(partialUpdatedAvatarIcon, getPersistedAvatarIcon(partialUpdatedAvatarIcon));
    }

    @Test
    @Transactional
    void patchNonExistingAvatarIcon() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        avatarIcon.setId(longCount.incrementAndGet());

        // Create the AvatarIcon
        AvatarIconDTO avatarIconDTO = avatarIconMapper.toDto(avatarIcon);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAvatarIconMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, avatarIconDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(avatarIconDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AvatarIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAvatarIcon() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        avatarIcon.setId(longCount.incrementAndGet());

        // Create the AvatarIcon
        AvatarIconDTO avatarIconDTO = avatarIconMapper.toDto(avatarIcon);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAvatarIconMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(avatarIconDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AvatarIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAvatarIcon() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        avatarIcon.setId(longCount.incrementAndGet());

        // Create the AvatarIcon
        AvatarIconDTO avatarIconDTO = avatarIconMapper.toDto(avatarIcon);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAvatarIconMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(avatarIconDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AvatarIcon in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAvatarIcon() throws Exception {
        // Initialize the database
        insertedAvatarIcon = avatarIconRepository.saveAndFlush(avatarIcon);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the avatarIcon
        restAvatarIconMockMvc
            .perform(delete(ENTITY_API_URL_ID, avatarIcon.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return avatarIconRepository.count();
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

    protected AvatarIcon getPersistedAvatarIcon(AvatarIcon avatarIcon) {
        return avatarIconRepository.findById(avatarIcon.getId()).orElseThrow();
    }

    protected void assertPersistedAvatarIconToMatchAllProperties(AvatarIcon expectedAvatarIcon) {
        assertAvatarIconAllPropertiesEquals(expectedAvatarIcon, getPersistedAvatarIcon(expectedAvatarIcon));
    }

    protected void assertPersistedAvatarIconToMatchUpdatableProperties(AvatarIcon expectedAvatarIcon) {
        assertAvatarIconAllUpdatablePropertiesEquals(expectedAvatarIcon, getPersistedAvatarIcon(expectedAvatarIcon));
    }
}
