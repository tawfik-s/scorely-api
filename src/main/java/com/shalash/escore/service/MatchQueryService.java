package com.shalash.escore.service;

import com.shalash.escore.domain.*; // for static metamodels
import com.shalash.escore.domain.Match;
import com.shalash.escore.repository.MatchRepository;
import com.shalash.escore.service.criteria.MatchCriteria;
import com.shalash.escore.service.dto.MatchDTO;
import com.shalash.escore.service.mapper.MatchMapper;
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
 * Service for executing complex queries for {@link Match} entities in the database.
 * The main input is a {@link MatchCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link MatchDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class MatchQueryService extends QueryService<Match> {

    private static final Logger LOG = LoggerFactory.getLogger(MatchQueryService.class);

    private final MatchRepository matchRepository;

    private final MatchMapper matchMapper;

    public MatchQueryService(MatchRepository matchRepository, MatchMapper matchMapper) {
        this.matchRepository = matchRepository;
        this.matchMapper = matchMapper;
    }

    /**
     * Return a {@link Page} of {@link MatchDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<MatchDTO> findByCriteria(MatchCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Match> specification = createSpecification(criteria);
        return matchRepository.fetchBagRelationships(matchRepository.findAll(specification, page)).map(matchMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(MatchCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Match> specification = createSpecification(criteria);
        return matchRepository.count(specification);
    }

    /**
     * Function to convert {@link MatchCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Match> createSpecification(MatchCriteria criteria) {
        Specification<Match> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Match_.id),
                buildRangeSpecification(criteria.getMatchDate(), Match_.matchDate),
                buildStringSpecification(criteria.getMatchTime(), Match_.matchTime),
                buildSpecification(criteria.getStatus(), Match_.status),
                buildSpecification(criteria.getMatchType(), Match_.matchType),
                buildStringSpecification(criteria.getSeriesFormat(), Match_.seriesFormat),
                buildSpecification(criteria.getVenueType(), Match_.venueType),
                buildRangeSpecification(criteria.getPlayer1Score(), Match_.player1Score),
                buildRangeSpecification(criteria.getPlayer2Score(), Match_.player2Score),
                buildStringSpecification(criteria.getVenue(), Match_.venue),
                buildStringSpecification(criteria.getStreamUrl(), Match_.streamUrl),
                buildStringSpecification(criteria.getVodUrl(), Match_.vodUrl),
                buildStringSpecification(criteria.getStage(), Match_.stage),
                buildSpecification(criteria.getTournamentId(), root -> root.join(Match_.tournament, JoinType.LEFT).get(Tournament_.id)),
                buildSpecification(criteria.getWinningTeamId(), root -> root.join(Match_.winningTeam, JoinType.LEFT).get(Team_.id)),
                buildSpecification(criteria.getTeamId(), root -> root.join(Match_.teams, JoinType.LEFT).get(Team_.id))
            );
        }
        return specification;
    }
}
