package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class SocialLinkCriteriaTest {

    @Test
    void newSocialLinkCriteriaHasAllFiltersNullTest() {
        var socialLinkCriteria = new SocialLinkCriteria();
        assertThat(socialLinkCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void socialLinkCriteriaFluentMethodsCreatesFiltersTest() {
        var socialLinkCriteria = new SocialLinkCriteria();

        setAllFilters(socialLinkCriteria);

        assertThat(socialLinkCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void socialLinkCriteriaCopyCreatesNullFilterTest() {
        var socialLinkCriteria = new SocialLinkCriteria();
        var copy = socialLinkCriteria.copy();

        assertThat(socialLinkCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(socialLinkCriteria)
        );
    }

    @Test
    void socialLinkCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var socialLinkCriteria = new SocialLinkCriteria();
        setAllFilters(socialLinkCriteria);

        var copy = socialLinkCriteria.copy();

        assertThat(socialLinkCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(socialLinkCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var socialLinkCriteria = new SocialLinkCriteria();

        assertThat(socialLinkCriteria).hasToString("SocialLinkCriteria{}");
    }

    private static void setAllFilters(SocialLinkCriteria socialLinkCriteria) {
        socialLinkCriteria.id();
        socialLinkCriteria.name();
        socialLinkCriteria.icon();
        socialLinkCriteria.url();
        socialLinkCriteria.playerId();
        socialLinkCriteria.teamId();
        socialLinkCriteria.tournamentId();
        socialLinkCriteria.distinct();
    }

    private static Condition<SocialLinkCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getIcon()) &&
                condition.apply(criteria.getUrl()) &&
                condition.apply(criteria.getPlayerId()) &&
                condition.apply(criteria.getTeamId()) &&
                condition.apply(criteria.getTournamentId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<SocialLinkCriteria> copyFiltersAre(SocialLinkCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getIcon(), copy.getIcon()) &&
                condition.apply(criteria.getUrl(), copy.getUrl()) &&
                condition.apply(criteria.getPlayerId(), copy.getPlayerId()) &&
                condition.apply(criteria.getTeamId(), copy.getTeamId()) &&
                condition.apply(criteria.getTournamentId(), copy.getTournamentId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
