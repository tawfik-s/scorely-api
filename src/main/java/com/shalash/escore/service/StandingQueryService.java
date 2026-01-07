package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.Standing;
import com.shalash.escore.repository.StandingRepository;
import com.shalash.escore.service.criteria.StandingCriteria;
import com.shalash.escore.service.dto.StandingDTO;
import com.shalash.escore.service.mapper.StandingMapper;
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
 * Service for executing complex queries for {@link Standing} entities in the database.
 * The main input is a {@link StandingCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link StandingDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class StandingQueryService extends QueryService<Standing> {

    private static final Logger LOG = LoggerFactory.getLogger(StandingQueryService.class);

    private final StandingRepository standingRepository;

    private final StandingMapper standingMapper;

    public StandingQueryService(StandingRepository standingRepository, StandingMapper standingMapper) {
        this.standingRepository = standingRepository;
        this.standingMapper = standingMapper;
    }

    /**
     * Return a {@link Page} of {@link StandingDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<StandingDTO> findByCriteria(StandingCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Standing> specification = createSpecification(criteria);
        return standingRepository.findAll(specification, page).map(standingMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(StandingCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Standing> specification = createSpecification(criteria);
        return standingRepository.count(specification);
    }

    /**
     * Function to convert {@link StandingCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Standing> createSpecification(StandingCriteria criteria) {
        Specification<Standing> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Standing_.id),
                buildRangeSpecification(criteria.getWins(), Standing_.wins),
                buildRangeSpecification(criteria.getLosses(), Standing_.losses),
                buildRangeSpecification(criteria.getDraws(), Standing_.draws),
                buildRangeSpecification(criteria.getPoints(), Standing_.points),
                buildRangeSpecification(criteria.getPosition(), Standing_.position),
                buildSpecification(criteria.getTeamId(), root -> root.join(Standing_.team, JoinType.LEFT).get(Team_.id)),
                buildSpecification(criteria.getTournamentId(), root -> root.join(Standing_.tournament, JoinType.LEFT).get(Tournament_.id))
            );
        }
        return specification;
    }
}
