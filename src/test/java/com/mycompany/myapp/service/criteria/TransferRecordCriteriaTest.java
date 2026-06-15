package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class TransferRecordCriteriaTest {

    @Test
    void newTransferRecordCriteriaHasAllFiltersNullTest() {
        var transferRecordCriteria = new TransferRecordCriteria();
        assertThat(transferRecordCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void transferRecordCriteriaFluentMethodsCreatesFiltersTest() {
        var transferRecordCriteria = new TransferRecordCriteria();

        setAllFilters(transferRecordCriteria);

        assertThat(transferRecordCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void transferRecordCriteriaCopyCreatesNullFilterTest() {
        var transferRecordCriteria = new TransferRecordCriteria();
        var copy = transferRecordCriteria.copy();

        assertThat(transferRecordCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(transferRecordCriteria)
        );
    }

    @Test
    void transferRecordCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var transferRecordCriteria = new TransferRecordCriteria();
        setAllFilters(transferRecordCriteria);

        var copy = transferRecordCriteria.copy();

        assertThat(transferRecordCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(transferRecordCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var transferRecordCriteria = new TransferRecordCriteria();

        assertThat(transferRecordCriteria).hasToString("TransferRecordCriteria{}");
    }

    private static void setAllFilters(TransferRecordCriteria transferRecordCriteria) {
        transferRecordCriteria.id();
        transferRecordCriteria.transferDate();
        transferRecordCriteria.assetId();
        transferRecordCriteria.fromDepartmentId();
        transferRecordCriteria.toDepartmentId();
        transferRecordCriteria.handledById();
        transferRecordCriteria.distinct();
    }

    private static Condition<TransferRecordCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getTransferDate()) &&
                condition.apply(criteria.getAssetId()) &&
                condition.apply(criteria.getFromDepartmentId()) &&
                condition.apply(criteria.getToDepartmentId()) &&
                condition.apply(criteria.getHandledById()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<TransferRecordCriteria> copyFiltersAre(
        TransferRecordCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getTransferDate(), copy.getTransferDate()) &&
                condition.apply(criteria.getAssetId(), copy.getAssetId()) &&
                condition.apply(criteria.getFromDepartmentId(), copy.getFromDepartmentId()) &&
                condition.apply(criteria.getToDepartmentId(), copy.getToDepartmentId()) &&
                condition.apply(criteria.getHandledById(), copy.getHandledById()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
