package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class TeamCriteriaTest {

    @Test
    void newTeamCriteriaHasAllFiltersNullTest() {
        var teamCriteria = new TeamCriteria();
        assertThat(teamCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void teamCriteriaFluentMethodsCreatesFiltersTest() {
        var teamCriteria = new TeamCriteria();

        setAllFilters(teamCriteria);

        assertThat(teamCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void teamCriteriaCopyCreatesNullFilterTest() {
        var teamCriteria = new TeamCriteria();
        var copy = teamCriteria.copy();

        assertThat(teamCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(teamCriteria)
        );
    }

    @Test
    void teamCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var teamCriteria = new TeamCriteria();
        setAllFilters(teamCriteria);

        var copy = teamCriteria.copy();

        assertThat(teamCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(teamCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var teamCriteria = new TeamCriteria();

        assertThat(teamCriteria).hasToString("TeamCriteria{}");
    }

    private static void setAllFilters(TeamCriteria teamCriteria) {
        teamCriteria.id();
        teamCriteria.name();
        teamCriteria.region();
        teamCriteria.logo();
        teamCriteria.logoDark();
        teamCriteria.foundedDate();
        teamCriteria.worldRanking();
        teamCriteria.numberOfAchievements();
        teamCriteria.achievementsId();
        teamCriteria.captainId();
        teamCriteria.countryId();
        teamCriteria.tournamentId();
        teamCriteria.gameId();
        teamCriteria.socialLinksId();
        teamCriteria.matchId();
        teamCriteria.playerId();
        teamCriteria.newsId();
        teamCriteria.distinct();
    }

    private static Condition<TeamCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getRegion()) &&
                condition.apply(criteria.getLogo()) &&
                condition.apply(criteria.getLogoDark()) &&
                condition.apply(criteria.getFoundedDate()) &&
                condition.apply(criteria.getWorldRanking()) &&
                condition.apply(criteria.getNumberOfAchievements()) &&
                condition.apply(criteria.getAchievementsId()) &&
                condition.apply(criteria.getCaptainId()) &&
                condition.apply(criteria.getCountryId()) &&
                condition.apply(criteria.getTournamentId()) &&
                condition.apply(criteria.getGameId()) &&
                condition.apply(criteria.getSocialLinksId()) &&
                condition.apply(criteria.getMatchId()) &&
                condition.apply(criteria.getPlayerId()) &&
                condition.apply(criteria.getNewsId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<TeamCriteria> copyFiltersAre(TeamCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getRegion(), copy.getRegion()) &&
                condition.apply(criteria.getLogo(), copy.getLogo()) &&
                condition.apply(criteria.getLogoDark(), copy.getLogoDark()) &&
                condition.apply(criteria.getFoundedDate(), copy.getFoundedDate()) &&
                condition.apply(criteria.getWorldRanking(), copy.getWorldRanking()) &&
                condition.apply(criteria.getNumberOfAchievements(), copy.getNumberOfAchievements()) &&
                condition.apply(criteria.getAchievementsId(), copy.getAchievementsId()) &&
                condition.apply(criteria.getCaptainId(), copy.getCaptainId()) &&
                condition.apply(criteria.getCountryId(), copy.getCountryId()) &&
                condition.apply(criteria.getTournamentId(), copy.getTournamentId()) &&
                condition.apply(criteria.getGameId(), copy.getGameId()) &&
                condition.apply(criteria.getSocialLinksId(), copy.getSocialLinksId()) &&
                condition.apply(criteria.getMatchId(), copy.getMatchId()) &&
                condition.apply(criteria.getPlayerId(), copy.getPlayerId()) &&
                condition.apply(criteria.getNewsId(), copy.getNewsId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
