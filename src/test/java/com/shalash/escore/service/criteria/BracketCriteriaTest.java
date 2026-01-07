package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class BracketCriteriaTest {

    @Test
    void newBracketCriteriaHasAllFiltersNullTest() {
        var bracketCriteria = new BracketCriteria();
        assertThat(bracketCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void bracketCriteriaFluentMethodsCreatesFiltersTest() {
        var bracketCriteria = new BracketCriteria();

        setAllFilters(bracketCriteria);

        assertThat(bracketCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void bracketCriteriaCopyCreatesNullFilterTest() {
        var bracketCriteria = new BracketCriteria();
        var copy = bracketCriteria.copy();

        assertThat(bracketCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(bracketCriteria)
        );
    }

    @Test
    void bracketCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var bracketCriteria = new BracketCriteria();
        setAllFilters(bracketCriteria);

        var copy = bracketCriteria.copy();

        assertThat(bracketCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(bracketCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var bracketCriteria = new BracketCriteria();

        assertThat(bracketCriteria).hasToString("BracketCriteria{}");
    }

    private static void setAllFilters(BracketCriteria bracketCriteria) {
        bracketCriteria.id();
        bracketCriteria.bracketType();
        bracketCriteria.tournamentId();
        bracketCriteria.distinct();
    }

    private static Condition<BracketCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getBracketType()) &&
                condition.apply(criteria.getTournamentId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<BracketCriteria> copyFiltersAre(BracketCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getBracketType(), copy.getBracketType()) &&
                condition.apply(criteria.getTournamentId(), copy.getTournamentId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
