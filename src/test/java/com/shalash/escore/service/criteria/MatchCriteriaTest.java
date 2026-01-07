package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class MatchCriteriaTest {

    @Test
    void newMatchCriteriaHasAllFiltersNullTest() {
        var matchCriteria = new MatchCriteria();
        assertThat(matchCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void matchCriteriaFluentMethodsCreatesFiltersTest() {
        var matchCriteria = new MatchCriteria();

        setAllFilters(matchCriteria);

        assertThat(matchCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void matchCriteriaCopyCreatesNullFilterTest() {
        var matchCriteria = new MatchCriteria();
        var copy = matchCriteria.copy();

        assertThat(matchCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(matchCriteria)
        );
    }

    @Test
    void matchCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var matchCriteria = new MatchCriteria();
        setAllFilters(matchCriteria);

        var copy = matchCriteria.copy();

        assertThat(matchCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(matchCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var matchCriteria = new MatchCriteria();

        assertThat(matchCriteria).hasToString("MatchCriteria{}");
    }

    private static void setAllFilters(MatchCriteria matchCriteria) {
        matchCriteria.id();
        matchCriteria.matchDate();
        matchCriteria.matchTime();
        matchCriteria.status();
        matchCriteria.matchType();
        matchCriteria.seriesFormat();
        matchCriteria.venueType();
        matchCriteria.player1Score();
        matchCriteria.player2Score();
        matchCriteria.venue();
        matchCriteria.streamUrl();
        matchCriteria.vodUrl();
        matchCriteria.stage();
        matchCriteria.tournamentId();
        matchCriteria.winningTeamId();
        matchCriteria.teamId();
        matchCriteria.distinct();
    }

    private static Condition<MatchCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getMatchDate()) &&
                condition.apply(criteria.getMatchTime()) &&
                condition.apply(criteria.getStatus()) &&
                condition.apply(criteria.getMatchType()) &&
                condition.apply(criteria.getSeriesFormat()) &&
                condition.apply(criteria.getVenueType()) &&
                condition.apply(criteria.getPlayer1Score()) &&
                condition.apply(criteria.getPlayer2Score()) &&
                condition.apply(criteria.getVenue()) &&
                condition.apply(criteria.getStreamUrl()) &&
                condition.apply(criteria.getVodUrl()) &&
                condition.apply(criteria.getStage()) &&
                condition.apply(criteria.getTournamentId()) &&
                condition.apply(criteria.getWinningTeamId()) &&
                condition.apply(criteria.getTeamId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<MatchCriteria> copyFiltersAre(MatchCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getMatchDate(), copy.getMatchDate()) &&
                condition.apply(criteria.getMatchTime(), copy.getMatchTime()) &&
                condition.apply(criteria.getStatus(), copy.getStatus()) &&
                condition.apply(criteria.getMatchType(), copy.getMatchType()) &&
                condition.apply(criteria.getSeriesFormat(), copy.getSeriesFormat()) &&
                condition.apply(criteria.getVenueType(), copy.getVenueType()) &&
                condition.apply(criteria.getPlayer1Score(), copy.getPlayer1Score()) &&
                condition.apply(criteria.getPlayer2Score(), copy.getPlayer2Score()) &&
                condition.apply(criteria.getVenue(), copy.getVenue()) &&
                condition.apply(criteria.getStreamUrl(), copy.getStreamUrl()) &&
                condition.apply(criteria.getVodUrl(), copy.getVodUrl()) &&
                condition.apply(criteria.getStage(), copy.getStage()) &&
                condition.apply(criteria.getTournamentId(), copy.getTournamentId()) &&
                condition.apply(criteria.getWinningTeamId(), copy.getWinningTeamId()) &&
                condition.apply(criteria.getTeamId(), copy.getTeamId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
