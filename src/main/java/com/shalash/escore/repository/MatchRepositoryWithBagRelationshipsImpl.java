package com.shalash.escore.repository;

import com.shalash.escore.domain.Match;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class MatchRepositoryWithBagRelationshipsImpl implements MatchRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String MATCHES_PARAMETER = "matches";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Match> fetchBagRelationships(Optional<Match> match) {
        return match.map(this::fetchTeams);
    }

    @Override
    public Page<Match> fetchBagRelationships(Page<Match> matches) {
        return new PageImpl<>(fetchBagRelationships(matches.getContent()), matches.getPageable(), matches.getTotalElements());
    }

    @Override
    public List<Match> fetchBagRelationships(List<Match> matches) {
        return Optional.of(matches).map(this::fetchTeams).orElse(Collections.emptyList());
    }

    Match fetchTeams(Match result) {
        return entityManager
            .createQuery("select match from Match match left join fetch match.teams where match.id = :id", Match.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Match> fetchTeams(List<Match> matches) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, matches.size()).forEach(index -> order.put(matches.get(index).getId(), index));
        List<Match> result = entityManager
            .createQuery("select match from Match match left join fetch match.teams where match in :matches", Match.class)
            .setParameter(MATCHES_PARAMETER, matches)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
