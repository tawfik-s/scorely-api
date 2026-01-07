package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class NewsCriteriaTest {

    @Test
    void newNewsCriteriaHasAllFiltersNullTest() {
        var newsCriteria = new NewsCriteria();
        assertThat(newsCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void newsCriteriaFluentMethodsCreatesFiltersTest() {
        var newsCriteria = new NewsCriteria();

        setAllFilters(newsCriteria);

        assertThat(newsCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void newsCriteriaCopyCreatesNullFilterTest() {
        var newsCriteria = new NewsCriteria();
        var copy = newsCriteria.copy();

        assertThat(newsCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(newsCriteria)
        );
    }

    @Test
    void newsCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var newsCriteria = new NewsCriteria();
        setAllFilters(newsCriteria);

        var copy = newsCriteria.copy();

        assertThat(newsCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(newsCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var newsCriteria = new NewsCriteria();

        assertThat(newsCriteria).hasToString("NewsCriteria{}");
    }

    private static void setAllFilters(NewsCriteria newsCriteria) {
        newsCriteria.id();
        newsCriteria.title();
        newsCriteria.summary();
        newsCriteria.videoUrl();
        newsCriteria.publishDate();
        newsCriteria.authorName();
        newsCriteria.authorPicture();
        newsCriteria.authorProfile();
        newsCriteria.externalUrl();
        newsCriteria.status();
        newsCriteria.newsType();
        newsCriteria.gameId();
        newsCriteria.teamId();
        newsCriteria.tournamentId();
        newsCriteria.playerId();
        newsCriteria.transferId();
        newsCriteria.distinct();
    }

    private static Condition<NewsCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getTitle()) &&
                condition.apply(criteria.getSummary()) &&
                condition.apply(criteria.getVideoUrl()) &&
                condition.apply(criteria.getPublishDate()) &&
                condition.apply(criteria.getAuthorName()) &&
                condition.apply(criteria.getAuthorPicture()) &&
                condition.apply(criteria.getAuthorProfile()) &&
                condition.apply(criteria.getExternalUrl()) &&
                condition.apply(criteria.getStatus()) &&
                condition.apply(criteria.getNewsType()) &&
                condition.apply(criteria.getGameId()) &&
                condition.apply(criteria.getTeamId()) &&
                condition.apply(criteria.getTournamentId()) &&
                condition.apply(criteria.getPlayerId()) &&
                condition.apply(criteria.getTransferId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<NewsCriteria> copyFiltersAre(NewsCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getTitle(), copy.getTitle()) &&
                condition.apply(criteria.getSummary(), copy.getSummary()) &&
                condition.apply(criteria.getVideoUrl(), copy.getVideoUrl()) &&
                condition.apply(criteria.getPublishDate(), copy.getPublishDate()) &&
                condition.apply(criteria.getAuthorName(), copy.getAuthorName()) &&
                condition.apply(criteria.getAuthorPicture(), copy.getAuthorPicture()) &&
                condition.apply(criteria.getAuthorProfile(), copy.getAuthorProfile()) &&
                condition.apply(criteria.getExternalUrl(), copy.getExternalUrl()) &&
                condition.apply(criteria.getStatus(), copy.getStatus()) &&
                condition.apply(criteria.getNewsType(), copy.getNewsType()) &&
                condition.apply(criteria.getGameId(), copy.getGameId()) &&
                condition.apply(criteria.getTeamId(), copy.getTeamId()) &&
                condition.apply(criteria.getTournamentId(), copy.getTournamentId()) &&
                condition.apply(criteria.getPlayerId(), copy.getPlayerId()) &&
                condition.apply(criteria.getTransferId(), copy.getTransferId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
