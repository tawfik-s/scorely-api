package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.Lineup;
import com.shalash.escore.repository.LineupRepository;
import com.shalash.escore.service.criteria.LineupCriteria;
import com.shalash.escore.service.dto.LineupDTO;
import com.shalash.escore.service.mapper.LineupMapper;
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
 * Service for executing complex queries for {@link Lineup} entities in the database.
 * The main input is a {@link LineupCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link LineupDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class LineupQueryService extends QueryService<Lineup> {

    private static final Logger LOG = LoggerFactory.getLogger(LineupQueryService.class);

    private final LineupRepository lineupRepository;

    private final LineupMapper lineupMapper;

    public LineupQueryService(LineupRepository lineupRepository, LineupMapper lineupMapper) {
        this.lineupRepository = lineupRepository;
        this.lineupMapper = lineupMapper;
    }

    /**
     * Return a {@link Page} of {@link LineupDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<LineupDTO> findByCriteria(LineupCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Lineup> specification = createSpecification(criteria);
        return lineupRepository.fetchBagRelationships(lineupRepository.findAll(specification, page)).map(lineupMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(LineupCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Lineup> specification = createSpecification(criteria);
        return lineupRepository.count(specification);
    }

    /**
     * Function to convert {@link LineupCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Lineup> createSpecification(LineupCriteria criteria) {
        Specification<Lineup> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Lineup_.id),
                buildSpecification(criteria.getMatchId(), root -> root.join(Lineup_.match, JoinType.LEFT).get(Match_.id)),
                buildSpecification(criteria.getTeamId(), root -> root.join(Lineup_.team, JoinType.LEFT).get(Team_.id)),
                buildSpecification(criteria.getPlayerId(), root -> root.join(Lineup_.players, JoinType.LEFT).get(Player_.id))
            );
        }
        return specification;
    }
}
