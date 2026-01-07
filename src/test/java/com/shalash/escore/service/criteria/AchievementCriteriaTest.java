package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class AchievementCriteriaTest {

    @Test
    void newAchievementCriteriaHasAllFiltersNullTest() {
        var achievementCriteria = new AchievementCriteria();
        assertThat(achievementCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void achievementCriteriaFluentMethodsCreatesFiltersTest() {
        var achievementCriteria = new AchievementCriteria();

        setAllFilters(achievementCriteria);

        assertThat(achievementCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void achievementCriteriaCopyCreatesNullFilterTest() {
        var achievementCriteria = new AchievementCriteria();
        var copy = achievementCriteria.copy();

        assertThat(achievementCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(achievementCriteria)
        );
    }

    @Test
    void achievementCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var achievementCriteria = new AchievementCriteria();
        setAllFilters(achievementCriteria);

        var copy = achievementCriteria.copy();

        assertThat(achievementCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(achievementCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var achievementCriteria = new AchievementCriteria();

        assertThat(achievementCriteria).hasToString("AchievementCriteria{}");
    }

    private static void setAllFilters(AchievementCriteria achievementCriteria) {
        achievementCriteria.id();
        achievementCriteria.title();
        achievementCriteria.achievedDate();
        achievementCriteria.tournamentId();
        achievementCriteria.gameId();
        achievementCriteria.playerId();
        achievementCriteria.teamId();
        achievementCriteria.distinct();
    }

    private static Condition<AchievementCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getTitle()) &&
                condition.apply(criteria.getAchievedDate()) &&
                condition.apply(criteria.getTournamentId()) &&
                condition.apply(criteria.getGameId()) &&
                condition.apply(criteria.getPlayerId()) &&
                condition.apply(criteria.getTeamId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<AchievementCriteria> copyFiltersAre(AchievementCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getTitle(), copy.getTitle()) &&
                condition.apply(criteria.getAchievedDate(), copy.getAchievedDate()) &&
                condition.apply(criteria.getTournamentId(), copy.getTournamentId()) &&
                condition.apply(criteria.getGameId(), copy.getGameId()) &&
                condition.apply(criteria.getPlayerId(), copy.getPlayerId()) &&
                condition.apply(criteria.getTeamId(), copy.getTeamId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
