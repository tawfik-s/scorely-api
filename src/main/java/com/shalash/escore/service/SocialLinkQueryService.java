package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.SocialLink;
import com.shalash.escore.repository.SocialLinkRepository;
import com.shalash.escore.service.criteria.SocialLinkCriteria;
import com.shalash.escore.service.dto.SocialLinkDTO;
import com.shalash.escore.service.mapper.SocialLinkMapper;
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
 * Service for executing complex queries for {@link SocialLink} entities in the database.
 * The main input is a {@link SocialLinkCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link SocialLinkDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class SocialLinkQueryService extends QueryService<SocialLink> {

    private static final Logger LOG = LoggerFactory.getLogger(SocialLinkQueryService.class);

    private final SocialLinkRepository socialLinkRepository;

    private final SocialLinkMapper socialLinkMapper;

    public SocialLinkQueryService(SocialLinkRepository socialLinkRepository, SocialLinkMapper socialLinkMapper) {
        this.socialLinkRepository = socialLinkRepository;
        this.socialLinkMapper = socialLinkMapper;
    }

    /**
     * Return a {@link Page} of {@link SocialLinkDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<SocialLinkDTO> findByCriteria(SocialLinkCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<SocialLink> specification = createSpecification(criteria);
        return socialLinkRepository.findAll(specification, page).map(socialLinkMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(SocialLinkCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<SocialLink> specification = createSpecification(criteria);
        return socialLinkRepository.count(specification);
    }

    /**
     * Function to convert {@link SocialLinkCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<SocialLink> createSpecification(SocialLinkCriteria criteria) {
        Specification<SocialLink> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), SocialLink_.id),
                buildStringSpecification(criteria.getName(), SocialLink_.name),
                buildStringSpecification(criteria.getIcon(), SocialLink_.icon),
                buildStringSpecification(criteria.getUrl(), SocialLink_.url),
                buildSpecification(criteria.getPlayerId(), root -> root.join(SocialLink_.player, JoinType.LEFT).get(Player_.id)),
                buildSpecification(criteria.getTeamId(), root -> root.join(SocialLink_.team, JoinType.LEFT).get(Team_.id)),
                buildSpecification(criteria.getTournamentId(), root -> root.join(SocialLink_.tournament, JoinType.LEFT).get(Tournament_.id))
            );
        }
        return specification;
    }
}
