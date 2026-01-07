package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class FavoriteCharacterCriteriaTest {

    @Test
    void newFavoriteCharacterCriteriaHasAllFiltersNullTest() {
        var favoriteCharacterCriteria = new FavoriteCharacterCriteria();
        assertThat(favoriteCharacterCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void favoriteCharacterCriteriaFluentMethodsCreatesFiltersTest() {
        var favoriteCharacterCriteria = new FavoriteCharacterCriteria();

        setAllFilters(favoriteCharacterCriteria);

        assertThat(favoriteCharacterCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void favoriteCharacterCriteriaCopyCreatesNullFilterTest() {
        var favoriteCharacterCriteria = new FavoriteCharacterCriteria();
        var copy = favoriteCharacterCriteria.copy();

        assertThat(favoriteCharacterCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(favoriteCharacterCriteria)
        );
    }

    @Test
    void favoriteCharacterCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var favoriteCharacterCriteria = new FavoriteCharacterCriteria();
        setAllFilters(favoriteCharacterCriteria);

        var copy = favoriteCharacterCriteria.copy();

        assertThat(favoriteCharacterCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(favoriteCharacterCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var favoriteCharacterCriteria = new FavoriteCharacterCriteria();

        assertThat(favoriteCharacterCriteria).hasToString("FavoriteCharacterCriteria{}");
    }

    private static void setAllFilters(FavoriteCharacterCriteria favoriteCharacterCriteria) {
        favoriteCharacterCriteria.id();
        favoriteCharacterCriteria.name();
        favoriteCharacterCriteria.icon();
        favoriteCharacterCriteria.gameName();
        favoriteCharacterCriteria.playerId();
        favoriteCharacterCriteria.distinct();
    }

    private static Condition<FavoriteCharacterCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getIcon()) &&
                condition.apply(criteria.getGameName()) &&
                condition.apply(criteria.getPlayerId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<FavoriteCharacterCriteria> copyFiltersAre(
        FavoriteCharacterCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getIcon(), copy.getIcon()) &&
                condition.apply(criteria.getGameName(), copy.getGameName()) &&
                condition.apply(criteria.getPlayerId(), copy.getPlayerId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
