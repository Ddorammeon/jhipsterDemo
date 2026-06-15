package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class InventoryCheckCriteriaTest {

    @Test
    void newInventoryCheckCriteriaHasAllFiltersNullTest() {
        var inventoryCheckCriteria = new InventoryCheckCriteria();
        assertThat(inventoryCheckCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void inventoryCheckCriteriaFluentMethodsCreatesFiltersTest() {
        var inventoryCheckCriteria = new InventoryCheckCriteria();

        setAllFilters(inventoryCheckCriteria);

        assertThat(inventoryCheckCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void inventoryCheckCriteriaCopyCreatesNullFilterTest() {
        var inventoryCheckCriteria = new InventoryCheckCriteria();
        var copy = inventoryCheckCriteria.copy();

        assertThat(inventoryCheckCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(inventoryCheckCriteria)
        );
    }

    @Test
    void inventoryCheckCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var inventoryCheckCriteria = new InventoryCheckCriteria();
        setAllFilters(inventoryCheckCriteria);

        var copy = inventoryCheckCriteria.copy();

        assertThat(inventoryCheckCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(inventoryCheckCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var inventoryCheckCriteria = new InventoryCheckCriteria();

        assertThat(inventoryCheckCriteria).hasToString("InventoryCheckCriteria{}");
    }

    private static void setAllFilters(InventoryCheckCriteria inventoryCheckCriteria) {
        inventoryCheckCriteria.id();
        inventoryCheckCriteria.checkDate();
        inventoryCheckCriteria.result();
        inventoryCheckCriteria.assetId();
        inventoryCheckCriteria.departmentId();
        inventoryCheckCriteria.checkedById();
        inventoryCheckCriteria.distinct();
    }

    private static Condition<InventoryCheckCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getCheckDate()) &&
                condition.apply(criteria.getResult()) &&
                condition.apply(criteria.getAssetId()) &&
                condition.apply(criteria.getDepartmentId()) &&
                condition.apply(criteria.getCheckedById()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<InventoryCheckCriteria> copyFiltersAre(
        InventoryCheckCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getCheckDate(), copy.getCheckDate()) &&
                condition.apply(criteria.getResult(), copy.getResult()) &&
                condition.apply(criteria.getAssetId(), copy.getAssetId()) &&
                condition.apply(criteria.getDepartmentId(), copy.getDepartmentId()) &&
                condition.apply(criteria.getCheckedById(), copy.getCheckedById()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
