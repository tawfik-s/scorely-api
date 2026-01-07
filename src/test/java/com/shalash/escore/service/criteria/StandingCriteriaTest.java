package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class StandingCriteriaTest {

    @Test
    void newStandingCriteriaHasAllFiltersNullTest() {
        var standingCriteria = new StandingCriteria();
        assertThat(standingCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void standingCriteriaFluentMethodsCreatesFiltersTest() {
        var standingCriteria = new StandingCriteria();

        setAllFilters(standingCriteria);

        assertThat(standingCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void standingCriteriaCopyCreatesNullFilterTest() {
        var standingCriteria = new StandingCriteria();
        var copy = standingCriteria.copy();

        assertThat(standingCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(standingCriteria)
        );
    }

    @Test
    void standingCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var standingCriteria = new StandingCriteria();
        setAllFilters(standingCriteria);

        var copy = standingCriteria.copy();

        assertThat(standingCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(standingCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var standingCriteria = new StandingCriteria();

        assertThat(standingCriteria).hasToString("StandingCriteria{}");
    }

    private static void setAllFilters(StandingCriteria standingCriteria) {
        standingCriteria.id();
        standingCriteria.wins();
        standingCriteria.losses();
        standingCriteria.draws();
        standingCriteria.points();
        standingCriteria.position();
        standingCriteria.teamId();
        standingCriteria.tournamentId();
        standingCriteria.distinct();
    }

    private static Condition<StandingCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getWins()) &&
                condition.apply(criteria.getLosses()) &&
                condition.apply(criteria.getDraws()) &&
                condition.apply(criteria.getPoints()) &&
                condition.apply(criteria.getPosition()) &&
                condition.apply(criteria.getTeamId()) &&
                condition.apply(criteria.getTournamentId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<StandingCriteria> copyFiltersAre(StandingCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getWins(), copy.getWins()) &&
                condition.apply(criteria.getLosses(), copy.getLosses()) &&
                condition.apply(criteria.getDraws(), copy.getDraws()) &&
                condition.apply(criteria.getPoints(), copy.getPoints()) &&
                condition.apply(criteria.getPosition(), copy.getPosition()) &&
                condition.apply(criteria.getTeamId(), copy.getTeamId()) &&
                condition.apply(criteria.getTournamentId(), copy.getTournamentId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
