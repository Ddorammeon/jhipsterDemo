package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class CountryOfOriginCriteriaTest {

    @Test
    void newCountryOfOriginCriteriaHasAllFiltersNullTest() {
        var countryOfOriginCriteria = new CountryOfOriginCriteria();
        assertThat(countryOfOriginCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void countryOfOriginCriteriaFluentMethodsCreatesFiltersTest() {
        var countryOfOriginCriteria = new CountryOfOriginCriteria();

        setAllFilters(countryOfOriginCriteria);

        assertThat(countryOfOriginCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void countryOfOriginCriteriaCopyCreatesNullFilterTest() {
        var countryOfOriginCriteria = new CountryOfOriginCriteria();
        var copy = countryOfOriginCriteria.copy();

        assertThat(countryOfOriginCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(countryOfOriginCriteria)
        );
    }

    @Test
    void countryOfOriginCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var countryOfOriginCriteria = new CountryOfOriginCriteria();
        setAllFilters(countryOfOriginCriteria);

        var copy = countryOfOriginCriteria.copy();

        assertThat(countryOfOriginCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(countryOfOriginCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var countryOfOriginCriteria = new CountryOfOriginCriteria();

        assertThat(countryOfOriginCriteria).hasToString("CountryOfOriginCriteria{}");
    }

    private static void setAllFilters(CountryOfOriginCriteria countryOfOriginCriteria) {
        countryOfOriginCriteria.id();
        countryOfOriginCriteria.code();
        countryOfOriginCriteria.name();
        countryOfOriginCriteria.distinct();
    }

    private static Condition<CountryOfOriginCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getCode()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<CountryOfOriginCriteria> copyFiltersAre(
        CountryOfOriginCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getCode(), copy.getCode()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
