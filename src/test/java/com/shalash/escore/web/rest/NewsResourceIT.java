package com.shalash.escore.web.rest;

import static com.shalash.escore.domain.NewsAsserts.*;
import static com.shalash.escore.web.rest.TestUtil.createUpdateProxyForBean;
import static com.shalash.escore.web.rest.TestUtil.sameInstant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shalash.escore.IntegrationTest;
import com.shalash.escore.domain.Game;
import com.shalash.escore.domain.News;
import com.shalash.escore.domain.Player;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.domain.Transfer;
import com.shalash.escore.domain.enumeration.NewsStatus;
import com.shalash.escore.domain.enumeration.NewsType;
import com.shalash.escore.repository.NewsRepository;
import com.shalash.escore.service.NewsService;
import com.shalash.escore.service.dto.NewsDTO;
import com.shalash.escore.service.mapper.NewsMapper;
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
 * Integration tests for the {@link NewsResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class NewsResourceIT {

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_CONTENT = "AAAAAAAAAA";
    private static final String UPDATED_CONTENT = "BBBBBBBBBB";

    private static final String DEFAULT_SUMMARY = "AAAAAAAAAA";
    private static final String UPDATED_SUMMARY = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGE = "AAAAAAAAAA";
    private static final String UPDATED_IMAGE = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGE_DARK = "AAAAAAAAAA";
    private static final String UPDATED_IMAGE_DARK = "BBBBBBBBBB";

    private static final String DEFAULT_VIDEO_URL = "AAAAAAAAAA";
    private static final String UPDATED_VIDEO_URL = "BBBBBBBBBB";

    private static final ZonedDateTime DEFAULT_PUBLISH_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
    private static final ZonedDateTime UPDATED_PUBLISH_DATE = ZonedDateTime.now(ZoneId.systemDefault()).withNano(0);
    private static final ZonedDateTime SMALLER_PUBLISH_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(-1L), ZoneOffset.UTC);

    private static final String DEFAULT_AUTHOR_NAME = "AAAAAAAAAA";
    private static final String UPDATED_AUTHOR_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_AUTHOR_PICTURE = "AAAAAAAAAA";
    private static final String UPDATED_AUTHOR_PICTURE = "BBBBBBBBBB";

    private static final String DEFAULT_AUTHOR_PROFILE = "AAAAAAAAAA";
    private static final String UPDATED_AUTHOR_PROFILE = "BBBBBBBBBB";

    private static final String DEFAULT_EXTERNAL_URL = "AAAAAAAAAA";
    private static final String UPDATED_EXTERNAL_URL = "BBBBBBBBBB";

    private static final NewsStatus DEFAULT_STATUS = NewsStatus.DRAFT;
    private static final NewsStatus UPDATED_STATUS = NewsStatus.SCHEDULED;

    private static final NewsType DEFAULT_NEWS_TYPE = NewsType.GENERAL;
    private static final NewsType UPDATED_NEWS_TYPE = NewsType.TRANSFER;

    private static final String ENTITY_API_URL = "/api/news";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private NewsRepository newsRepository;

    @Mock
    private NewsRepository newsRepositoryMock;

    @Autowired
    private NewsMapper newsMapper;

    @Mock
    private NewsService newsServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restNewsMockMvc;

    private News news;

    private News insertedNews;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static News createEntity() {
        return new News()
            .title(DEFAULT_TITLE)
            .content(DEFAULT_CONTENT)
            .summary(DEFAULT_SUMMARY)
            .image(DEFAULT_IMAGE)
            .imageDark(DEFAULT_IMAGE_DARK)
            .videoUrl(DEFAULT_VIDEO_URL)
            .publishDate(DEFAULT_PUBLISH_DATE)
            .authorName(DEFAULT_AUTHOR_NAME)
            .authorPicture(DEFAULT_AUTHOR_PICTURE)
            .authorProfile(DEFAULT_AUTHOR_PROFILE)
            .externalUrl(DEFAULT_EXTERNAL_URL)
            .status(DEFAULT_STATUS)
            .newsType(DEFAULT_NEWS_TYPE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static News createUpdatedEntity() {
        return new News()
            .title(UPDATED_TITLE)
            .content(UPDATED_CONTENT)
            .summary(UPDATED_SUMMARY)
            .image(UPDATED_IMAGE)
            .imageDark(UPDATED_IMAGE_DARK)
            .videoUrl(UPDATED_VIDEO_URL)
            .publishDate(UPDATED_PUBLISH_DATE)
            .authorName(UPDATED_AUTHOR_NAME)
            .authorPicture(UPDATED_AUTHOR_PICTURE)
            .authorProfile(UPDATED_AUTHOR_PROFILE)
            .externalUrl(UPDATED_EXTERNAL_URL)
            .status(UPDATED_STATUS)
            .newsType(UPDATED_NEWS_TYPE);
    }

    @BeforeEach
    void initTest() {
        news = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedNews != null) {
            newsRepository.delete(insertedNews);
            insertedNews = null;
        }
    }

    @Test
    @Transactional
    void createNews() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the News
        NewsDTO newsDTO = newsMapper.toDto(news);
        var returnedNewsDTO = om.readValue(
            restNewsMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(newsDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            NewsDTO.class
        );

        // Validate the News in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedNews = newsMapper.toEntity(returnedNewsDTO);
        assertNewsUpdatableFieldsEquals(returnedNews, getPersistedNews(returnedNews));

        insertedNews = returnedNews;
    }

    @Test
    @Transactional
    void createNewsWithExistingId() throws Exception {
        // Create the News with an existing ID
        news.setId(1L);
        NewsDTO newsDTO = newsMapper.toDto(news);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restNewsMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(newsDTO)))
            .andExpect(status().isBadRequest());

        // Validate the News in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTitleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        news.setTitle(null);

        // Create the News, which fails.
        NewsDTO newsDTO = newsMapper.toDto(news);

        restNewsMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(newsDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllNews() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList
        restNewsMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(news.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].content").value(hasItem(DEFAULT_CONTENT)))
            .andExpect(jsonPath("$.[*].summary").value(hasItem(DEFAULT_SUMMARY)))
            .andExpect(jsonPath("$.[*].image").value(hasItem(DEFAULT_IMAGE)))
            .andExpect(jsonPath("$.[*].imageDark").value(hasItem(DEFAULT_IMAGE_DARK)))
            .andExpect(jsonPath("$.[*].videoUrl").value(hasItem(DEFAULT_VIDEO_URL)))
            .andExpect(jsonPath("$.[*].publishDate").value(hasItem(sameInstant(DEFAULT_PUBLISH_DATE))))
            .andExpect(jsonPath("$.[*].authorName").value(hasItem(DEFAULT_AUTHOR_NAME)))
            .andExpect(jsonPath("$.[*].authorPicture").value(hasItem(DEFAULT_AUTHOR_PICTURE)))
            .andExpect(jsonPath("$.[*].authorProfile").value(hasItem(DEFAULT_AUTHOR_PROFILE)))
            .andExpect(jsonPath("$.[*].externalUrl").value(hasItem(DEFAULT_EXTERNAL_URL)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].newsType").value(hasItem(DEFAULT_NEWS_TYPE.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllNewsWithEagerRelationshipsIsEnabled() throws Exception {
        when(newsServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restNewsMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(newsServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllNewsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(newsServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restNewsMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(newsRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getNews() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get the news
        restNewsMockMvc
            .perform(get(ENTITY_API_URL_ID, news.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(news.getId().intValue()))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.content").value(DEFAULT_CONTENT))
            .andExpect(jsonPath("$.summary").value(DEFAULT_SUMMARY))
            .andExpect(jsonPath("$.image").value(DEFAULT_IMAGE))
            .andExpect(jsonPath("$.imageDark").value(DEFAULT_IMAGE_DARK))
            .andExpect(jsonPath("$.videoUrl").value(DEFAULT_VIDEO_URL))
            .andExpect(jsonPath("$.publishDate").value(sameInstant(DEFAULT_PUBLISH_DATE)))
            .andExpect(jsonPath("$.authorName").value(DEFAULT_AUTHOR_NAME))
            .andExpect(jsonPath("$.authorPicture").value(DEFAULT_AUTHOR_PICTURE))
            .andExpect(jsonPath("$.authorProfile").value(DEFAULT_AUTHOR_PROFILE))
            .andExpect(jsonPath("$.externalUrl").value(DEFAULT_EXTERNAL_URL))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.newsType").value(DEFAULT_NEWS_TYPE.toString()));
    }

    @Test
    @Transactional
    void getNewsByIdFiltering() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        Long id = news.getId();

        defaultNewsFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultNewsFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultNewsFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllNewsByTitleIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where title equals to
        defaultNewsFiltering("title.equals=" + DEFAULT_TITLE, "title.equals=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllNewsByTitleIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where title in
        defaultNewsFiltering("title.in=" + DEFAULT_TITLE + "," + UPDATED_TITLE, "title.in=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllNewsByTitleIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where title is not null
        defaultNewsFiltering("title.specified=true", "title.specified=false");
    }

    @Test
    @Transactional
    void getAllNewsByTitleContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where title contains
        defaultNewsFiltering("title.contains=" + DEFAULT_TITLE, "title.contains=" + UPDATED_TITLE);
    }

    @Test
    @Transactional
    void getAllNewsByTitleNotContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where title does not contain
        defaultNewsFiltering("title.doesNotContain=" + UPDATED_TITLE, "title.doesNotContain=" + DEFAULT_TITLE);
    }

    @Test
    @Transactional
    void getAllNewsBySummaryIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where summary equals to
        defaultNewsFiltering("summary.equals=" + DEFAULT_SUMMARY, "summary.equals=" + UPDATED_SUMMARY);
    }

    @Test
    @Transactional
    void getAllNewsBySummaryIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where summary in
        defaultNewsFiltering("summary.in=" + DEFAULT_SUMMARY + "," + UPDATED_SUMMARY, "summary.in=" + UPDATED_SUMMARY);
    }

    @Test
    @Transactional
    void getAllNewsBySummaryIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where summary is not null
        defaultNewsFiltering("summary.specified=true", "summary.specified=false");
    }

    @Test
    @Transactional
    void getAllNewsBySummaryContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where summary contains
        defaultNewsFiltering("summary.contains=" + DEFAULT_SUMMARY, "summary.contains=" + UPDATED_SUMMARY);
    }

    @Test
    @Transactional
    void getAllNewsBySummaryNotContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where summary does not contain
        defaultNewsFiltering("summary.doesNotContain=" + UPDATED_SUMMARY, "summary.doesNotContain=" + DEFAULT_SUMMARY);
    }

    @Test
    @Transactional
    void getAllNewsByVideoUrlIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where videoUrl equals to
        defaultNewsFiltering("videoUrl.equals=" + DEFAULT_VIDEO_URL, "videoUrl.equals=" + UPDATED_VIDEO_URL);
    }

    @Test
    @Transactional
    void getAllNewsByVideoUrlIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where videoUrl in
        defaultNewsFiltering("videoUrl.in=" + DEFAULT_VIDEO_URL + "," + UPDATED_VIDEO_URL, "videoUrl.in=" + UPDATED_VIDEO_URL);
    }

    @Test
    @Transactional
    void getAllNewsByVideoUrlIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where videoUrl is not null
        defaultNewsFiltering("videoUrl.specified=true", "videoUrl.specified=false");
    }

    @Test
    @Transactional
    void getAllNewsByVideoUrlContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where videoUrl contains
        defaultNewsFiltering("videoUrl.contains=" + DEFAULT_VIDEO_URL, "videoUrl.contains=" + UPDATED_VIDEO_URL);
    }

    @Test
    @Transactional
    void getAllNewsByVideoUrlNotContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where videoUrl does not contain
        defaultNewsFiltering("videoUrl.doesNotContain=" + UPDATED_VIDEO_URL, "videoUrl.doesNotContain=" + DEFAULT_VIDEO_URL);
    }

    @Test
    @Transactional
    void getAllNewsByPublishDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where publishDate equals to
        defaultNewsFiltering("publishDate.equals=" + DEFAULT_PUBLISH_DATE, "publishDate.equals=" + UPDATED_PUBLISH_DATE);
    }

    @Test
    @Transactional
    void getAllNewsByPublishDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where publishDate in
        defaultNewsFiltering(
            "publishDate.in=" + DEFAULT_PUBLISH_DATE + "," + UPDATED_PUBLISH_DATE,
            "publishDate.in=" + UPDATED_PUBLISH_DATE
        );
    }

    @Test
    @Transactional
    void getAllNewsByPublishDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where publishDate is not null
        defaultNewsFiltering("publishDate.specified=true", "publishDate.specified=false");
    }

    @Test
    @Transactional
    void getAllNewsByPublishDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where publishDate is greater than or equal to
        defaultNewsFiltering(
            "publishDate.greaterThanOrEqual=" + DEFAULT_PUBLISH_DATE,
            "publishDate.greaterThanOrEqual=" + UPDATED_PUBLISH_DATE
        );
    }

    @Test
    @Transactional
    void getAllNewsByPublishDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where publishDate is less than or equal to
        defaultNewsFiltering("publishDate.lessThanOrEqual=" + DEFAULT_PUBLISH_DATE, "publishDate.lessThanOrEqual=" + SMALLER_PUBLISH_DATE);
    }

    @Test
    @Transactional
    void getAllNewsByPublishDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where publishDate is less than
        defaultNewsFiltering("publishDate.lessThan=" + UPDATED_PUBLISH_DATE, "publishDate.lessThan=" + DEFAULT_PUBLISH_DATE);
    }

    @Test
    @Transactional
    void getAllNewsByPublishDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where publishDate is greater than
        defaultNewsFiltering("publishDate.greaterThan=" + SMALLER_PUBLISH_DATE, "publishDate.greaterThan=" + DEFAULT_PUBLISH_DATE);
    }

    @Test
    @Transactional
    void getAllNewsByAuthorNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorName equals to
        defaultNewsFiltering("authorName.equals=" + DEFAULT_AUTHOR_NAME, "authorName.equals=" + UPDATED_AUTHOR_NAME);
    }

    @Test
    @Transactional
    void getAllNewsByAuthorNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorName in
        defaultNewsFiltering("authorName.in=" + DEFAULT_AUTHOR_NAME + "," + UPDATED_AUTHOR_NAME, "authorName.in=" + UPDATED_AUTHOR_NAME);
    }

    @Test
    @Transactional
    void getAllNewsByAuthorNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorName is not null
        defaultNewsFiltering("authorName.specified=true", "authorName.specified=false");
    }

    @Test
    @Transactional
    void getAllNewsByAuthorNameContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorName contains
        defaultNewsFiltering("authorName.contains=" + DEFAULT_AUTHOR_NAME, "authorName.contains=" + UPDATED_AUTHOR_NAME);
    }

    @Test
    @Transactional
    void getAllNewsByAuthorNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorName does not contain
        defaultNewsFiltering("authorName.doesNotContain=" + UPDATED_AUTHOR_NAME, "authorName.doesNotContain=" + DEFAULT_AUTHOR_NAME);
    }

    @Test
    @Transactional
    void getAllNewsByAuthorPictureIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorPicture equals to
        defaultNewsFiltering("authorPicture.equals=" + DEFAULT_AUTHOR_PICTURE, "authorPicture.equals=" + UPDATED_AUTHOR_PICTURE);
    }

    @Test
    @Transactional
    void getAllNewsByAuthorPictureIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorPicture in
        defaultNewsFiltering(
            "authorPicture.in=" + DEFAULT_AUTHOR_PICTURE + "," + UPDATED_AUTHOR_PICTURE,
            "authorPicture.in=" + UPDATED_AUTHOR_PICTURE
        );
    }

    @Test
    @Transactional
    void getAllNewsByAuthorPictureIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorPicture is not null
        defaultNewsFiltering("authorPicture.specified=true", "authorPicture.specified=false");
    }

    @Test
    @Transactional
    void getAllNewsByAuthorPictureContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorPicture contains
        defaultNewsFiltering("authorPicture.contains=" + DEFAULT_AUTHOR_PICTURE, "authorPicture.contains=" + UPDATED_AUTHOR_PICTURE);
    }

    @Test
    @Transactional
    void getAllNewsByAuthorPictureNotContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorPicture does not contain
        defaultNewsFiltering(
            "authorPicture.doesNotContain=" + UPDATED_AUTHOR_PICTURE,
            "authorPicture.doesNotContain=" + DEFAULT_AUTHOR_PICTURE
        );
    }

    @Test
    @Transactional
    void getAllNewsByAuthorProfileIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorProfile equals to
        defaultNewsFiltering("authorProfile.equals=" + DEFAULT_AUTHOR_PROFILE, "authorProfile.equals=" + UPDATED_AUTHOR_PROFILE);
    }

    @Test
    @Transactional
    void getAllNewsByAuthorProfileIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorProfile in
        defaultNewsFiltering(
            "authorProfile.in=" + DEFAULT_AUTHOR_PROFILE + "," + UPDATED_AUTHOR_PROFILE,
            "authorProfile.in=" + UPDATED_AUTHOR_PROFILE
        );
    }

    @Test
    @Transactional
    void getAllNewsByAuthorProfileIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorProfile is not null
        defaultNewsFiltering("authorProfile.specified=true", "authorProfile.specified=false");
    }

    @Test
    @Transactional
    void getAllNewsByAuthorProfileContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorProfile contains
        defaultNewsFiltering("authorProfile.contains=" + DEFAULT_AUTHOR_PROFILE, "authorProfile.contains=" + UPDATED_AUTHOR_PROFILE);
    }

    @Test
    @Transactional
    void getAllNewsByAuthorProfileNotContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where authorProfile does not contain
        defaultNewsFiltering(
            "authorProfile.doesNotContain=" + UPDATED_AUTHOR_PROFILE,
            "authorProfile.doesNotContain=" + DEFAULT_AUTHOR_PROFILE
        );
    }

    @Test
    @Transactional
    void getAllNewsByExternalUrlIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where externalUrl equals to
        defaultNewsFiltering("externalUrl.equals=" + DEFAULT_EXTERNAL_URL, "externalUrl.equals=" + UPDATED_EXTERNAL_URL);
    }

    @Test
    @Transactional
    void getAllNewsByExternalUrlIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where externalUrl in
        defaultNewsFiltering(
            "externalUrl.in=" + DEFAULT_EXTERNAL_URL + "," + UPDATED_EXTERNAL_URL,
            "externalUrl.in=" + UPDATED_EXTERNAL_URL
        );
    }

    @Test
    @Transactional
    void getAllNewsByExternalUrlIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where externalUrl is not null
        defaultNewsFiltering("externalUrl.specified=true", "externalUrl.specified=false");
    }

    @Test
    @Transactional
    void getAllNewsByExternalUrlContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where externalUrl contains
        defaultNewsFiltering("externalUrl.contains=" + DEFAULT_EXTERNAL_URL, "externalUrl.contains=" + UPDATED_EXTERNAL_URL);
    }

    @Test
    @Transactional
    void getAllNewsByExternalUrlNotContainsSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where externalUrl does not contain
        defaultNewsFiltering("externalUrl.doesNotContain=" + UPDATED_EXTERNAL_URL, "externalUrl.doesNotContain=" + DEFAULT_EXTERNAL_URL);
    }

    @Test
    @Transactional
    void getAllNewsByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where status equals to
        defaultNewsFiltering("status.equals=" + DEFAULT_STATUS, "status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllNewsByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where status in
        defaultNewsFiltering("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS, "status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllNewsByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where status is not null
        defaultNewsFiltering("status.specified=true", "status.specified=false");
    }

    @Test
    @Transactional
    void getAllNewsByNewsTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where newsType equals to
        defaultNewsFiltering("newsType.equals=" + DEFAULT_NEWS_TYPE, "newsType.equals=" + UPDATED_NEWS_TYPE);
    }

    @Test
    @Transactional
    void getAllNewsByNewsTypeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where newsType in
        defaultNewsFiltering("newsType.in=" + DEFAULT_NEWS_TYPE + "," + UPDATED_NEWS_TYPE, "newsType.in=" + UPDATED_NEWS_TYPE);
    }

    @Test
    @Transactional
    void getAllNewsByNewsTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        // Get all the newsList where newsType is not null
        defaultNewsFiltering("newsType.specified=true", "newsType.specified=false");
    }

    @Test
    @Transactional
    void getAllNewsByGameIsEqualToSomething() throws Exception {
        Game game;
        if (TestUtil.findAll(em, Game.class).isEmpty()) {
            newsRepository.saveAndFlush(news);
            game = GameResourceIT.createEntity();
        } else {
            game = TestUtil.findAll(em, Game.class).get(0);
        }
        em.persist(game);
        em.flush();
        news.addGame(game);
        newsRepository.saveAndFlush(news);
        Long gameId = game.getId();
        // Get all the newsList where game equals to gameId
        defaultNewsShouldBeFound("gameId.equals=" + gameId);

        // Get all the newsList where game equals to (gameId + 1)
        defaultNewsShouldNotBeFound("gameId.equals=" + (gameId + 1));
    }

    @Test
    @Transactional
    void getAllNewsByTeamIsEqualToSomething() throws Exception {
        Team team;
        if (TestUtil.findAll(em, Team.class).isEmpty()) {
            newsRepository.saveAndFlush(news);
            team = TeamResourceIT.createEntity();
        } else {
            team = TestUtil.findAll(em, Team.class).get(0);
        }
        em.persist(team);
        em.flush();
        news.addTeam(team);
        newsRepository.saveAndFlush(news);
        Long teamId = team.getId();
        // Get all the newsList where team equals to teamId
        defaultNewsShouldBeFound("teamId.equals=" + teamId);

        // Get all the newsList where team equals to (teamId + 1)
        defaultNewsShouldNotBeFound("teamId.equals=" + (teamId + 1));
    }

    @Test
    @Transactional
    void getAllNewsByTournamentIsEqualToSomething() throws Exception {
        Tournament tournament;
        if (TestUtil.findAll(em, Tournament.class).isEmpty()) {
            newsRepository.saveAndFlush(news);
            tournament = TournamentResourceIT.createEntity();
        } else {
            tournament = TestUtil.findAll(em, Tournament.class).get(0);
        }
        em.persist(tournament);
        em.flush();
        news.addTournament(tournament);
        newsRepository.saveAndFlush(news);
        Long tournamentId = tournament.getId();
        // Get all the newsList where tournament equals to tournamentId
        defaultNewsShouldBeFound("tournamentId.equals=" + tournamentId);

        // Get all the newsList where tournament equals to (tournamentId + 1)
        defaultNewsShouldNotBeFound("tournamentId.equals=" + (tournamentId + 1));
    }

    @Test
    @Transactional
    void getAllNewsByPlayerIsEqualToSomething() throws Exception {
        Player player;
        if (TestUtil.findAll(em, Player.class).isEmpty()) {
            newsRepository.saveAndFlush(news);
            player = PlayerResourceIT.createEntity();
        } else {
            player = TestUtil.findAll(em, Player.class).get(0);
        }
        em.persist(player);
        em.flush();
        news.addPlayer(player);
        newsRepository.saveAndFlush(news);
        Long playerId = player.getId();
        // Get all the newsList where player equals to playerId
        defaultNewsShouldBeFound("playerId.equals=" + playerId);

        // Get all the newsList where player equals to (playerId + 1)
        defaultNewsShouldNotBeFound("playerId.equals=" + (playerId + 1));
    }

    @Test
    @Transactional
    void getAllNewsByTransferIsEqualToSomething() throws Exception {
        Transfer transfer;
        if (TestUtil.findAll(em, Transfer.class).isEmpty()) {
            newsRepository.saveAndFlush(news);
            transfer = TransferResourceIT.createEntity();
        } else {
            transfer = TestUtil.findAll(em, Transfer.class).get(0);
        }
        em.persist(transfer);
        em.flush();
        news.addTransfer(transfer);
        newsRepository.saveAndFlush(news);
        Long transferId = transfer.getId();
        // Get all the newsList where transfer equals to transferId
        defaultNewsShouldBeFound("transferId.equals=" + transferId);

        // Get all the newsList where transfer equals to (transferId + 1)
        defaultNewsShouldNotBeFound("transferId.equals=" + (transferId + 1));
    }

    private void defaultNewsFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultNewsShouldBeFound(shouldBeFound);
        defaultNewsShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultNewsShouldBeFound(String filter) throws Exception {
        restNewsMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(news.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].content").value(hasItem(DEFAULT_CONTENT)))
            .andExpect(jsonPath("$.[*].summary").value(hasItem(DEFAULT_SUMMARY)))
            .andExpect(jsonPath("$.[*].image").value(hasItem(DEFAULT_IMAGE)))
            .andExpect(jsonPath("$.[*].imageDark").value(hasItem(DEFAULT_IMAGE_DARK)))
            .andExpect(jsonPath("$.[*].videoUrl").value(hasItem(DEFAULT_VIDEO_URL)))
            .andExpect(jsonPath("$.[*].publishDate").value(hasItem(sameInstant(DEFAULT_PUBLISH_DATE))))
            .andExpect(jsonPath("$.[*].authorName").value(hasItem(DEFAULT_AUTHOR_NAME)))
            .andExpect(jsonPath("$.[*].authorPicture").value(hasItem(DEFAULT_AUTHOR_PICTURE)))
            .andExpect(jsonPath("$.[*].authorProfile").value(hasItem(DEFAULT_AUTHOR_PROFILE)))
            .andExpect(jsonPath("$.[*].externalUrl").value(hasItem(DEFAULT_EXTERNAL_URL)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].newsType").value(hasItem(DEFAULT_NEWS_TYPE.toString())));

        // Check, that the count call also returns 1
        restNewsMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultNewsShouldNotBeFound(String filter) throws Exception {
        restNewsMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restNewsMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingNews() throws Exception {
        // Get the news
        restNewsMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingNews() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the news
        News updatedNews = newsRepository.findById(news.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedNews are not directly saved in db
        em.detach(updatedNews);
        updatedNews
            .title(UPDATED_TITLE)
            .content(UPDATED_CONTENT)
            .summary(UPDATED_SUMMARY)
            .image(UPDATED_IMAGE)
            .imageDark(UPDATED_IMAGE_DARK)
            .videoUrl(UPDATED_VIDEO_URL)
            .publishDate(UPDATED_PUBLISH_DATE)
            .authorName(UPDATED_AUTHOR_NAME)
            .authorPicture(UPDATED_AUTHOR_PICTURE)
            .authorProfile(UPDATED_AUTHOR_PROFILE)
            .externalUrl(UPDATED_EXTERNAL_URL)
            .status(UPDATED_STATUS)
            .newsType(UPDATED_NEWS_TYPE);
        NewsDTO newsDTO = newsMapper.toDto(updatedNews);

        restNewsMockMvc
            .perform(put(ENTITY_API_URL_ID, newsDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(newsDTO)))
            .andExpect(status().isOk());

        // Validate the News in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedNewsToMatchAllProperties(updatedNews);
    }

    @Test
    @Transactional
    void putNonExistingNews() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        news.setId(longCount.incrementAndGet());

        // Create the News
        NewsDTO newsDTO = newsMapper.toDto(news);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restNewsMockMvc
            .perform(put(ENTITY_API_URL_ID, newsDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(newsDTO)))
            .andExpect(status().isBadRequest());

        // Validate the News in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchNews() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        news.setId(longCount.incrementAndGet());

        // Create the News
        NewsDTO newsDTO = newsMapper.toDto(news);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNewsMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(newsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the News in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamNews() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        news.setId(longCount.incrementAndGet());

        // Create the News
        NewsDTO newsDTO = newsMapper.toDto(news);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNewsMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(newsDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the News in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateNewsWithPatch() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the news using partial update
        News partialUpdatedNews = new News();
        partialUpdatedNews.setId(news.getId());

        partialUpdatedNews.summary(UPDATED_SUMMARY).imageDark(UPDATED_IMAGE_DARK).publishDate(UPDATED_PUBLISH_DATE).status(UPDATED_STATUS);

        restNewsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedNews.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedNews))
            )
            .andExpect(status().isOk());

        // Validate the News in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertNewsUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedNews, news), getPersistedNews(news));
    }

    @Test
    @Transactional
    void fullUpdateNewsWithPatch() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the news using partial update
        News partialUpdatedNews = new News();
        partialUpdatedNews.setId(news.getId());

        partialUpdatedNews
            .title(UPDATED_TITLE)
            .content(UPDATED_CONTENT)
            .summary(UPDATED_SUMMARY)
            .image(UPDATED_IMAGE)
            .imageDark(UPDATED_IMAGE_DARK)
            .videoUrl(UPDATED_VIDEO_URL)
            .publishDate(UPDATED_PUBLISH_DATE)
            .authorName(UPDATED_AUTHOR_NAME)
            .authorPicture(UPDATED_AUTHOR_PICTURE)
            .authorProfile(UPDATED_AUTHOR_PROFILE)
            .externalUrl(UPDATED_EXTERNAL_URL)
            .status(UPDATED_STATUS)
            .newsType(UPDATED_NEWS_TYPE);

        restNewsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedNews.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedNews))
            )
            .andExpect(status().isOk());

        // Validate the News in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertNewsUpdatableFieldsEquals(partialUpdatedNews, getPersistedNews(partialUpdatedNews));
    }

    @Test
    @Transactional
    void patchNonExistingNews() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        news.setId(longCount.incrementAndGet());

        // Create the News
        NewsDTO newsDTO = newsMapper.toDto(news);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restNewsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, newsDTO.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(newsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the News in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchNews() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        news.setId(longCount.incrementAndGet());

        // Create the News
        NewsDTO newsDTO = newsMapper.toDto(news);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNewsMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(newsDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the News in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamNews() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        news.setId(longCount.incrementAndGet());

        // Create the News
        NewsDTO newsDTO = newsMapper.toDto(news);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restNewsMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(newsDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the News in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteNews() throws Exception {
        // Initialize the database
        insertedNews = newsRepository.saveAndFlush(news);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the news
        restNewsMockMvc
            .perform(delete(ENTITY_API_URL_ID, news.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return newsRepository.count();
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

    protected News getPersistedNews(News news) {
        return newsRepository.findById(news.getId()).orElseThrow();
    }

    protected void assertPersistedNewsToMatchAllProperties(News expectedNews) {
        assertNewsAllPropertiesEquals(expectedNews, getPersistedNews(expectedNews));
    }

    protected void assertPersistedNewsToMatchUpdatableProperties(News expectedNews) {
        assertNewsAllUpdatablePropertiesEquals(expectedNews, getPersistedNews(expectedNews));
    }
}
