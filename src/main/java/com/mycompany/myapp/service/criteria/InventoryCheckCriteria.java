package com.mycompany.myapp.service.criteria;

import com.mycompany.myapp.domain.enumeration.InventoryResult;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.mycompany.myapp.domain.InventoryCheck} entity. This class is used
 * in {@link com.mycompany.myapp.web.rest.InventoryCheckResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /inventory-checks?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class InventoryCheckCriteria implements Serializable, Criteria {

    /**
     * Class for filtering InventoryResult
     */
    public static class InventoryResultFilter extends Filter<InventoryResult> {

        public InventoryResultFilter() {}

        public InventoryResultFilter(InventoryResultFilter filter) {
            super(filter);
        }

        @Override
        public InventoryResultFilter copy() {
            return new InventoryResultFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private LocalDateFilter checkDate;

    private InventoryResultFilter result;

    private LongFilter assetId;

    private LongFilter departmentId;

    private LongFilter checkedById;

    private Boolean distinct;

    public InventoryCheckCriteria() {}

    public InventoryCheckCriteria(InventoryCheckCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.checkDate = other.optionalCheckDate().map(LocalDateFilter::copy).orElse(null);
        this.result = other.optionalResult().map(InventoryResultFilter::copy).orElse(null);
        this.assetId = other.optionalAssetId().map(LongFilter::copy).orElse(null);
        this.departmentId = other.optionalDepartmentId().map(LongFilter::copy).orElse(null);
        this.checkedById = other.optionalCheckedById().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public InventoryCheckCriteria copy() {
        return new InventoryCheckCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public LocalDateFilter getCheckDate() {
        return checkDate;
    }

    public Optional<LocalDateFilter> optionalCheckDate() {
        return Optional.ofNullable(checkDate);
    }

    public LocalDateFilter checkDate() {
        if (checkDate == null) {
            setCheckDate(new LocalDateFilter());
        }
        return checkDate;
    }

    public void setCheckDate(LocalDateFilter checkDate) {
        this.checkDate = checkDate;
    }

    public InventoryResultFilter getResult() {
        return result;
    }

    public Optional<InventoryResultFilter> optionalResult() {
        return Optional.ofNullable(result);
    }

    public InventoryResultFilter result() {
        if (result == null) {
            setResult(new InventoryResultFilter());
        }
        return result;
    }

    public void setResult(InventoryResultFilter result) {
        this.result = result;
    }

    public LongFilter getAssetId() {
        return assetId;
    }

    public Optional<LongFilter> optionalAssetId() {
        return Optional.ofNullable(assetId);
    }

    public LongFilter assetId() {
        if (assetId == null) {
            setAssetId(new LongFilter());
        }
        return assetId;
    }

    public void setAssetId(LongFilter assetId) {
        this.assetId = assetId;
    }

    public LongFilter getDepartmentId() {
        return departmentId;
    }

    public Optional<LongFilter> optionalDepartmentId() {
        return Optional.ofNullable(departmentId);
    }

    public LongFilter departmentId() {
        if (departmentId == null) {
            setDepartmentId(new LongFilter());
        }
        return departmentId;
    }

    public void setDepartmentId(LongFilter departmentId) {
        this.departmentId = departmentId;
    }

    public LongFilter getCheckedById() {
        return checkedById;
    }

    public Optional<LongFilter> optionalCheckedById() {
        return Optional.ofNullable(checkedById);
    }

    public LongFilter checkedById() {
        if (checkedById == null) {
            setCheckedById(new LongFilter());
        }
        return checkedById;
    }

    public void setCheckedById(LongFilter checkedById) {
        this.checkedById = checkedById;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final InventoryCheckCriteria that = (InventoryCheckCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(checkDate, that.checkDate) &&
            Objects.equals(result, that.result) &&
            Objects.equals(assetId, that.assetId) &&
            Objects.equals(departmentId, that.departmentId) &&
            Objects.equals(checkedById, that.checkedById) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, checkDate, result, assetId, departmentId, checkedById, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "InventoryCheckCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalCheckDate().map(f -> "checkDate=" + f + ", ").orElse("") +
            optionalResult().map(f -> "result=" + f + ", ").orElse("") +
            optionalAssetId().map(f -> "assetId=" + f + ", ").orElse("") +
            optionalDepartmentId().map(f -> "departmentId=" + f + ", ").orElse("") +
            optionalCheckedById().map(f -> "checkedById=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
