package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.SupportTicketAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static com.shalash.escore.web.rest.TestUtil.sameInstant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.SupportTicket;
import com.shalash.escore.domain.User;
import com.shalash.escore.domain.enumeration.TicketStatus;
import com.shalash.escore.repository.SupportTicketRepository;
import com.shalash.escore.repository.UserRepository;
import com.shalash.escore.service.dto.SupportTicketDTO;
import com.shalash.escore.service.mapper.SupportTicketMapper;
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
 * Integration tests for the {@link SupportTicketResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SupportTicketResourceIT {

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String DEFAULT_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_PHONE = "BBBBBBBBBB";

    private static final TicketStatus DEFAULT_STATUS = TicketStatus.NEW;
    private static final TicketStatus UPDATED_STATUS = TicketStatus.IN_REVIEW;

    private static final ZonedDateTime DEFAULT_CREATED_AT = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
    private static final ZonedDateTime UPDATED_CREATED_AT = ZonedDateTime.now(ZoneId.systemDefault()).withNano(0);
    private static final ZonedDateTime SMALLER_CREATED_AT = ZonedDateTime.ofInstant(Instant.ofEpochMilli(-1L), ZoneOffset.UTC);

    private static final ZonedDateTime DEFAULT_UPDATED_AT = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
    private static final ZonedDateTime UPDATED_UPDATED_AT = ZonedDateTime.now(ZoneId.systemDefault()).withNano(0);
    private static final ZonedDateTime SMALLER_UPDATED_AT = ZonedDateTime.ofInstant(Instant.ofEpochMilli(-1L), ZoneOffset.UTC);

    private static final ZonedDateTime DEFAULT_REPLIED_AT = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
    private static final ZonedDateTime UPDATED_REPLIED_AT = ZonedDateTime.now(ZoneId.systemDefault()).withNano(0);
    private static final ZonedDateTime SMALLER_REPLIED_AT = ZonedDateTime.ofInstant(Instant.ofEpochMilli(-1L), ZoneOffset.UTC);

    private static final String DEFAULT_REPLY_MESSAGE = "AAAAAAAAAA";
    private static final String UPDATED_REPLY_MESSAGE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/support-tickets";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SupportTicketRepository supportTicketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SupportTicketMapper supportTicketMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSupportTicketMockMvc;

    private SupportTicket supportTicket;

    private SupportTicket insertedSupportTicket;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SupportTicket createEntity() {
        return new SupportTicket()
            .title(DEFAULT_TITLE)
            .description(DEFAULT_DESCRIPTION)
            .email(DEFAULT_EMAIL)
            .phone(DEFAULT_PHONE)
            .status(DEFAULT_STATUS)
            .createdAt(DEFAULT_CREATED_AT)
            .updatedAt(DEFAULT_UPDATED_AT)
            .repliedAt(DEFAULT_REPLIED_AT)
            .replyMessage(DEFAULT_REPLY_MESSAGE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SupportTicket createUpdatedEntity() {
        return new SupportTicket()
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .status(UPDATED_STATUS)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT)
            .repliedAt(UPDATED_REPLIED_AT)
            .replyMessage(UPDATED_REPLY_MESSAGE);
    }

    @BeforeEach
    void initTest() {
        supportTicket = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedSupportTicket != null) {
            supportTicketRepository.delete(insertedSupportTicket);
            insertedSupportTicket = null;
        }
    }

    @Test
    @Transactional
    void createSupportTicket() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);
        var returnedSupportTicketDTO = om.readValue(
            restSupportTicketMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(supportTicketDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SupportTicketDTO.class
        );

        // Validate the SupportTicket in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedSupportTicket = supportTicketMapper.toEntity(returnedSupportTicketDTO);
        assertSupportTicketUpdatableFieldsEquals(returnedSupportTicket, getPersistedSupportTicket(returnedSupportTicket));

        insertedSupportTicket = returnedSupportTicket;
    }

    @Test
    @Transactional
    void createSupportTicketWithExistingId() throws Exception {
        // Create the SupportTicket with an existing ID
        supportTicket.setId(1L);
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSupportTicketMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(supportTicketDTO)))
            .andExpect(status().isBadRequest());

        // Validate the SupportTicket in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTitleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        supportTicket.setTitle(null);

        // Create the SupportTicket, which fails.
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        restSupportTicketMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(supportTicketDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEmailIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        supportTicket.setEmail(null);

        // Create the SupportTicket, which fails.
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        restSupportTicketMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(supportTicketDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllSupportTickets() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList
        restSupportTicketMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(supportTicket.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(sameInstant(DEFAULT_CREATED_AT))))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(sameInstant(DEFAULT_UPDATED_AT))))
            .andExpect(jsonPath("$.[*].repliedAt").value(hasItem(sameInstant(DEFAULT_REPLIED_AT))))
            .andExpect(jsonPath("$.[*].replyMessage").value(hasItem(DEFAULT_REPLY_MESSAGE)));
    }

    @Test
    @Transactional
    void getSupportTicket() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get the supportTicket
        restSupportTicketMockMvc
            .perform(get(ENTITY_API_URL_ID, supportTicket.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(supportTicket.getId().intValue()))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL))
            .andExpect(jsonPath("$.phone").value(DEFAULT_PHONE))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.createdAt").value(sameInstant(DEFAULT_CREATED_AT)))
            .andExpect(jsonPath("$.updatedAt").value(sameInstant(DEFAULT_UPDATED_AT)))
            .andExpect(jsonPath("$.repliedAt").value(sameInstant(DEFAULT_REPLIED_AT)))
            .andExpect(jsonPath("$.replyMessage").value(DEFAULT_REPLY_MESSAGE));
    }

    @Test
    @Transactional
    void getSupportTicketsByIdFiltering() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        Long id = supportTicket.getId();

        defaultSupportTicketFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultSupportTicketFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultSupportTicketFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTitleIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where title equals to
        defaultSupportTicketFiltering("title.equals=" + DEFAULT_TITLE, "title.equals=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTitleIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where title in
        defaultSupportTicketFiltering("title.in=" + DEFAULT_TITLE + "," + UPDATED_TITLE, "title.in=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTitleIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where title is not null
        defaultSupportTicketFiltering("title.specified=true", "title.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTitleContainsSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where title contains
        defaultSupportTicketFiltering("title.contains=" + DEFAULT_TITLE, "title.contains=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByTitleNotContainsSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where title does not contain
        defaultSupportTicketFiltering("title.doesNotContain=" + UPDATED_TITLE, "title.doesNotContain=" + DEFAULT_TITLE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEmailIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where email equals to
        defaultSupportTicketFiltering("email.equals=" + DEFAULT_EMAIL, "email.equals=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEmailIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where email in
        defaultSupportTicketFiltering("email.in=" + DEFAULT_EMAIL + "," + UPDATED_EMAIL, "email.in=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEmailIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where email is not null
        defaultSupportTicketFiltering("email.specified=true", "email.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEmailContainsSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where email contains
        defaultSupportTicketFiltering("email.contains=" + DEFAULT_EMAIL, "email.contains=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByEmailNotContainsSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where email does not contain
        defaultSupportTicketFiltering("email.doesNotContain=" + UPDATED_EMAIL, "email.doesNotContain=" + DEFAULT_EMAIL);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByPhoneIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where phone equals to
        defaultSupportTicketFiltering("phone.equals=" + DEFAULT_PHONE, "phone.equals=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByPhoneIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where phone in
        defaultSupportTicketFiltering("phone.in=" + DEFAULT_PHONE + "," + UPDATED_PHONE, "phone.in=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByPhoneIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where phone is not null
        defaultSupportTicketFiltering("phone.specified=true", "phone.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByPhoneContainsSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where phone contains
        defaultSupportTicketFiltering("phone.contains=" + DEFAULT_PHONE, "phone.contains=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByPhoneNotContainsSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where phone does not contain
        defaultSupportTicketFiltering("phone.doesNotContain=" + UPDATED_PHONE, "phone.doesNotContain=" + DEFAULT_PHONE);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where status equals to
        defaultSupportTicketFiltering("status.equals=" + DEFAULT_STATUS, "status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where status in
        defaultSupportTicketFiltering("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS, "status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where status is not null
        defaultSupportTicketFiltering("status.specified=true", "status.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCreatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where createdAt equals to
        defaultSupportTicketFiltering("createdAt.equals=" + DEFAULT_CREATED_AT, "createdAt.equals=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCreatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where createdAt in
        defaultSupportTicketFiltering(
            "createdAt.in=" + DEFAULT_CREATED_AT + "," + UPDATED_CREATED_AT,
            "createdAt.in=" + UPDATED_CREATED_AT
        );
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCreatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where createdAt is not null
        defaultSupportTicketFiltering("createdAt.specified=true", "createdAt.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCreatedAtIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where createdAt is greater than or equal to
        defaultSupportTicketFiltering(
            "createdAt.greaterThanOrEqual=" + DEFAULT_CREATED_AT,
            "createdAt.greaterThanOrEqual=" + UPDATED_CREATED_AT
        );
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCreatedAtIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where createdAt is less than or equal to
        defaultSupportTicketFiltering("createdAt.lessThanOrEqual=" + DEFAULT_CREATED_AT, "createdAt.lessThanOrEqual=" + SMALLER_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCreatedAtIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where createdAt is less than
        defaultSupportTicketFiltering("createdAt.lessThan=" + UPDATED_CREATED_AT, "createdAt.lessThan=" + DEFAULT_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByCreatedAtIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where createdAt is greater than
        defaultSupportTicketFiltering("createdAt.greaterThan=" + SMALLER_CREATED_AT, "createdAt.greaterThan=" + DEFAULT_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByUpdatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where updatedAt equals to
        defaultSupportTicketFiltering("updatedAt.equals=" + DEFAULT_UPDATED_AT, "updatedAt.equals=" + UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByUpdatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where updatedAt in
        defaultSupportTicketFiltering(
            "updatedAt.in=" + DEFAULT_UPDATED_AT + "," + UPDATED_UPDATED_AT,
            "updatedAt.in=" + UPDATED_UPDATED_AT
        );
    }

    @Test
    @Transactional
    void getAllSupportTicketsByUpdatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where updatedAt is not null
        defaultSupportTicketFiltering("updatedAt.specified=true", "updatedAt.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByUpdatedAtIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where updatedAt is greater than or equal to
        defaultSupportTicketFiltering(
            "updatedAt.greaterThanOrEqual=" + DEFAULT_UPDATED_AT,
            "updatedAt.greaterThanOrEqual=" + UPDATED_UPDATED_AT
        );
    }

    @Test
    @Transactional
    void getAllSupportTicketsByUpdatedAtIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where updatedAt is less than or equal to
        defaultSupportTicketFiltering("updatedAt.lessThanOrEqual=" + DEFAULT_UPDATED_AT, "updatedAt.lessThanOrEqual=" + SMALLER_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByUpdatedAtIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where updatedAt is less than
        defaultSupportTicketFiltering("updatedAt.lessThan=" + UPDATED_UPDATED_AT, "updatedAt.lessThan=" + DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByUpdatedAtIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where updatedAt is greater than
        defaultSupportTicketFiltering("updatedAt.greaterThan=" + SMALLER_UPDATED_AT, "updatedAt.greaterThan=" + DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByRepliedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where repliedAt equals to
        defaultSupportTicketFiltering("repliedAt.equals=" + DEFAULT_REPLIED_AT, "repliedAt.equals=" + UPDATED_REPLIED_AT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByRepliedAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where repliedAt in
        defaultSupportTicketFiltering(
            "repliedAt.in=" + DEFAULT_REPLIED_AT + "," + UPDATED_REPLIED_AT,
            "repliedAt.in=" + UPDATED_REPLIED_AT
        );
    }

    @Test
    @Transactional
    void getAllSupportTicketsByRepliedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where repliedAt is not null
        defaultSupportTicketFiltering("repliedAt.specified=true", "repliedAt.specified=false");
    }

    @Test
    @Transactional
    void getAllSupportTicketsByRepliedAtIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where repliedAt is greater than or equal to
        defaultSupportTicketFiltering(
            "repliedAt.greaterThanOrEqual=" + DEFAULT_REPLIED_AT,
            "repliedAt.greaterThanOrEqual=" + UPDATED_REPLIED_AT
        );
    }

    @Test
    @Transactional
    void getAllSupportTicketsByRepliedAtIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where repliedAt is less than or equal to
        defaultSupportTicketFiltering("repliedAt.lessThanOrEqual=" + DEFAULT_REPLIED_AT, "repliedAt.lessThanOrEqual=" + SMALLER_REPLIED_AT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByRepliedAtIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where repliedAt is less than
        defaultSupportTicketFiltering("repliedAt.lessThan=" + UPDATED_REPLIED_AT, "repliedAt.lessThan=" + DEFAULT_REPLIED_AT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByRepliedAtIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        // Get all the supportTicketList where repliedAt is greater than
        defaultSupportTicketFiltering("repliedAt.greaterThan=" + SMALLER_REPLIED_AT, "repliedAt.greaterThan=" + DEFAULT_REPLIED_AT);
    }

    @Test
    @Transactional
    void getAllSupportTicketsByUserIsEqualToSomething() throws Exception {
        User user;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            supportTicketRepository.saveAndFlush(supportTicket);
            user = UserResourceIT.createEntity();
        } else {
            user = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(user);
        em.flush();
        supportTicket.setUser(user);
        supportTicketRepository.saveAndFlush(supportTicket);
        Long userId = user.getId();
        // Get all the supportTicketList where user equals to userId
        defaultSupportTicketShouldBeFound("userId.equals=" + userId);

        // Get all the supportTicketList where user equals to (userId + 1)
        defaultSupportTicketShouldNotBeFound("userId.equals=" + (userId + 1));
    }

    private void defaultSupportTicketFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultSupportTicketShouldBeFound(shouldBeFound);
        defaultSupportTicketShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultSupportTicketShouldBeFound(String filter) throws Exception {
        restSupportTicketMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(supportTicket.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(sameInstant(DEFAULT_CREATED_AT))))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(sameInstant(DEFAULT_UPDATED_AT))))
            .andExpect(jsonPath("$.[*].repliedAt").value(hasItem(sameInstant(DEFAULT_REPLIED_AT))))
            .andExpect(jsonPath("$.[*].replyMessage").value(hasItem(DEFAULT_REPLY_MESSAGE)));

        // Check, that the count call also returns 1
        restSupportTicketMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultSupportTicketShouldNotBeFound(String filter) throws Exception {
        restSupportTicketMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restSupportTicketMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingSupportTicket() throws Exception {
        // Get the supportTicket
        restSupportTicketMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSupportTicket() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the supportTicket
        SupportTicket updatedSupportTicket = supportTicketRepository.findById(supportTicket.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSupportTicket are not directly saved in db
        em.detach(updatedSupportTicket);
        updatedSupportTicket
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .status(UPDATED_STATUS)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT)
            .repliedAt(UPDATED_REPLIED_AT)
            .replyMessage(UPDATED_REPLY_MESSAGE);
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(updatedSupportTicket);

        restSupportTicketMockMvc
            .perform(
                put(ENTITY_API_URL_ID, supportTicketDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(supportTicketDTO))
            )
            .andExpect(status().isOk());

        // Validate the SupportTicket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSupportTicketToMatchAllProperties(updatedSupportTicket);
    }

    @Test
    @Transactional
    void putNonExistingSupportTicket() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        supportTicket.setId(longCount.incrementAndGet());

        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSupportTicketMockMvc
            .perform(
                put(ENTITY_API_URL_ID, supportTicketDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTicket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSupportTicket() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        supportTicket.setId(longCount.incrementAndGet());

        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportTicketMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTicket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSupportTicket() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        supportTicket.setId(longCount.incrementAndGet());

        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportTicketMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(supportTicketDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SupportTicket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSupportTicketWithPatch() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the supportTicket using partial update
        SupportTicket partialUpdatedSupportTicket = new SupportTicket();
        partialUpdatedSupportTicket.setId(supportTicket.getId());

        partialUpdatedSupportTicket
            .description(UPDATED_DESCRIPTION)
            .email(UPDATED_EMAIL)
            .status(UPDATED_STATUS)
            .createdAt(UPDATED_CREATED_AT)
            .replyMessage(UPDATED_REPLY_MESSAGE);

        restSupportTicketMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSupportTicket.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSupportTicket))
            )
            .andExpect(status().isOk());

        // Validate the SupportTicket in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSupportTicketUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedSupportTicket, supportTicket),
            getPersistedSupportTicket(supportTicket)
        );
    }

    @Test
    @Transactional
    void fullUpdateSupportTicketWithPatch() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the supportTicket using partial update
        SupportTicket partialUpdatedSupportTicket = new SupportTicket();
        partialUpdatedSupportTicket.setId(supportTicket.getId());

        partialUpdatedSupportTicket
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .status(UPDATED_STATUS)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT)
            .repliedAt(UPDATED_REPLIED_AT)
            .replyMessage(UPDATED_REPLY_MESSAGE);

        restSupportTicketMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSupportTicket.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSupportTicket))
            )
            .andExpect(status().isOk());

        // Validate the SupportTicket in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSupportTicketUpdatableFieldsEquals(partialUpdatedSupportTicket, getPersistedSupportTicket(partialUpdatedSupportTicket));
    }

    @Test
    @Transactional
    void patchNonExistingSupportTicket() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        supportTicket.setId(longCount.incrementAndGet());

        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSupportTicketMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, supportTicketDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTicket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSupportTicket() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        supportTicket.setId(longCount.incrementAndGet());

        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportTicketMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(supportTicketDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupportTicket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSupportTicket() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        supportTicket.setId(longCount.incrementAndGet());

        // Create the SupportTicket
        SupportTicketDTO supportTicketDTO = supportTicketMapper.toDto(supportTicket);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupportTicketMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(supportTicketDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SupportTicket in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSupportTicket() throws Exception {
        // Initialize the database
        insertedSupportTicket = supportTicketRepository.saveAndFlush(supportTicket);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the supportTicket
        restSupportTicketMockMvc
            .perform(delete(ENTITY_API_URL_ID, supportTicket.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return supportTicketRepository.count();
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

    protected SupportTicket getPersistedSupportTicket(SupportTicket supportTicket) {
        return supportTicketRepository.findById(supportTicket.getId()).orElseThrow();
    }

    protected void assertPersistedSupportTicketToMatchAllProperties(SupportTicket expectedSupportTicket) {
        assertSupportTicketAllPropertiesEquals(expectedSupportTicket, getPersistedSupportTicket(expectedSupportTicket));
    }

    protected void assertPersistedSupportTicketToMatchUpdatableProperties(SupportTicket expectedSupportTicket) {
        assertSupportTicketAllUpdatablePropertiesEquals(expectedSupportTicket, getPersistedSupportTicket(expectedSupportTicket));
    }
}
