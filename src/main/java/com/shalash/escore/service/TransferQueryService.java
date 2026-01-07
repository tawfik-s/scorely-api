package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.Transfer;
import com.shalash.escore.repository.TransferRepository;
import com.shalash.escore.service.criteria.TransferCriteria;
import com.shalash.escore.service.dto.TransferDTO;
import com.shalash.escore.service.mapper.TransferMapper;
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
 * Service for executing complex queries for {@link Transfer} entities in the database.
 * The main input is a {@link TransferCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link TransferDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class TransferQueryService extends QueryService<Transfer> {

    private static final Logger LOG = LoggerFactory.getLogger(TransferQueryService.class);

    private final TransferRepository transferRepository;

    private final TransferMapper transferMapper;

    public TransferQueryService(TransferRepository transferRepository, TransferMapper transferMapper) {
        this.transferRepository = transferRepository;
        this.transferMapper = transferMapper;
    }

    /**
     * Return a {@link Page} of {@link TransferDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<TransferDTO> findByCriteria(TransferCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Transfer> specification = createSpecification(criteria);
        return transferRepository.findAll(specification, page).map(transferMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(TransferCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Transfer> specification = createSpecification(criteria);
        return transferRepository.count(specification);
    }

    /**
     * Function to convert {@link TransferCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Transfer> createSpecification(TransferCriteria criteria) {
        Specification<Transfer> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Transfer_.id),
                buildRangeSpecification(criteria.getTransferDate(), Transfer_.transferDate),
                buildRangeSpecification(criteria.getTransferFee(), Transfer_.transferFee),
                buildSpecification(criteria.getPlayerId(), root -> root.join(Transfer_.player, JoinType.LEFT).get(Player_.id)),
                buildSpecification(criteria.getFromTeamId(), root -> root.join(Transfer_.fromTeam, JoinType.LEFT).get(Team_.id)),
                buildSpecification(criteria.getToTeamId(), root -> root.join(Transfer_.toTeam, JoinType.LEFT).get(Team_.id)),
                buildSpecification(criteria.getNewsId(), root -> root.join(Transfer_.news, JoinType.LEFT).get(News_.id))
            );
        }
        return specification;
    }
}
