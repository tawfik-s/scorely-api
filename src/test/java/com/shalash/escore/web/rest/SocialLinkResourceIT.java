package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.SocialLinkAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.SocialLink;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.repository.SocialLinkRepository;
import com.shalash.escore.service.dto.SocialLinkDTO;
import com.shalash.escore.service.mapper.SocialLinkMapper;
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
 * Integration tests for the {@link SocialLinkResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SocialLinkResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_ICON = "AAAAAAAAAA";
    private static final String UPDATED_ICON = "BBBBBBBBBB";

    private static final String DEFAULT_URL = "AAAAAAAAAA";
    private static final String UPDATED_URL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/social-links";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SocialLinkRepository socialLinkRepository;

    @Autowired
    private SocialLinkMapper socialLinkMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSocialLinkMockMvc;

    private SocialLink socialLink;

    private SocialLink insertedSocialLink;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SocialLink createEntity() {
        return new SocialLink().name(DEFAULT_NAME).icon(DEFAULT_ICON).url(DEFAULT_URL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SocialLink createUpdatedEntity() {
        return new SocialLink().name(UPDATED_NAME).icon(UPDATED_ICON).url(UPDATED_URL);
    }

    @BeforeEach
    void initTest() {
        socialLink = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedSocialLink != null) {
            socialLinkRepository.delete(insertedSocialLink);
            insertedSocialLink = null;
        }
    }

    @Test
    @Transactional
    void createSocialLink() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the SocialLink
        SocialLinkDTO socialLinkDTO = socialLinkMapper.toDto(socialLink);
        var returnedSocialLinkDTO = om.readValue(
            restSocialLinkMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(socialLinkDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SocialLinkDTO.class
        );

        // Validate the SocialLink in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedSocialLink = socialLinkMapper.toEntity(returnedSocialLinkDTO);
        assertSocialLinkUpdatableFieldsEquals(returnedSocialLink, getPersistedSocialLink(returnedSocialLink));

        insertedSocialLink = returnedSocialLink;
    }

    @Test
    @Transactional
    void createSocialLinkWithExistingId() throws Exception {
        // Create the SocialLink with an existing ID
        socialLink.setId(1L);
        SocialLinkDTO socialLinkDTO = socialLinkMapper.toDto(socialLink);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSocialLinkMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(socialLinkDTO)))
            .andExpect(status().isBadRequest());

        // Validate the SocialLink in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        socialLink.setName(null);

        // Create the SocialLink, which fails.
        SocialLinkDTO socialLinkDTO = socialLinkMapper.toDto(socialLink);

        restSocialLinkMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(socialLinkDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkUrlIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        socialLink.setUrl(null);

        // Create the SocialLink, which fails.
        SocialLinkDTO socialLinkDTO = socialLinkMapper.toDto(socialLink);

        restSocialLinkMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(socialLinkDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllSocialLinks() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList
        restSocialLinkMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(socialLink.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].icon").value(hasItem(DEFAULT_ICON)))
            .andExpect(jsonPath("$.[*].url").value(hasItem(DEFAULT_URL)));
    }

    @Test
    @Transactional
    void getSocialLink() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get the socialLink
        restSocialLinkMockMvc
            .perform(get(ENTITY_API_URL_ID, socialLink.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(socialLink.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.icon").value(DEFAULT_ICON))
            .andExpect(jsonPath("$.url").value(DEFAULT_URL));
    }

    @Test
    @Transactional
    void getSocialLinksByIdFiltering() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        Long id = socialLink.getId();

        defaultSocialLinkFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultSocialLinkFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultSocialLinkFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllSocialLinksByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where name equals to
        defaultSocialLinkFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllSocialLinksByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where name in
        defaultSocialLinkFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllSocialLinksByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where name is not null
        defaultSocialLinkFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllSocialLinksByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where name contains
        defaultSocialLinkFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllSocialLinksByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where name does not contain
        defaultSocialLinkFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    @Test
    @Transactional
    void getAllSocialLinksByIconIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where icon equals to
        defaultSocialLinkFiltering("icon.equals=" + DEFAULT_ICON, "icon.equals=" + UPDATED_ICON);
    }

    @Test
    @Transactional
    void getAllSocialLinksByIconIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where icon in
        defaultSocialLinkFiltering("icon.in=" + DEFAULT_ICON + "," + UPDATED_ICON, "icon.in=" + UPDATED_ICON);
    }

    @Test
    @Transactional
    void getAllSocialLinksByIconIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where icon is not null
        defaultSocialLinkFiltering("icon.specified=true", "icon.specified=false");
    }

    @Test
    @Transactional
    void getAllSocialLinksByIconContainsSomething() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where icon contains
        defaultSocialLinkFiltering("icon.contains=" + DEFAULT_ICON, "icon.contains=" + UPDATED_ICON);
    }

    @Test
    @Transactional
    void getAllSocialLinksByIconNotContainsSomething() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where icon does not contain
        defaultSocialLinkFiltering("icon.doesNotContain=" + UPDATED_ICON, "icon.doesNotContain=" + DEFAULT_ICON);
    }

    @Test
    @Transactional
    void getAllSocialLinksByUrlIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where url equals to
        defaultSocialLinkFiltering("url.equals=" + DEFAULT_URL, "url.equals=" + UPDATED_URL);
    }

    @Test
    @Transactional
    void getAllSocialLinksByUrlIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where url in
        defaultSocialLinkFiltering("url.in=" + DEFAULT_URL + "," + UPDATED_URL, "url.in=" + UPDATED_URL);
    }

    @Test
    @Transactional
    void getAllSocialLinksByUrlIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where url is not null
        defaultSocialLinkFiltering("url.specified=true", "url.specified=false");
    }

    @Test
    @Transactional
    void getAllSocialLinksByUrlContainsSomething() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where url contains
        defaultSocialLinkFiltering("url.contains=" + DEFAULT_URL, "url.contains=" + UPDATED_URL);
    }

    @Test
    @Transactional
    void getAllSocialLinksByUrlNotContainsSomething() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        // Get all the socialLinkList where url does not contain
        defaultSocialLinkFiltering("url.doesNotContain=" + UPDATED_URL, "url.doesNotContain=" + DEFAULT_URL);
    }

    @Test
    @Transactional
    void getAllSocialLinksByPlayerIsEqualToSomething() throws Exception {
        Player player;
        if (TestUtil.findAll(em, Player.class).isEmpty()) {
            socialLinkRepository.saveAndFlush(socialLink);
            player = PlayerResourceIT.createEntity();
        } else {
            player = TestUtil.findAll(em, Player.class).get(0);
        }
        em.persist(player);
        em.flush();
        socialLink.setPlayer(player);
        socialLinkRepository.saveAndFlush(socialLink);
        Long playerId = player.getId();
        // Get all the socialLinkList where player equals to playerId
        defaultSocialLinkShouldBeFound("playerId.equals=" + playerId);

        // Get all the socialLinkList where player equals to (playerId + 1)
        defaultSocialLinkShouldNotBeFound("playerId.equals=" + (playerId + 1));
    }

    @Test
    @Transactional
    void getAllSocialLinksByTeamIsEqualToSomething() throws Exception {
        Team team;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            socialLinkRepository.saveAndFlush(socialLink);
            team = TeamResourceIT.createEntity();
        } else {
            team = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(team);
        em.flush();
        socialLink.setTeam(team);
        socialLinkRepository.saveAndFlush(socialLink);
        Long teamId = team.getId();
        // Get all the socialLinkList where team equals to teamId
        defaultSocialLinkShouldBeFound("teamId.equals=" + teamId);

        // Get all the socialLinkList where team equals to (teamId + 1)
        defaultSocialLinkShouldNotBeFound("teamId.equals=" + (teamId + 1));
    }

    @Test
    @Transactional
    void getAllSocialLinksByTournamentIsEqualToSomething() throws Exception {
        Tournament tournament;
        if (TestUtil.findAll(em, Tournament.class).isEmpty()) {
            socialLinkRepository.saveAndFlush(socialLink);
            tournament = TournamentResourceIT.createEntity();
        } else {
            tournament = TestUtil.findAll(em, Tournament.class).get(0);
        }
        em.persist(tournament);
        em.flush();
        socialLink.setTournament(tournament);
        socialLinkRepository.saveAndFlush(socialLink);
        Long tournamentId = tournament.getId();
        // Get all the socialLinkList where tournament equals to tournamentId
        defaultSocialLinkShouldBeFound("tournamentId.equals=" + tournamentId);

        // Get all the socialLinkList where tournament equals to (tournamentId + 1)
        defaultSocialLinkShouldNotBeFound("tournamentId.equals=" + (tournamentId + 1));
    }

    private void defaultSocialLinkFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultSocialLinkShouldBeFound(shouldBeFound);
        defaultSocialLinkShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultSocialLinkShouldBeFound(String filter) throws Exception {
        restSocialLinkMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(socialLink.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].icon").value(hasItem(DEFAULT_ICON)))
            .andExpect(jsonPath("$.[*].url").value(hasItem(DEFAULT_URL)));

        // Check, that the count call also returns 1
        restSocialLinkMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultSocialLinkShouldNotBeFound(String filter) throws Exception {
        restSocialLinkMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restSocialLinkMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingSocialLink() throws Exception {
        // Get the socialLink
        restSocialLinkMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSocialLink() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the socialLink
        SocialLink updatedSocialLink = socialLinkRepository.findById(socialLink.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSocialLink are not directly saved in db
        em.detach(updatedSocialLink);
        updatedSocialLink.name(UPDATED_NAME).icon(UPDATED_ICON).url(UPDATED_URL);
        SocialLinkDTO socialLinkDTO = socialLinkMapper.toDto(updatedSocialLink);

        restSocialLinkMockMvc
            .perform(
                put(ENTITY_API_URL_ID, socialLinkDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(socialLinkDTO))
            )
            .andExpect(status().isOk());

        // Validate the SocialLink in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSocialLinkToMatchAllProperties(updatedSocialLink);
    }

    @Test
    @Transactional
    void putNonExistingSocialLink() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        socialLink.setId(longCount.incrementAndGet());

        // Create the SocialLink
        SocialLinkDTO socialLinkDTO = socialLinkMapper.toDto(socialLink);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSocialLinkMockMvc
            .perform(
                put(ENTITY_API_URL_ID, socialLinkDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(socialLinkDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SocialLink in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSocialLink() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        socialLink.setId(longCount.incrementAndGet());

        // Create the SocialLink
        SocialLinkDTO socialLinkDTO = socialLinkMapper.toDto(socialLink);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSocialLinkMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(socialLinkDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SocialLink in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSocialLink() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        socialLink.setId(longCount.incrementAndGet());

        // Create the SocialLink
        SocialLinkDTO socialLinkDTO = socialLinkMapper.toDto(socialLink);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSocialLinkMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(socialLinkDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SocialLink in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSocialLinkWithPatch() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the socialLink using partial update
        SocialLink partialUpdatedSocialLink = new SocialLink();
        partialUpdatedSocialLink.setId(socialLink.getId());

        partialUpdatedSocialLink.name(UPDATED_NAME).url(UPDATED_URL);

        restSocialLinkMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSocialLink.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSocialLink))
            )
            .andExpect(status().isOk());

        // Validate the SocialLink in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSocialLinkUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedSocialLink, socialLink),
            getPersistedSocialLink(socialLink)
        );
    }

    @Test
    @Transactional
    void fullUpdateSocialLinkWithPatch() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the socialLink using partial update
        SocialLink partialUpdatedSocialLink = new SocialLink();
        partialUpdatedSocialLink.setId(socialLink.getId());

        partialUpdatedSocialLink.name(UPDATED_NAME).icon(UPDATED_ICON).url(UPDATED_URL);

        restSocialLinkMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSocialLink.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSocialLink))
            )
            .andExpect(status().isOk());

        // Validate the SocialLink in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSocialLinkUpdatableFieldsEquals(partialUpdatedSocialLink, getPersistedSocialLink(partialUpdatedSocialLink));
    }

    @Test
    @Transactional
    void patchNonExistingSocialLink() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        socialLink.setId(longCount.incrementAndGet());

        // Create the SocialLink
        SocialLinkDTO socialLinkDTO = socialLinkMapper.toDto(socialLink);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSocialLinkMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, socialLinkDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(socialLinkDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SocialLink in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSocialLink() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        socialLink.setId(longCount.incrementAndGet());

        // Create the SocialLink
        SocialLinkDTO socialLinkDTO = socialLinkMapper.toDto(socialLink);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSocialLinkMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(socialLinkDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SocialLink in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSocialLink() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        socialLink.setId(longCount.incrementAndGet());

        // Create the SocialLink
        SocialLinkDTO socialLinkDTO = socialLinkMapper.toDto(socialLink);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSocialLinkMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(socialLinkDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SocialLink in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSocialLink() throws Exception {
        // Initialize the database
        insertedSocialLink = socialLinkRepository.saveAndFlush(socialLink);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the socialLink
        restSocialLinkMockMvc
            .perform(delete(ENTITY_API_URL_ID, socialLink.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return socialLinkRepository.count();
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

    protected SocialLink getPersistedSocialLink(SocialLink socialLink) {
        return socialLinkRepository.findById(socialLink.getId()).orElseThrow();
    }

    protected void assertPersistedSocialLinkToMatchAllProperties(SocialLink expectedSocialLink) {
        assertSocialLinkAllPropertiesEquals(expectedSocialLink, getPersistedSocialLink(expectedSocialLink));
    }

    protected void assertPersistedSocialLinkToMatchUpdatableProperties(SocialLink expectedSocialLink) {
        assertSocialLinkAllUpdatablePropertiesEquals(expectedSocialLink, getPersistedSocialLink(expectedSocialLink));
    }
}
