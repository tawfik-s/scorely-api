package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.Bracket;
import com.shalash.escore.repository.BracketRepository;
import com.shalash.escore.service.criteria.BracketCriteria;
import com.shalash.escore.service.dto.BracketDTO;
import com.shalash.escore.service.mapper.BracketMapper;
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
 * Service for executing complex queries for {@link Bracket} entities in the database.
 * The main input is a {@link BracketCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link BracketDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class BracketQueryService extends QueryService<Bracket> {

    private static final Logger LOG = LoggerFactory.getLogger(BracketQueryService.class);

    private final BracketRepository bracketRepository;

    private final BracketMapper bracketMapper;

    public BracketQueryService(BracketRepository bracketRepository, BracketMapper bracketMapper) {
        this.bracketRepository = bracketRepository;
        this.bracketMapper = bracketMapper;
    }

    /**
     * Return a {@link Page} of {@link BracketDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<BracketDTO> findByCriteria(BracketCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Bracket> specification = createSpecification(criteria);
        return bracketRepository.findAll(specification, page).map(bracketMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(BracketCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Bracket> specification = createSpecification(criteria);
        return bracketRepository.count(specification);
    }

    /**
     * Function to convert {@link BracketCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Bracket> createSpecification(BracketCriteria criteria) {
        Specification<Bracket> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Bracket_.id),
                buildSpecification(criteria.getBracketType(), Bracket_.bracketType),
                buildSpecification(criteria.getTournamentId(), root -> root.join(Bracket_.tournament, JoinType.LEFT).get(Tournament_.id))
            );
        }
        return specification;
    }
}
