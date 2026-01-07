package com.shalash.escore.repository;

import com.shalash.escore.domain.Lineup;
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
public class LineupRepositoryWithBagRelationshipsImpl implements LineupRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String LINEUPS_PARAMETER = "lineups";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Lineup> fetchBagRelationships(Optional<Lineup> lineup) {
        return lineup.map(this::fetchPlayers);
    }

    @Override
    public Page<Lineup> fetchBagRelationships(Page<Lineup> lineups) {
        return new PageImpl<>(fetchBagRelationships(lineups.getContent()), lineups.getPageable(), lineups.getTotalElements());
    }

    @Override
    public List<Lineup> fetchBagRelationships(List<Lineup> lineups) {
        return Optional.of(lineups).map(this::fetchPlayers).orElse(Collections.emptyList());
    }

    Lineup fetchPlayers(Lineup result) {
        return entityManager
            .createQuery("select lineup from Lineup lineup left join fetch lineup.players where lineup.id = :id", Lineup.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Lineup> fetchPlayers(List<Lineup> lineups) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, lineups.size()).forEach(index -> order.put(lineups.get(index).getId(), index));
        List<Lineup> result = entityManager
            .createQuery("select lineup from Lineup lineup left join fetch lineup.players where lineup in :lineups", Lineup.class)
            .setParameter(LINEUPS_PARAMETER, lineups)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
