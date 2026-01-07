package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.Player;
import com.shalash.escore.repository.PlayerRepository;
import com.shalash.escore.service.criteria.PlayerCriteria;
import com.shalash.escore.service.dto.PlayerDTO;
import com.shalash.escore.service.mapper.PlayerMapper;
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
 * Service for executing complex queries for {@link Player} entities in the database.
 * The main input is a {@link PlayerCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link PlayerDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class PlayerQueryService extends QueryService<Player> {

    private static final Logger LOG = LoggerFactory.getLogger(PlayerQueryService.class);

    private final PlayerRepository playerRepository;

    private final PlayerMapper playerMapper;

    public PlayerQueryService(PlayerRepository playerRepository, PlayerMapper playerMapper) {
        this.playerRepository = playerRepository;
        this.playerMapper = playerMapper;
    }

    /**
     * Return a {@link Page} of {@link PlayerDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<PlayerDTO> findByCriteria(PlayerCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Player> specification = createSpecification(criteria);
        return playerRepository.fetchBagRelationships(playerRepository.findAll(specification, page)).map(playerMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(PlayerCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Player> specification = createSpecification(criteria);
        return playerRepository.count(specification);
    }

    /**
     * Function to convert {@link PlayerCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Player> createSpecification(PlayerCriteria criteria) {
        Specification<Player> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Player_.id),
                buildStringSpecification(criteria.getFirstName(), Player_.firstName),
                buildStringSpecification(criteria.getLastName(), Player_.lastName),
                buildRangeSpecification(criteria.getBirthDate(), Player_.birthDate),
                buildStringSpecification(criteria.getNationality(), Player_.nationality),
                buildStringSpecification(criteria.getPhoto(), Player_.photo),
                buildStringSpecification(criteria.getPhotoDark(), Player_.photoDark),
                buildStringSpecification(criteria.getSocialLink(), Player_.socialLink),
                buildRangeSpecification(criteria.getTotalEarnings(), Player_.totalEarnings),
                buildStringSpecification(criteria.getMainGame(), Player_.mainGame),
                buildRangeSpecification(criteria.getNumberOfAchievements(), Player_.numberOfAchievements),
                buildRangeSpecification(criteria.getMarketValue(), Player_.marketValue),
                buildRangeSpecification(criteria.getWorldRanking(), Player_.worldRanking),
                buildSpecification(criteria.getAchievementsId(), root -> root.join(Player_.achievements, JoinType.LEFT).get(Achievement_.id)
                ),
                buildSpecification(criteria.getCountryId(), root -> root.join(Player_.country, JoinType.LEFT).get(Country_.id)),
                buildSpecification(criteria.getTeamId(), root -> root.join(Player_.teams, JoinType.LEFT).get(Team_.id)),
                buildSpecification(criteria.getGameId(), root -> root.join(Player_.games, JoinType.LEFT).get(Game_.id)),
                buildSpecification(criteria.getTournamentId(), root -> root.join(Player_.tournaments, JoinType.LEFT).get(Tournament_.id)),
                buildSpecification(criteria.getSocialLinksId(), root -> root.join(Player_.socialLinks, JoinType.LEFT).get(SocialLink_.id)),
                buildSpecification(criteria.getFavoriteCharactersId(), root ->
                    root.join(Player_.favoriteCharacters, JoinType.LEFT).get(FavoriteCharacter_.id)
                ),
                buildSpecification(criteria.getNewsId(), root -> root.join(Player_.news, JoinType.LEFT).get(News_.id)),
                buildSpecification(criteria.getLineupId(), root -> root.join(Player_.lineups, JoinType.LEFT).get(Lineup_.id))
            );
        }
        return specification;
    }
}
