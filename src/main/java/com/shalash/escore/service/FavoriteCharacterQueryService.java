package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.FavoriteCharacter;
import com.shalash.escore.repository.FavoriteCharacterRepository;
import com.shalash.escore.service.criteria.FavoriteCharacterCriteria;
import com.shalash.escore.service.dto.FavoriteCharacterDTO;
import com.shalash.escore.service.mapper.FavoriteCharacterMapper;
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
 * Service for executing complex queries for {@link FavoriteCharacter} entities in the database.
 * The main input is a {@link FavoriteCharacterCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link FavoriteCharacterDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class FavoriteCharacterQueryService extends QueryService<FavoriteCharacter> {

    private static final Logger LOG = LoggerFactory.getLogger(FavoriteCharacterQueryService.class);

    private final FavoriteCharacterRepository favoriteCharacterRepository;

    private final FavoriteCharacterMapper favoriteCharacterMapper;

    public FavoriteCharacterQueryService(
        FavoriteCharacterRepository favoriteCharacterRepository,
        FavoriteCharacterMapper favoriteCharacterMapper
    ) {
        this.favoriteCharacterRepository = favoriteCharacterRepository;
        this.favoriteCharacterMapper = favoriteCharacterMapper;
    }

    /**
     * Return a {@link Page} of {@link FavoriteCharacterDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<FavoriteCharacterDTO> findByCriteria(FavoriteCharacterCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<FavoriteCharacter> specification = createSpecification(criteria);
        return favoriteCharacterRepository.findAll(specification, page).map(favoriteCharacterMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(FavoriteCharacterCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<FavoriteCharacter> specification = createSpecification(criteria);
        return favoriteCharacterRepository.count(specification);
    }

    /**
     * Function to convert {@link FavoriteCharacterCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<FavoriteCharacter> createSpecification(FavoriteCharacterCriteria criteria) {
        Specification<FavoriteCharacter> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), FavoriteCharacter_.id),
                buildStringSpecification(criteria.getName(), FavoriteCharacter_.name),
                buildStringSpecification(criteria.getIcon(), FavoriteCharacter_.icon),
                buildStringSpecification(criteria.getGameName(), FavoriteCharacter_.gameName),
                buildSpecification(criteria.getPlayerId(), root -> root.join(FavoriteCharacter_.player, JoinType.LEFT).get(Player_.id))
            );
        }
        return specification;
    }
}
