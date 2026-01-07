package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class GameCriteriaTest {

    @Test
    void newGameCriteriaHasAllFiltersNullTest() {
        var gameCriteria = new GameCriteria();
        assertThat(gameCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void gameCriteriaFluentMethodsCreatesFiltersTest() {
        var gameCriteria = new GameCriteria();

        setAllFilters(gameCriteria);

        assertThat(gameCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void gameCriteriaCopyCreatesNullFilterTest() {
        var gameCriteria = new GameCriteria();
        var copy = gameCriteria.copy();

        assertThat(gameCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(gameCriteria)
        );
    }

    @Test
    void gameCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var gameCriteria = new GameCriteria();
        setAllFilters(gameCriteria);

        var copy = gameCriteria.copy();

        assertThat(gameCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(gameCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var gameCriteria = new GameCriteria();

        assertThat(gameCriteria).hasToString("GameCriteria{}");
    }

    private static void setAllFilters(GameCriteria gameCriteria) {
        gameCriteria.id();
        gameCriteria.name();
        gameCriteria.icon();
        gameCriteria.iconDark();
        gameCriteria.teamId();
        gameCriteria.playerId();
        gameCriteria.tournamentId();
        gameCriteria.newsId();
        gameCriteria.distinct();
    }

    private static Condition<GameCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getIcon()) &&
                condition.apply(criteria.getIconDark()) &&
                condition.apply(criteria.getTeamId()) &&
                condition.apply(criteria.getPlayerId()) &&
                condition.apply(criteria.getTournamentId()) &&
                condition.apply(criteria.getNewsId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<GameCriteria> copyFiltersAre(GameCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getIcon(), copy.getIcon()) &&
                condition.apply(criteria.getIconDark(), copy.getIconDark()) &&
                condition.apply(criteria.getTeamId(), copy.getTeamId()) &&
                condition.apply(criteria.getPlayerId(), copy.getPlayerId()) &&
                condition.apply(criteria.getTournamentId(), copy.getTournamentId()) &&
                condition.apply(criteria.getNewsId(), copy.getNewsId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
