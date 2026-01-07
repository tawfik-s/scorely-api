package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.UserFavorite;
import com.shalash.escore.repository.UserFavoriteRepository;
import com.shalash.escore.service.criteria.UserFavoriteCriteria;
import com.shalash.escore.service.dto.UserFavoriteDTO;
import com.shalash.escore.service.mapper.UserFavoriteMapper;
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
 * Service for executing complex queries for {@link UserFavorite} entities in the database.
 * The main input is a {@link UserFavoriteCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link UserFavoriteDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class UserFavoriteQueryService extends QueryService<UserFavorite> {

    private static final Logger LOG = LoggerFactory.getLogger(UserFavoriteQueryService.class);

    private final UserFavoriteRepository userFavoriteRepository;

    private final UserFavoriteMapper userFavoriteMapper;

    public UserFavoriteQueryService(UserFavoriteRepository userFavoriteRepository, UserFavoriteMapper userFavoriteMapper) {
        this.userFavoriteRepository = userFavoriteRepository;
        this.userFavoriteMapper = userFavoriteMapper;
    }

    /**
     * Return a {@link Page} of {@link UserFavoriteDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<UserFavoriteDTO> findByCriteria(UserFavoriteCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<UserFavorite> specification = createSpecification(criteria);
        return userFavoriteRepository.findAll(specification, page).map(userFavoriteMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(UserFavoriteCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<UserFavorite> specification = createSpecification(criteria);
        return userFavoriteRepository.count(specification);
    }

    /**
     * Function to convert {@link UserFavoriteCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<UserFavorite> createSpecification(UserFavoriteCriteria criteria) {
        Specification<UserFavorite> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), UserFavorite_.id),
                buildSpecification(criteria.getFavoriteType(), UserFavorite_.favoriteType),
                buildRangeSpecification(criteria.getEntityId(), UserFavorite_.entityId),
                buildStringSpecification(criteria.getEntityType(), UserFavorite_.entityType),
                buildRangeSpecification(criteria.getAddedAt(), UserFavorite_.addedAt),
                buildSpecification(criteria.getUserId(), root -> root.join(UserFavorite_.user, JoinType.LEFT).get(User_.id)),
                buildSpecification(criteria.getTeamId(), root -> root.join(UserFavorite_.team, JoinType.LEFT).get(Team_.id)),
                buildSpecification(criteria.getPlayerId(), root -> root.join(UserFavorite_.player, JoinType.LEFT).get(Player_.id)),
                buildSpecification(criteria.getGameId(), root -> root.join(UserFavorite_.game, JoinType.LEFT).get(Game_.id)),
                buildSpecification(criteria.getTournamentId(), root ->
                    root.join(UserFavorite_.tournament, JoinType.LEFT).get(Tournament_.id)
                )
            );
        }
        return specification;
    }
}
