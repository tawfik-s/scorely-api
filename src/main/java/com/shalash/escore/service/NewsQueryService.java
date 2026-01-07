package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.News;
import com.shalash.escore.repository.NewsRepository;
import com.shalash.escore.service.criteria.NewsCriteria;
import com.shalash.escore.service.dto.NewsDTO;
import com.shalash.escore.service.mapper.NewsMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link News} entities in the database.
 * The main input is a {@link NewsCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link NewsDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class NewsQueryService extends QueryService<News> {

    private static final Logger LOG = LoggerFactory.getLogger(NewsQueryService.class);

    private final NewsRepository newsRepository;

    private final NewsMapper newsMapper;

    public NewsQueryService(NewsRepository newsRepository, NewsMapper newsMapper) {
        this.newsRepository = newsRepository;
        this.newsMapper = newsMapper;
    }

    /**
     * Return a {@link Page} of {@link NewsDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<NewsDTO> findByCriteria(NewsCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<News> specification = createSpecification(criteria);
        return newsRepository.fetchBagRelationships(newsRepository.findAll(specification, page)).map(newsMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(NewsCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<News> specification = createSpecification(criteria);
        return newsRepository.count(specification);
    }

    /**
     * Function to convert {@link NewsCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<News> createSpecification(NewsCriteria criteria) {
        Specification<News> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), News_.id),
                buildStringSpecification(criteria.getTitle(), News_.title),
                buildStringSpecification(criteria.getSummary(), News_.summary),
                buildStringSpecification(criteria.getVideoUrl(), News_.videoUrl),
                buildRangeSpecification(criteria.getPublishDate(), News_.publishDate),
                buildStringSpecification(criteria.getAuthorName(), News_.authorName),
                buildStringSpecification(criteria.getAuthorPicture(), News_.authorPicture),
                buildStringSpecification(criteria.getAuthorProfile(), News_.authorProfile),
                buildStringSpecification(criteria.getExternalUrl(), News_.externalUrl),
                buildSpecification(criteria.getStatus(), News_.status),
                buildSpecification(criteria.getNewsType(), News_.newsType),
                buildSpecification(criteria.getGameId(), root -> root.join(News_.games, JoinType.LEFT).get(Game_.id)),
                buildSpecification(criteria.getTeamId(), root -> root.join(News_.teams, JoinType.LEFT).get(Team_.id)),
                buildSpecification(criteria.getTournamentId(), root -> root.join(News_.tournaments, JoinType.LEFT).get(Tournament_.id)),
                buildSpecification(criteria.getPlayerId(), root -> root.join(News_.players, JoinType.LEFT).get(Player_.id)),
                buildSpecification(criteria.getTransferId(), root -> root.join(News_.transfers, JoinType.LEFT).get(Transfer_.id))
            );
        }
        return specification;
    }
}
