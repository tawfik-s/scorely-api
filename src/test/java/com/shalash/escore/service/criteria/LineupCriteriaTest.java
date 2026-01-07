package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class LineupCriteriaTest {

    @Test
    void newLineupCriteriaHasAllFiltersNullTest() {
        var lineupCriteria = new LineupCriteria();
        assertThat(lineupCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void lineupCriteriaFluentMethodsCreatesFiltersTest() {
        var lineupCriteria = new LineupCriteria();

        setAllFilters(lineupCriteria);

        assertThat(lineupCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void lineupCriteriaCopyCreatesNullFilterTest() {
        var lineupCriteria = new LineupCriteria();
        var copy = lineupCriteria.copy();

        assertThat(lineupCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(lineupCriteria)
        );
    }

    @Test
    void lineupCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var lineupCriteria = new LineupCriteria();
        setAllFilters(lineupCriteria);

        var copy = lineupCriteria.copy();

        assertThat(lineupCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(lineupCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var lineupCriteria = new LineupCriteria();

        assertThat(lineupCriteria).hasToString("LineupCriteria{}");
    }

    private static void setAllFilters(LineupCriteria lineupCriteria) {
        lineupCriteria.id();
        lineupCriteria.matchId();
        lineupCriteria.teamId();
        lineupCriteria.playerId();
        lineupCriteria.distinct();
    }

    private static Condition<LineupCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getMatchId()) &&
                condition.apply(criteria.getTeamId()) &&
                condition.apply(criteria.getPlayerId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<LineupCriteria> copyFiltersAre(LineupCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getMatchId(), copy.getMatchId()) &&
                condition.apply(criteria.getTeamId(), copy.getTeamId()) &&
                condition.apply(criteria.getPlayerId(), copy.getPlayerId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
