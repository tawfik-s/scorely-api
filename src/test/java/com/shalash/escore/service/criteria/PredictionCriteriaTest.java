package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class PredictionCriteriaTest {

    @Test
    void newPredictionCriteriaHasAllFiltersNullTest() {
        var predictionCriteria = new PredictionCriteria();
        assertThat(predictionCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void predictionCriteriaFluentMethodsCreatesFiltersTest() {
        var predictionCriteria = new PredictionCriteria();

        setAllFilters(predictionCriteria);

        assertThat(predictionCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void predictionCriteriaCopyCreatesNullFilterTest() {
        var predictionCriteria = new PredictionCriteria();
        var copy = predictionCriteria.copy();

        assertThat(predictionCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(predictionCriteria)
        );
    }

    @Test
    void predictionCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var predictionCriteria = new PredictionCriteria();
        setAllFilters(predictionCriteria);

        var copy = predictionCriteria.copy();

        assertThat(predictionCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(predictionCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var predictionCriteria = new PredictionCriteria();

        assertThat(predictionCriteria).hasToString("PredictionCriteria{}");
    }

    private static void setAllFilters(PredictionCriteria predictionCriteria) {
        predictionCriteria.id();
        predictionCriteria.votedAt();
        predictionCriteria.userId();
        predictionCriteria.matchId();
        predictionCriteria.teamId();
        predictionCriteria.distinct();
    }

    private static Condition<PredictionCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getVotedAt()) &&
                condition.apply(criteria.getUserId()) &&
                condition.apply(criteria.getMatchId()) &&
                condition.apply(criteria.getTeamId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<PredictionCriteria> copyFiltersAre(PredictionCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getVotedAt(), copy.getVotedAt()) &&
                condition.apply(criteria.getUserId(), copy.getUserId()) &&
                condition.apply(criteria.getMatchId(), copy.getMatchId()) &&
                condition.apply(criteria.getTeamId(), copy.getTeamId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
