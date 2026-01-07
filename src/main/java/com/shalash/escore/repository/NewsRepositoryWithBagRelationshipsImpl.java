package com.shalash.escore.repository;

import com.shalash.escore.domain.News;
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
public class NewsRepositoryWithBagRelationshipsImpl implements NewsRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String NEWS_PARAMETER = "news";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<News> fetchBagRelationships(Optional<News> news) {
        return news
            .map(this::fetchGames)
            .map(this::fetchTeams)
            .map(this::fetchTournaments)
            .map(this::fetchPlayers)
            .map(this::fetchTransfers);
    }

    @Override
    public Page<News> fetchBagRelationships(Page<News> news) {
        return new PageImpl<>(fetchBagRelationships(news.getContent()), news.getPageable(), news.getTotalElements());
    }

    @Override
    public List<News> fetchBagRelationships(List<News> news) {
        return Optional.of(news)
            .map(this::fetchGames)
            .map(this::fetchTeams)
            .map(this::fetchTournaments)
            .map(this::fetchPlayers)
            .map(this::fetchTransfers)
            .orElse(Collections.emptyList());
    }

    News fetchGames(News result) {
        return entityManager
            .createQuery("select news from News news left join fetch news.games where news.id = :id", News.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<News> fetchGames(List<News> news) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, news.size()).forEach(index -> order.put(news.get(index).getId(), index));
        List<News> result = entityManager
            .createQuery("select news from News news left join fetch news.games where news in :news", News.class)
            .setParameter(NEWS_PARAMETER, news)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }

    News fetchTeams(News result) {
        return entityManager
            .createQuery("select news from News news left join fetch news.teams where news.id = :id", News.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<News> fetchTeams(List<News> news) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, news.size()).forEach(index -> order.put(news.get(index).getId(), index));
        List<News> result = entityManager
            .createQuery("select news from News news left join fetch news.teams where news in :news", News.class)
            .setParameter(NEWS_PARAMETER, news)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }

    News fetchTournaments(News result) {
        return entityManager
            .createQuery("select news from News news left join fetch news.tournaments where news.id = :id", News.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<News> fetchTournaments(List<News> news) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, news.size()).forEach(index -> order.put(news.get(index).getId(), index));
        List<News> result = entityManager
            .createQuery("select news from News news left join fetch news.tournaments where news in :news", News.class)
            .setParameter(NEWS_PARAMETER, news)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }

    News fetchPlayers(News result) {
        return entityManager
            .createQuery("select news from News news left join fetch news.players where news.id = :id", News.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<News> fetchPlayers(List<News> news) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, news.size()).forEach(index -> order.put(news.get(index).getId(), index));
        List<News> result = entityManager
            .createQuery("select news from News news left join fetch news.players where news in :news", News.class)
            .setParameter(NEWS_PARAMETER, news)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }

    News fetchTransfers(News result) {
        return entityManager
            .createQuery("select news from News news left join fetch news.transfers where news.id = :id", News.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<News> fetchTransfers(List<News> news) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, news.size()).forEach(index -> order.put(news.get(index).getId(), index));
        List<News> result = entityManager
            .createQuery("select news from News news left join fetch news.transfers where news in :news", News.class)
            .setParameter(NEWS_PARAMETER, news)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
