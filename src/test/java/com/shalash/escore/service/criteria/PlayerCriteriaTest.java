package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class PlayerCriteriaTest {

    @Test
    void newPlayerCriteriaHasAllFiltersNullTest() {
        var playerCriteria = new PlayerCriteria();
        assertThat(playerCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void playerCriteriaFluentMethodsCreatesFiltersTest() {
        var playerCriteria = new PlayerCriteria();

        setAllFilters(playerCriteria);

        assertThat(playerCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void playerCriteriaCopyCreatesNullFilterTest() {
        var playerCriteria = new PlayerCriteria();
        var copy = playerCriteria.copy();

        assertThat(playerCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(playerCriteria)
        );
    }

    @Test
    void playerCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var playerCriteria = new PlayerCriteria();
        setAllFilters(playerCriteria);

        var copy = playerCriteria.copy();

        assertThat(playerCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(playerCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var playerCriteria = new PlayerCriteria();

        assertThat(playerCriteria).hasToString("PlayerCriteria{}");
    }

    private static void setAllFilters(PlayerCriteria playerCriteria) {
        playerCriteria.id();
        playerCriteria.firstName();
        playerCriteria.lastName();
        playerCriteria.birthDate();
        playerCriteria.nationality();
        playerCriteria.photo();
        playerCriteria.photoDark();
        playerCriteria.socialLink();
        playerCriteria.totalEarnings();
        playerCriteria.mainGame();
        playerCriteria.numberOfAchievements();
        playerCriteria.marketValue();
        playerCriteria.worldRanking();
        playerCriteria.achievementsId();
        playerCriteria.countryId();
        playerCriteria.teamId();
        playerCriteria.gameId();
        playerCriteria.tournamentId();
        playerCriteria.socialLinksId();
        playerCriteria.favoriteCharactersId();
        playerCriteria.newsId();
        playerCriteria.lineupId();
        playerCriteria.distinct();
    }

    private static Condition<PlayerCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getFirstName()) &&
                condition.apply(criteria.getLastName()) &&
                condition.apply(criteria.getBirthDate()) &&
                condition.apply(criteria.getNationality()) &&
                condition.apply(criteria.getPhoto()) &&
                condition.apply(criteria.getPhotoDark()) &&
                condition.apply(criteria.getSocialLink()) &&
                condition.apply(criteria.getTotalEarnings()) &&
                condition.apply(criteria.getMainGame()) &&
                condition.apply(criteria.getNumberOfAchievements()) &&
                condition.apply(criteria.getMarketValue()) &&
                condition.apply(criteria.getWorldRanking()) &&
                condition.apply(criteria.getAchievementsId()) &&
                condition.apply(criteria.getCountryId()) &&
                condition.apply(criteria.getTeamId()) &&
                condition.apply(criteria.getGameId()) &&
                condition.apply(criteria.getTournamentId()) &&
                condition.apply(criteria.getSocialLinksId()) &&
                condition.apply(criteria.getFavoriteCharactersId()) &&
                condition.apply(criteria.getNewsId()) &&
                condition.apply(criteria.getLineupId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<PlayerCriteria> copyFiltersAre(PlayerCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getFirstName(), copy.getFirstName()) &&
                condition.apply(criteria.getLastName(), copy.getLastName()) &&
                condition.apply(criteria.getBirthDate(), copy.getBirthDate()) &&
                condition.apply(criteria.getNationality(), copy.getNationality()) &&
                condition.apply(criteria.getPhoto(), copy.getPhoto()) &&
                condition.apply(criteria.getPhotoDark(), copy.getPhotoDark()) &&
                condition.apply(criteria.getSocialLink(), copy.getSocialLink()) &&
                condition.apply(criteria.getTotalEarnings(), copy.getTotalEarnings()) &&
                condition.apply(criteria.getMainGame(), copy.getMainGame()) &&
                condition.apply(criteria.getNumberOfAchievements(), copy.getNumberOfAchievements()) &&
                condition.apply(criteria.getMarketValue(), copy.getMarketValue()) &&
                condition.apply(criteria.getWorldRanking(), copy.getWorldRanking()) &&
                condition.apply(criteria.getAchievementsId(), copy.getAchievementsId()) &&
                condition.apply(criteria.getCountryId(), copy.getCountryId()) &&
                condition.apply(criteria.getTeamId(), copy.getTeamId()) &&
                condition.apply(criteria.getGameId(), copy.getGameId()) &&
                condition.apply(criteria.getTournamentId(), copy.getTournamentId()) &&
                condition.apply(criteria.getSocialLinksId(), copy.getSocialLinksId()) &&
                condition.apply(criteria.getFavoriteCharactersId(), copy.getFavoriteCharactersId()) &&
                condition.apply(criteria.getNewsId(), copy.getNewsId()) &&
                condition.apply(criteria.getLineupId(), copy.getLineupId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
