package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class UserFavoriteCriteriaTest {

    @Test
    void newUserFavoriteCriteriaHasAllFiltersNullTest() {
        var userFavoriteCriteria = new UserFavoriteCriteria();
        assertThat(userFavoriteCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void userFavoriteCriteriaFluentMethodsCreatesFiltersTest() {
        var userFavoriteCriteria = new UserFavoriteCriteria();

        setAllFilters(userFavoriteCriteria);

        assertThat(userFavoriteCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void userFavoriteCriteriaCopyCreatesNullFilterTest() {
        var userFavoriteCriteria = new UserFavoriteCriteria();
        var copy = userFavoriteCriteria.copy();

        assertThat(userFavoriteCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(userFavoriteCriteria)
        );
    }

    @Test
    void userFavoriteCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var userFavoriteCriteria = new UserFavoriteCriteria();
        setAllFilters(userFavoriteCriteria);

        var copy = userFavoriteCriteria.copy();

        assertThat(userFavoriteCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(userFavoriteCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var userFavoriteCriteria = new UserFavoriteCriteria();

        assertThat(userFavoriteCriteria).hasToString("UserFavoriteCriteria{}");
    }

    private static void setAllFilters(UserFavoriteCriteria userFavoriteCriteria) {
        userFavoriteCriteria.id();
        userFavoriteCriteria.favoriteType();
        userFavoriteCriteria.entityId();
        userFavoriteCriteria.entityType();
        userFavoriteCriteria.addedAt();
        userFavoriteCriteria.userId();
        userFavoriteCriteria.teamId();
        userFavoriteCriteria.playerId();
        userFavoriteCriteria.gameId();
        userFavoriteCriteria.tournamentId();
        userFavoriteCriteria.distinct();
    }

    private static Condition<UserFavoriteCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getFavoriteType()) &&
                condition.apply(criteria.getEntityId()) &&
                condition.apply(criteria.getEntityType()) &&
                condition.apply(criteria.getAddedAt()) &&
                condition.apply(criteria.getUserId()) &&
                condition.apply(criteria.getTeamId()) &&
                condition.apply(criteria.getPlayerId()) &&
                condition.apply(criteria.getGameId()) &&
                condition.apply(criteria.getTournamentId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<UserFavoriteCriteria> copyFiltersAre(
        UserFavoriteCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getFavoriteType(), copy.getFavoriteType()) &&
                condition.apply(criteria.getEntityId(), copy.getEntityId()) &&
                condition.apply(criteria.getEntityType(), copy.getEntityType()) &&
                condition.apply(criteria.getAddedAt(), copy.getAddedAt()) &&
                condition.apply(criteria.getUserId(), copy.getUserId()) &&
                condition.apply(criteria.getTeamId(), copy.getTeamId()) &&
                condition.apply(criteria.getPlayerId(), copy.getPlayerId()) &&
                condition.apply(criteria.getGameId(), copy.getGameId()) &&
                condition.apply(criteria.getTournamentId(), copy.getTournamentId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
