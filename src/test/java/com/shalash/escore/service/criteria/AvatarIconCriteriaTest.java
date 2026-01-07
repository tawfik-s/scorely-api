package com.shalash.escore.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class AvatarIconCriteriaTest {

    @Test
    void newAvatarIconCriteriaHasAllFiltersNullTest() {
        var avatarIconCriteria = new AvatarIconCriteria();
        assertThat(avatarIconCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void avatarIconCriteriaFluentMethodsCreatesFiltersTest() {
        var avatarIconCriteria = new AvatarIconCriteria();

        setAllFilters(avatarIconCriteria);

        assertThat(avatarIconCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void avatarIconCriteriaCopyCreatesNullFilterTest() {
        var avatarIconCriteria = new AvatarIconCriteria();
        var copy = avatarIconCriteria.copy();

        assertThat(avatarIconCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(avatarIconCriteria)
        );
    }

    @Test
    void avatarIconCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var avatarIconCriteria = new AvatarIconCriteria();
        setAllFilters(avatarIconCriteria);

        var copy = avatarIconCriteria.copy();

        assertThat(avatarIconCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(avatarIconCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var avatarIconCriteria = new AvatarIconCriteria();

        assertThat(avatarIconCriteria).hasToString("AvatarIconCriteria{}");
    }

    private static void setAllFilters(AvatarIconCriteria avatarIconCriteria) {
        avatarIconCriteria.id();
        avatarIconCriteria.name();
        avatarIconCriteria.icon();
        avatarIconCriteria.distinct();
    }

    private static Condition<AvatarIconCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getIcon()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<AvatarIconCriteria> copyFiltersAre(AvatarIconCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getIcon(), copy.getIcon()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
