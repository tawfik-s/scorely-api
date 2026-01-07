package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.Game;
import com.shalash.escore.repository.GameRepository;
import com.shalash.escore.service.criteria.GameCriteria;
import com.shalash.escore.service.dto.GameDTO;
import com.shalash.escore.service.mapper.GameMapper;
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
 * Service for executing complex queries for {@link Game} entities in the database.
 * The main input is a {@link GameCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link GameDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class GameQueryService extends QueryService<Game> {

    private static final Logger LOG = LoggerFactory.getLogger(GameQueryService.class);

    private final GameRepository gameRepository;

    private final GameMapper gameMapper;

    public GameQueryService(GameRepository gameRepository, GameMapper gameMapper) {
        this.gameRepository = gameRepository;
        this.gameMapper = gameMapper;
    }

    /**
     * Return a {@link Page} of {@link GameDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<GameDTO> findByCriteria(GameCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Game> specification = createSpecification(criteria);
        return gameRepository.findAll(specification, page).map(gameMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(GameCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Game> specification = createSpecification(criteria);
        return gameRepository.count(specification);
    }

    /**
     * Function to convert {@link GameCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Game> createSpecification(GameCriteria criteria) {
        Specification<Game> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Game_.id),
                buildStringSpecification(criteria.getName(), Game_.name),
                buildStringSpecification(criteria.getIcon(), Game_.icon),
                buildStringSpecification(criteria.getIconDark(), Game_.iconDark),
                buildSpecification(criteria.getTeamId(), root -> root.join(Game_.teams, JoinType.LEFT).get(Team_.id)),
                buildSpecification(criteria.getPlayerId(), root -> root.join(Game_.players, JoinType.LEFT).get(Player_.id)),
                buildSpecification(criteria.getTournamentId(), root -> root.join(Game_.tournaments, JoinType.LEFT).get(Tournament_.id)),
                buildSpecification(criteria.getNewsId(), root -> root.join(Game_.news, JoinType.LEFT).get(News_.id))
            );
        }
        return specification;
    }
}
