package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.Prediction;
import com.shalash.escore.repository.PredictionRepository;
import com.shalash.escore.service.criteria.PredictionCriteria;
import com.shalash.escore.service.dto.PredictionDTO;
import com.shalash.escore.service.mapper.PredictionMapper;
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
 * Service for executing complex queries for {@link Prediction} entities in the database.
 * The main input is a {@link PredictionCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link PredictionDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class PredictionQueryService extends QueryService<Prediction> {

    private static final Logger LOG = LoggerFactory.getLogger(PredictionQueryService.class);

    private final PredictionRepository predictionRepository;

    private final PredictionMapper predictionMapper;

    public PredictionQueryService(PredictionRepository predictionRepository, PredictionMapper predictionMapper) {
        this.predictionRepository = predictionRepository;
        this.predictionMapper = predictionMapper;
    }

    /**
     * Return a {@link Page} of {@link PredictionDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<PredictionDTO> findByCriteria(PredictionCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Prediction> specification = createSpecification(criteria);
        return predictionRepository.findAll(specification, page).map(predictionMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(PredictionCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Prediction> specification = createSpecification(criteria);
        return predictionRepository.count(specification);
    }

    /**
     * Function to convert {@link PredictionCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Prediction> createSpecification(PredictionCriteria criteria) {
        Specification<Prediction> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Prediction_.id),
                buildRangeSpecification(criteria.getVotedAt(), Prediction_.votedAt),
                buildSpecification(criteria.getUserId(), root -> root.join(Prediction_.user, JoinType.LEFT).get(User_.id)),
                buildSpecification(criteria.getMatchId(), root -> root.join(Prediction_.match, JoinType.LEFT).get(Match_.id)),
                buildSpecification(criteria.getTeamId(), root -> root.join(Prediction_.team, JoinType.LEFT).get(Team_.id))
            );
        }
        return specification;
    }
}
