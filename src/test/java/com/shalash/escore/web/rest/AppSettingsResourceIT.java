package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.AppSettingsAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.AppSettings;
import com.shalash.escore.domain.enumeration.LanguageType;
import com.shalash.escore.domain.enumeration.ThemeType;
import com.shalash.escore.repository.AppSettingsRepository;
import com.shalash.escore.service.dto.AppSettingsDTO;
import com.shalash.escore.service.mapper.AppSettingsMapper;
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
 * Integration tests for the {@link AppSettingsResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class AppSettingsResourceIT {

    private static final ThemeType DEFAULT_THEME = ThemeType.LIGHT;
    private static final ThemeType UPDATED_THEME = ThemeType.DARK;

    private static final LanguageType DEFAULT_LANGUAGE = LanguageType.AR;
    private static final LanguageType UPDATED_LANGUAGE = LanguageType.EN;

    private static final String DEFAULT_TWITTER_URL = "AAAAAAAAAA";
    private static final String UPDATED_TWITTER_URL = "BBBBBBBBBB";

    private static final String DEFAULT_INSTAGRAM_URL = "AAAAAAAAAA";
    private static final String UPDATED_INSTAGRAM_URL = "BBBBBBBBBB";

    private static final String DEFAULT_PRIVACY_POLICY = "AAAAAAAAAA";
    private static final String UPDATED_PRIVACY_POLICY = "BBBBBBBBBB";

    private static final String DEFAULT_ABOUT_US = "AAAAAAAAAA";
    private static final String UPDATED_ABOUT_US = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/app-settings";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AppSettingsRepository appSettingsRepository;

    @Autowired
    private AppSettingsMapper appSettingsMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAppSettingsMockMvc;

    private AppSettings appSettings;

    private AppSettings insertedAppSettings;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AppSettings createEntity() {
        return new AppSettings()
            .theme(DEFAULT_THEME)
            .language(DEFAULT_LANGUAGE)
            .twitterUrl(DEFAULT_TWITTER_URL)
            .instagramUrl(DEFAULT_INSTAGRAM_URL)
            .privacyPolicy(DEFAULT_PRIVACY_POLICY)
            .aboutUs(DEFAULT_ABOUT_US);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AppSettings createUpdatedEntity() {
        return new AppSettings()
            .theme(UPDATED_THEME)
            .language(UPDATED_LANGUAGE)
            .twitterUrl(UPDATED_TWITTER_URL)
            .instagramUrl(UPDATED_INSTAGRAM_URL)
            .privacyPolicy(UPDATED_PRIVACY_POLICY)
            .aboutUs(UPDATED_ABOUT_US);
    }

    @BeforeEach
    void initTest() {
        appSettings = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAppSettings != null) {
            appSettingsRepository.delete(insertedAppSettings);
            insertedAppSettings = null;
        }
    }

    @Test
    @Transactional
    void createAppSettings() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the AppSettings
        AppSettingsDTO appSettingsDTO = appSettingsMapper.toDto(appSettings);
        var returnedAppSettingsDTO = om.readValue(
            restAppSettingsMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(appSettingsDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AppSettingsDTO.class
        );

        // Validate the AppSettings in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAppSettings = appSettingsMapper.toEntity(returnedAppSettingsDTO);
        assertAppSettingsUpdatableFieldsEquals(returnedAppSettings, getPersistedAppSettings(returnedAppSettings));

        insertedAppSettings = returnedAppSettings;
    }

    @Test
    @Transactional
    void createAppSettingsWithExistingId() throws Exception {
        // Create the AppSettings with an existing ID
        appSettings.setId(1L);
        AppSettingsDTO appSettingsDTO = appSettingsMapper.toDto(appSettings);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAppSettingsMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(appSettingsDTO)))
            .andExpect(status().isBadRequest());

        // Validate the AppSettings in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllAppSettings() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList
        restAppSettingsMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(appSettings.getId().intValue())))
            .andExpect(jsonPath("$.[*].theme").value(hasItem(DEFAULT_THEME.toString())))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE.toString())))
            .andExpect(jsonPath("$.[*].twitterUrl").value(hasItem(DEFAULT_TWITTER_URL)))
            .andExpect(jsonPath("$.[*].instagramUrl").value(hasItem(DEFAULT_INSTAGRAM_URL)))
            .andExpect(jsonPath("$.[*].privacyPolicy").value(hasItem(DEFAULT_PRIVACY_POLICY)))
            .andExpect(jsonPath("$.[*].aboutUs").value(hasItem(DEFAULT_ABOUT_US)));
    }

    @Test
    @Transactional
    void getAppSettings() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get the appSettings
        restAppSettingsMockMvc
            .perform(get(ENTITY_API_URL_ID, appSettings.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(appSettings.getId().intValue()))
            .andExpect(jsonPath("$.theme").value(DEFAULT_THEME.toString()))
            .andExpect(jsonPath("$.language").value(DEFAULT_LANGUAGE.toString()))
            .andExpect(jsonPath("$.twitterUrl").value(DEFAULT_TWITTER_URL))
            .andExpect(jsonPath("$.instagramUrl").value(DEFAULT_INSTAGRAM_URL))
            .andExpect(jsonPath("$.privacyPolicy").value(DEFAULT_PRIVACY_POLICY))
            .andExpect(jsonPath("$.aboutUs").value(DEFAULT_ABOUT_US));
    }

    @Test
    @Transactional
    void getAppSettingsByIdFiltering() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        Long id = appSettings.getId();

        defaultAppSettingsFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAppSettingsFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAppSettingsFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAppSettingsByThemeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where theme equals to
        defaultAppSettingsFiltering("theme.equals=" + DEFAULT_THEME, "theme.equals=" + UPDATED_THEME);
    }

    @Test
    @Transactional
    void getAllAppSettingsByThemeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where theme in
        defaultAppSettingsFiltering("theme.in=" + DEFAULT_THEME + "," + UPDATED_THEME, "theme.in=" + UPDATED_THEME);
    }

    @Test
    @Transactional
    void getAllAppSettingsByThemeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where theme is not null
        defaultAppSettingsFiltering("theme.specified=true", "theme.specified=false");
    }

    @Test
    @Transactional
    void getAllAppSettingsByLanguageIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where language equals to
        defaultAppSettingsFiltering("language.equals=" + DEFAULT_LANGUAGE, "language.equals=" + UPDATED_LANGUAGE);
    }

    @Test
    @Transactional
    void getAllAppSettingsByLanguageIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where language in
        defaultAppSettingsFiltering("language.in=" + DEFAULT_LANGUAGE + "," + UPDATED_LANGUAGE, "language.in=" + UPDATED_LANGUAGE);
    }

    @Test
    @Transactional
    void getAllAppSettingsByLanguageIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where language is not null
        defaultAppSettingsFiltering("language.specified=true", "language.specified=false");
    }

    @Test
    @Transactional
    void getAllAppSettingsByTwitterUrlIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where twitterUrl equals to
        defaultAppSettingsFiltering("twitterUrl.equals=" + DEFAULT_TWITTER_URL, "twitterUrl.equals=" + UPDATED_TWITTER_URL);
    }

    @Test
    @Transactional
    void getAllAppSettingsByTwitterUrlIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where twitterUrl in
        defaultAppSettingsFiltering(
            "twitterUrl.in=" + DEFAULT_TWITTER_URL + "," + UPDATED_TWITTER_URL,
            "twitterUrl.in=" + UPDATED_TWITTER_URL
        );
    }

    @Test
    @Transactional
    void getAllAppSettingsByTwitterUrlIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where twitterUrl is not null
        defaultAppSettingsFiltering("twitterUrl.specified=true", "twitterUrl.specified=false");
    }

    @Test
    @Transactional
    void getAllAppSettingsByTwitterUrlContainsSomething() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where twitterUrl contains
        defaultAppSettingsFiltering("twitterUrl.contains=" + DEFAULT_TWITTER_URL, "twitterUrl.contains=" + UPDATED_TWITTER_URL);
    }

    @Test
    @Transactional
    void getAllAppSettingsByTwitterUrlNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where twitterUrl does not contain
        defaultAppSettingsFiltering("twitterUrl.doesNotContain=" + UPDATED_TWITTER_URL, "twitterUrl.doesNotContain=" + DEFAULT_TWITTER_URL);
    }

    @Test
    @Transactional
    void getAllAppSettingsByInstagramUrlIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where instagramUrl equals to
        defaultAppSettingsFiltering("instagramUrl.equals=" + DEFAULT_INSTAGRAM_URL, "instagramUrl.equals=" + UPDATED_INSTAGRAM_URL);
    }

    @Test
    @Transactional
    void getAllAppSettingsByInstagramUrlIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where instagramUrl in
        defaultAppSettingsFiltering(
            "instagramUrl.in=" + DEFAULT_INSTAGRAM_URL + "," + UPDATED_INSTAGRAM_URL,
            "instagramUrl.in=" + UPDATED_INSTAGRAM_URL
        );
    }

    @Test
    @Transactional
    void getAllAppSettingsByInstagramUrlIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where instagramUrl is not null
        defaultAppSettingsFiltering("instagramUrl.specified=true", "instagramUrl.specified=false");
    }

    @Test
    @Transactional
    void getAllAppSettingsByInstagramUrlContainsSomething() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where instagramUrl contains
        defaultAppSettingsFiltering("instagramUrl.contains=" + DEFAULT_INSTAGRAM_URL, "instagramUrl.contains=" + UPDATED_INSTAGRAM_URL);
    }

    @Test
    @Transactional
    void getAllAppSettingsByInstagramUrlNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        // Get all the appSettingsList where instagramUrl does not contain
        defaultAppSettingsFiltering(
            "instagramUrl.doesNotContain=" + UPDATED_INSTAGRAM_URL,
            "instagramUrl.doesNotContain=" + DEFAULT_INSTAGRAM_URL
        );
    }

    private void defaultAppSettingsFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAppSettingsShouldBeFound(shouldBeFound);
        defaultAppSettingsShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAppSettingsShouldBeFound(String filter) throws Exception {
        restAppSettingsMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(appSettings.getId().intValue())))
            .andExpect(jsonPath("$.[*].theme").value(hasItem(DEFAULT_THEME.toString())))
            .andExpect(jsonPath("$.[*].language").value(hasItem(DEFAULT_LANGUAGE.toString())))
            .andExpect(jsonPath("$.[*].twitterUrl").value(hasItem(DEFAULT_TWITTER_URL)))
            .andExpect(jsonPath("$.[*].instagramUrl").value(hasItem(DEFAULT_INSTAGRAM_URL)))
            .andExpect(jsonPath("$.[*].privacyPolicy").value(hasItem(DEFAULT_PRIVACY_POLICY)))
            .andExpect(jsonPath("$.[*].aboutUs").value(hasItem(DEFAULT_ABOUT_US)));

        // Check, that the count call also returns 1
        restAppSettingsMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAppSettingsShouldNotBeFound(String filter) throws Exception {
        restAppSettingsMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAppSettingsMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAppSettings() throws Exception {
        // Get the appSettings
        restAppSettingsMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAppSettings() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the appSettings
        AppSettings updatedAppSettings = appSettingsRepository.findById(appSettings.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAppSettings are not directly saved in db
        em.detach(updatedAppSettings);
        updatedAppSettings
            .theme(UPDATED_THEME)
            .language(UPDATED_LANGUAGE)
            .twitterUrl(UPDATED_TWITTER_URL)
            .instagramUrl(UPDATED_INSTAGRAM_URL)
            .privacyPolicy(UPDATED_PRIVACY_POLICY)
            .aboutUs(UPDATED_ABOUT_US);
        AppSettingsDTO appSettingsDTO = appSettingsMapper.toDto(updatedAppSettings);

        restAppSettingsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, appSettingsDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(appSettingsDTO))
            )
            .andExpect(status().isOk());

        // Validate the AppSettings in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAppSettingsToMatchAllProperties(updatedAppSettings);
    }

    @Test
    @Transactional
    void putNonExistingAppSettings() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        appSettings.setId(longCount.incrementAndGet());

        // Create the AppSettings
        AppSettingsDTO appSettingsDTO = appSettingsMapper.toDto(appSettings);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAppSettingsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, appSettingsDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(appSettingsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AppSettings in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAppSettings() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        appSettings.setId(longCount.incrementAndGet());

        // Create the AppSettings
        AppSettingsDTO appSettingsDTO = appSettingsMapper.toDto(appSettings);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAppSettingsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(appSettingsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AppSettings in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAppSettings() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        appSettings.setId(longCount.incrementAndGet());

        // Create the AppSettings
        AppSettingsDTO appSettingsDTO = appSettingsMapper.toDto(appSettings);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAppSettingsMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(appSettingsDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AppSettings in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAppSettingsWithPatch() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the appSettings using partial update
        AppSettings partialUpdatedAppSettings = new AppSettings();
        partialUpdatedAppSettings.setId(appSettings.getId());

        partialUpdatedAppSettings
            .theme(UPDATED_THEME)
            .language(UPDATED_LANGUAGE)
            .privacyPolicy(UPDATED_PRIVACY_POLICY)
            .aboutUs(UPDATED_ABOUT_US);

        restAppSettingsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAppSettings.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAppSettings))
            )
            .andExpect(status().isOk());

        // Validate the AppSettings in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAppSettingsUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedAppSettings, appSettings),
            getPersistedAppSettings(appSettings)
        );
    }

    @Test
    @Transactional
    void fullUpdateAppSettingsWithPatch() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the appSettings using partial update
        AppSettings partialUpdatedAppSettings = new AppSettings();
        partialUpdatedAppSettings.setId(appSettings.getId());

        partialUpdatedAppSettings
            .theme(UPDATED_THEME)
            .language(UPDATED_LANGUAGE)
            .twitterUrl(UPDATED_TWITTER_URL)
            .instagramUrl(UPDATED_INSTAGRAM_URL)
            .privacyPolicy(UPDATED_PRIVACY_POLICY)
            .aboutUs(UPDATED_ABOUT_US);

        restAppSettingsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAppSettings.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAppSettings))
            )
            .andExpect(status().isOk());

        // Validate the AppSettings in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAppSettingsUpdatableFieldsEquals(partialUpdatedAppSettings, getPersistedAppSettings(partialUpdatedAppSettings));
    }

    @Test
    @Transactional
    void patchNonExistingAppSettings() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        appSettings.setId(longCount.incrementAndGet());

        // Create the AppSettings
        AppSettingsDTO appSettingsDTO = appSettingsMapper.toDto(appSettings);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAppSettingsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, appSettingsDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(appSettingsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AppSettings in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAppSettings() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        appSettings.setId(longCount.incrementAndGet());

        // Create the AppSettings
        AppSettingsDTO appSettingsDTO = appSettingsMapper.toDto(appSettings);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAppSettingsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(appSettingsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AppSettings in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAppSettings() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        appSettings.setId(longCount.incrementAndGet());

        // Create the AppSettings
        AppSettingsDTO appSettingsDTO = appSettingsMapper.toDto(appSettings);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAppSettingsMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(appSettingsDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AppSettings in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAppSettings() throws Exception {
        // Initialize the database
        insertedAppSettings = appSettingsRepository.saveAndFlush(appSettings);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the appSettings
        restAppSettingsMockMvc
            .perform(delete(ENTITY_API_URL_ID, appSettings.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return appSettingsRepository.count();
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

    protected AppSettings getPersistedAppSettings(AppSettings appSettings) {
        return appSettingsRepository.findById(appSettings.getId()).orElseThrow();
    }

    protected void assertPersistedAppSettingsToMatchAllProperties(AppSettings expectedAppSettings) {
        assertAppSettingsAllPropertiesEquals(expectedAppSettings, getPersistedAppSettings(expectedAppSettings));
    }

    protected void assertPersistedAppSettingsToMatchUpdatableProperties(AppSettings expectedAppSettings) {
        assertAppSettingsAllUpdatablePropertiesEquals(expectedAppSettings, getPersistedAppSettings(expectedAppSettings));
    }
}
