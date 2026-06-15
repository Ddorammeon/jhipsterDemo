package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class AssetServiceRecordCriteriaTest {

    @Test
    void newAssetServiceRecordCriteriaHasAllFiltersNullTest() {
        var assetServiceRecordCriteria = new AssetServiceRecordCriteria();
        assertThat(assetServiceRecordCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void assetServiceRecordCriteriaFluentMethodsCreatesFiltersTest() {
        var assetServiceRecordCriteria = new AssetServiceRecordCriteria();

        setAllFilters(assetServiceRecordCriteria);

        assertThat(assetServiceRecordCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void assetServiceRecordCriteriaCopyCreatesNullFilterTest() {
        var assetServiceRecordCriteria = new AssetServiceRecordCriteria();
        var copy = assetServiceRecordCriteria.copy();

        assertThat(assetServiceRecordCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(assetServiceRecordCriteria)
        );
    }

    @Test
    void assetServiceRecordCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var assetServiceRecordCriteria = new AssetServiceRecordCriteria();
        setAllFilters(assetServiceRecordCriteria);

        var copy = assetServiceRecordCriteria.copy();

        assertThat(assetServiceRecordCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(assetServiceRecordCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var assetServiceRecordCriteria = new AssetServiceRecordCriteria();

        assertThat(assetServiceRecordCriteria).hasToString("AssetServiceRecordCriteria{}");
    }

    private static void setAllFilters(AssetServiceRecordCriteria assetServiceRecordCriteria) {
        assetServiceRecordCriteria.id();
        assetServiceRecordCriteria.serviceDate();
        assetServiceRecordCriteria.type();
        assetServiceRecordCriteria.cost();
        assetServiceRecordCriteria.nextServiceDate();
        assetServiceRecordCriteria.warrantyClaim();
        assetServiceRecordCriteria.assetId();
        assetServiceRecordCriteria.performedById();
        assetServiceRecordCriteria.distinct();
    }

    private static Condition<AssetServiceRecordCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getServiceDate()) &&
                condition.apply(criteria.getType()) &&
                condition.apply(criteria.getCost()) &&
                condition.apply(criteria.getNextServiceDate()) &&
                condition.apply(criteria.getWarrantyClaim()) &&
                condition.apply(criteria.getAssetId()) &&
                condition.apply(criteria.getPerformedById()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<AssetServiceRecordCriteria> copyFiltersAre(
        AssetServiceRecordCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getServiceDate(), copy.getServiceDate()) &&
                condition.apply(criteria.getType(), copy.getType()) &&
                condition.apply(criteria.getCost(), copy.getCost()) &&
                condition.apply(criteria.getNextServiceDate(), copy.getNextServiceDate()) &&
                condition.apply(criteria.getWarrantyClaim(), copy.getWarrantyClaim()) &&
                condition.apply(criteria.getAssetId(), copy.getAssetId()) &&
                condition.apply(criteria.getPerformedById(), copy.getPerformedById()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
