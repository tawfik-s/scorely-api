package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.Team;
import com.shalash.escore.repository.TeamRepository;
import com.shalash.escore.service.criteria.TeamCriteria;
import com.shalash.escore.service.dto.TeamDTO;
import com.shalash.escore.service.mapper.TeamMapper;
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
 * Service for executing complex queries for {@link Team} entities in the database.
 * The main input is a {@link TeamCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link TeamDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class TeamQueryService extends QueryService<Team> {

    private static final Logger LOG = LoggerFactory.getLogger(TeamQueryService.class);

    private final TeamRepository teamRepository;

    private final TeamMapper teamMapper;

    public TeamQueryService(TeamRepository teamRepository, TeamMapper teamMapper) {
        this.teamRepository = teamRepository;
        this.teamMapper = teamMapper;
    }

    /**
     * Return a {@link Page} of {@link TeamDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<TeamDTO> findByCriteria(TeamCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Team> specification = createSpecification(criteria);
        return teamRepository.fetchBagRelationships(teamRepository.findAll(specification, page)).map(teamMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(TeamCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Team> specification = createSpecification(criteria);
        return teamRepository.count(specification);
    }

    /**
     * Function to convert {@link TeamCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Team> createSpecification(TeamCriteria criteria) {
        Specification<Team> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Team_.id),
                buildStringSpecification(criteria.getName(), Team_.name),
                buildStringSpecification(criteria.getRegion(), Team_.region),
                buildStringSpecification(criteria.getLogo(), Team_.logo),
                buildStringSpecification(criteria.getLogoDark(), Team_.logoDark),
                buildRangeSpecification(criteria.getFoundedDate(), Team_.foundedDate),
                buildRangeSpecification(criteria.getWorldRanking(), Team_.worldRanking),
                buildRangeSpecification(criteria.getNumberOfAchievements(), Team_.numberOfAchievements),
                buildSpecification(criteria.getAchievementsId(), root -> root.join(Team_.achievements, JoinType.LEFT).get(Achievement_.id)),
                buildSpecification(criteria.getCaptainId(), root -> root.join(Team_.captain, JoinType.LEFT).get(Player_.id)),
                buildSpecification(criteria.getCountryId(), root -> root.join(Team_.country, JoinType.LEFT).get(Country_.id)),
                buildSpecification(criteria.getTournamentId(), root -> root.join(Team_.tournaments, JoinType.LEFT).get(Tournament_.id)),
                buildSpecification(criteria.getGameId(), root -> root.join(Team_.games, JoinType.LEFT).get(Game_.id)),
                buildSpecification(criteria.getSocialLinksId(), root -> root.join(Team_.socialLinks, JoinType.LEFT).get(SocialLink_.id)),
                buildSpecification(criteria.getMatchId(), root -> root.join(Team_.matches, JoinType.LEFT).get(Match_.id)),
                buildSpecification(criteria.getPlayerId(), root -> root.join(Team_.players, JoinType.LEFT).get(Player_.id)),
                buildSpecification(criteria.getNewsId(), root -> root.join(Team_.news, JoinType.LEFT).get(News_.id))
            );
        }
        return specification;
    }
}
