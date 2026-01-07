package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.Achievement;
import com.shalash.escore.repository.AchievementRepository;
import com.shalash.escore.service.criteria.AchievementCriteria;
import com.shalash.escore.service.dto.AchievementDTO;
import com.shalash.escore.service.mapper.AchievementMapper;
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
 * Service for executing complex queries for {@link Achievement} entities in the database.
 * The main input is a {@link AchievementCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link AchievementDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class AchievementQueryService extends QueryService<Achievement> {

    private static final Logger LOG = LoggerFactory.getLogger(AchievementQueryService.class);

    private final AchievementRepository achievementRepository;

    private final AchievementMapper achievementMapper;

    public AchievementQueryService(AchievementRepository achievementRepository, AchievementMapper achievementMapper) {
        this.achievementRepository = achievementRepository;
        this.achievementMapper = achievementMapper;
    }

    /**
     * Return a {@link Page} of {@link AchievementDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<AchievementDTO> findByCriteria(AchievementCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Achievement> specification = createSpecification(criteria);
        return achievementRepository.findAll(specification, page).map(achievementMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(AchievementCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Achievement> specification = createSpecification(criteria);
        return achievementRepository.count(specification);
    }

    /**
     * Function to convert {@link AchievementCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Achievement> createSpecification(AchievementCriteria criteria) {
        Specification<Achievement> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Achievement_.id),
                buildStringSpecification(criteria.getTitle(), Achievement_.title),
                buildRangeSpecification(criteria.getAchievedDate(), Achievement_.achievedDate),
                buildSpecification(criteria.getTournamentId(), root -> root.join(Achievement_.tournament, JoinType.LEFT).get(Tournament_.id)
                ),
                buildSpecification(criteria.getGameId(), root -> root.join(Achievement_.game, JoinType.LEFT).get(Game_.id)),
                buildSpecification(criteria.getPlayerId(), root -> root.join(Achievement_.player, JoinType.LEFT).get(Player_.id)),
                buildSpecification(criteria.getTeamId(), root -> root.join(Achievement_.team, JoinType.LEFT).get(Team_.id))
            );
        }
        return specification;
    }
}
