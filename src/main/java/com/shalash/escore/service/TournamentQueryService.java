package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.repository.TournamentRepository;
import com.shalash.escore.service.criteria.TournamentCriteria;
import com.shalash.escore.service.dto.TournamentDTO;
import com.shalash.escore.service.mapper.TournamentMapper;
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
 * Service for executing complex queries for {@link Tournament} entities in the database.
 * The main input is a {@link TournamentCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link TournamentDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class TournamentQueryService extends QueryService<Tournament> {

    private static final Logger LOG = LoggerFactory.getLogger(TournamentQueryService.class);

    private final TournamentRepository tournamentRepository;

    private final TournamentMapper tournamentMapper;

    public TournamentQueryService(TournamentRepository tournamentRepository, TournamentMapper tournamentMapper) {
        this.tournamentRepository = tournamentRepository;
        this.tournamentMapper = tournamentMapper;
    }

    /**
     * Return a {@link Page} of {@link TournamentDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<TournamentDTO> findByCriteria(TournamentCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Tournament> specification = createSpecification(criteria);
        return tournamentRepository.fetchBagRelationships(tournamentRepository.findAll(specification, page)).map(tournamentMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(TournamentCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Tournament> specification = createSpecification(criteria);
        return tournamentRepository.count(specification);
    }

    /**
     * Function to convert {@link TournamentCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Tournament> createSpecification(TournamentCriteria criteria) {
        Specification<Tournament> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Tournament_.id),
                buildStringSpecification(criteria.getName(), Tournament_.name),
                buildStringSpecification(criteria.getOrganizer(), Tournament_.organizer),
                buildRangeSpecification(criteria.getStartDate(), Tournament_.startDate),
                buildRangeSpecification(criteria.getEndDate(), Tournament_.endDate),
                buildStringSpecification(criteria.getVenue(), Tournament_.venue),
                buildRangeSpecification(criteria.getPrizePool(), Tournament_.prizePool),
                buildSpecification(criteria.getStatus(), Tournament_.status),
                buildStringSpecification(criteria.getLogo(), Tournament_.logo),
                buildStringSpecification(criteria.getLogoDark(), Tournament_.logoDark),
                buildRangeSpecification(criteria.getWinningPoints(), Tournament_.winningPoints),
                buildRangeSpecification(criteria.getLosingPoints(), Tournament_.losingPoints),
                buildRangeSpecification(criteria.getDrawPoints(), Tournament_.drawPoints),
                buildSpecification(criteria.getCountryId(), root -> root.join(Tournament_.country, JoinType.LEFT).get(Country_.id)),
                buildSpecification(criteria.getGameId(), root -> root.join(Tournament_.games, JoinType.LEFT).get(Game_.id)),
                buildSpecification(criteria.getSocialLinksId(), root ->
                    root.join(Tournament_.socialLinks, JoinType.LEFT).get(SocialLink_.id)
                ),
                buildSpecification(criteria.getTeamId(), root -> root.join(Tournament_.teams, JoinType.LEFT).get(Team_.id)),
                buildSpecification(criteria.getPlayerId(), root -> root.join(Tournament_.players, JoinType.LEFT).get(Player_.id)),
                buildSpecification(criteria.getNewsId(), root -> root.join(Tournament_.news, JoinType.LEFT).get(News_.id))
            );
        }
        return specification;
    }
}
