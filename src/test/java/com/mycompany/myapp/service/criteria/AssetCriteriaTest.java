package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class AssetCriteriaTest {

    @Test
    void newAssetCriteriaHasAllFiltersNullTest() {
        var assetCriteria = new AssetCriteria();
        assertThat(assetCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void assetCriteriaFluentMethodsCreatesFiltersTest() {
        var assetCriteria = new AssetCriteria();

        setAllFilters(assetCriteria);

        assertThat(assetCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void assetCriteriaCopyCreatesNullFilterTest() {
        var assetCriteria = new AssetCriteria();
        var copy = assetCriteria.copy();

        assertThat(assetCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(assetCriteria)
        );
    }

    @Test
    void assetCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var assetCriteria = new AssetCriteria();
        setAllFilters(assetCriteria);

        var copy = assetCriteria.copy();

        assertThat(assetCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(assetCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var assetCriteria = new AssetCriteria();

        assertThat(assetCriteria).hasToString("AssetCriteria{}");
    }

    private static void setAllFilters(AssetCriteria assetCriteria) {
        assetCriteria.id();
        assetCriteria.code();
        assetCriteria.name();
        assetCriteria.serialNumber();
        assetCriteria.model();
        assetCriteria.purchaseDate();
        assetCriteria.warrantyUntil();
        assetCriteria.originalCost();
        assetCriteria.currentValue();
        assetCriteria.status();
        assetCriteria.categoryId();
        assetCriteria.departmentId();
        assetCriteria.locationId();
        assetCriteria.supplierId();
        assetCriteria.manufacturerId();
        assetCriteria.countryOfOriginId();
        assetCriteria.distinct();
    }

    private static Condition<AssetCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getCode()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getSerialNumber()) &&
                condition.apply(criteria.getModel()) &&
                condition.apply(criteria.getPurchaseDate()) &&
                condition.apply(criteria.getWarrantyUntil()) &&
                condition.apply(criteria.getOriginalCost()) &&
                condition.apply(criteria.getCurrentValue()) &&
                condition.apply(criteria.getStatus()) &&
                condition.apply(criteria.getCategoryId()) &&
                condition.apply(criteria.getDepartmentId()) &&
                condition.apply(criteria.getLocationId()) &&
                condition.apply(criteria.getSupplierId()) &&
                condition.apply(criteria.getManufacturerId()) &&
                condition.apply(criteria.getCountryOfOriginId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<AssetCriteria> copyFiltersAre(AssetCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getCode(), copy.getCode()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getSerialNumber(), copy.getSerialNumber()) &&
                condition.apply(criteria.getModel(), copy.getModel()) &&
                condition.apply(criteria.getPurchaseDate(), copy.getPurchaseDate()) &&
                condition.apply(criteria.getWarrantyUntil(), copy.getWarrantyUntil()) &&
                condition.apply(criteria.getOriginalCost(), copy.getOriginalCost()) &&
                condition.apply(criteria.getCurrentValue(), copy.getCurrentValue()) &&
                condition.apply(criteria.getStatus(), copy.getStatus()) &&
                condition.apply(criteria.getCategoryId(), copy.getCategoryId()) &&
                condition.apply(criteria.getDepartmentId(), copy.getDepartmentId()) &&
                condition.apply(criteria.getLocationId(), copy.getLocationId()) &&
                condition.apply(criteria.getSupplierId(), copy.getSupplierId()) &&
                condition.apply(criteria.getManufacturerId(), copy.getManufacturerId()) &&
                condition.apply(criteria.getCountryOfOriginId(), copy.getCountryOfOriginId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
