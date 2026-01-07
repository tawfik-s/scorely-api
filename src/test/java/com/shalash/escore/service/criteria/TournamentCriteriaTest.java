package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class TournamentCriteriaTest {

    @Test
    void newTournamentCriteriaHasAllFiltersNullTest() {
        var tournamentCriteria = new TournamentCriteria();
        assertThat(tournamentCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void tournamentCriteriaFluentMethodsCreatesFiltersTest() {
        var tournamentCriteria = new TournamentCriteria();

        setAllFilters(tournamentCriteria);

        assertThat(tournamentCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void tournamentCriteriaCopyCreatesNullFilterTest() {
        var tournamentCriteria = new TournamentCriteria();
        var copy = tournamentCriteria.copy();

        assertThat(tournamentCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(tournamentCriteria)
        );
    }

    @Test
    void tournamentCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var tournamentCriteria = new TournamentCriteria();
        setAllFilters(tournamentCriteria);

        var copy = tournamentCriteria.copy();

        assertThat(tournamentCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(tournamentCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var tournamentCriteria = new TournamentCriteria();

        assertThat(tournamentCriteria).hasToString("TournamentCriteria{}");
    }

    private static void setAllFilters(TournamentCriteria tournamentCriteria) {
        tournamentCriteria.id();
        tournamentCriteria.name();
        tournamentCriteria.organizer();
        tournamentCriteria.startDate();
        tournamentCriteria.endDate();
        tournamentCriteria.venue();
        tournamentCriteria.prizePool();
        tournamentCriteria.status();
        tournamentCriteria.logo();
        tournamentCriteria.logoDark();
        tournamentCriteria.winningPoints();
        tournamentCriteria.losingPoints();
        tournamentCriteria.drawPoints();
        tournamentCriteria.countryId();
        tournamentCriteria.gameId();
        tournamentCriteria.socialLinksId();
        tournamentCriteria.teamId();
        tournamentCriteria.playerId();
        tournamentCriteria.newsId();
        tournamentCriteria.distinct();
    }

    private static Condition<TournamentCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getOrganizer()) &&
                condition.apply(criteria.getStartDate()) &&
                condition.apply(criteria.getEndDate()) &&
                condition.apply(criteria.getVenue()) &&
                condition.apply(criteria.getPrizePool()) &&
                condition.apply(criteria.getStatus()) &&
                condition.apply(criteria.getLogo()) &&
                condition.apply(criteria.getLogoDark()) &&
                condition.apply(criteria.getWinningPoints()) &&
                condition.apply(criteria.getLosingPoints()) &&
                condition.apply(criteria.getDrawPoints()) &&
                condition.apply(criteria.getCountryId()) &&
                condition.apply(criteria.getGameId()) &&
                condition.apply(criteria.getSocialLinksId()) &&
                condition.apply(criteria.getTeamId()) &&
                condition.apply(criteria.getPlayerId()) &&
                condition.apply(criteria.getNewsId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<TournamentCriteria> copyFiltersAre(TournamentCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getOrganizer(), copy.getOrganizer()) &&
                condition.apply(criteria.getStartDate(), copy.getStartDate()) &&
                condition.apply(criteria.getEndDate(), copy.getEndDate()) &&
                condition.apply(criteria.getVenue(), copy.getVenue()) &&
                condition.apply(criteria.getPrizePool(), copy.getPrizePool()) &&
                condition.apply(criteria.getStatus(), copy.getStatus()) &&
                condition.apply(criteria.getLogo(), copy.getLogo()) &&
                condition.apply(criteria.getLogoDark(), copy.getLogoDark()) &&
                condition.apply(criteria.getWinningPoints(), copy.getWinningPoints()) &&
                condition.apply(criteria.getLosingPoints(), copy.getLosingPoints()) &&
                condition.apply(criteria.getDrawPoints(), copy.getDrawPoints()) &&
                condition.apply(criteria.getCountryId(), copy.getCountryId()) &&
                condition.apply(criteria.getGameId(), copy.getGameId()) &&
                condition.apply(criteria.getSocialLinksId(), copy.getSocialLinksId()) &&
                condition.apply(criteria.getTeamId(), copy.getTeamId()) &&
                condition.apply(criteria.getPlayerId(), copy.getPlayerId()) &&
                condition.apply(criteria.getNewsId(), copy.getNewsId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
