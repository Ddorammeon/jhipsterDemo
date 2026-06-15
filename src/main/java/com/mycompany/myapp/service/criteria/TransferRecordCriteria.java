package com.mycompany.myapp.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.mycompany.myapp.domain.TransferRecord} entity. This class is used
 * in {@link com.mycompany.myapp.web.rest.TransferRecordResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /transfer-records?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TransferRecordCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private LocalDateFilter transferDate;

    private LongFilter assetId;

    private LongFilter fromDepartmentId;

    private LongFilter toDepartmentId;

    private LongFilter handledById;

    private Boolean distinct;

    public TransferRecordCriteria() {}

    public TransferRecordCriteria(TransferRecordCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.transferDate = other.optionalTransferDate().map(LocalDateFilter::copy).orElse(null);
        this.assetId = other.optionalAssetId().map(LongFilter::copy).orElse(null);
        this.fromDepartmentId = other.optionalFromDepartmentId().map(LongFilter::copy).orElse(null);
        this.toDepartmentId = other.optionalToDepartmentId().map(LongFilter::copy).orElse(null);
        this.handledById = other.optionalHandledById().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public TransferRecordCriteria copy() {
        return new TransferRecordCriteria(this);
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

    public LocalDateFilter getTransferDate() {
        return transferDate;
    }

    public Optional<LocalDateFilter> optionalTransferDate() {
        return Optional.ofNullable(transferDate);
    }

    public LocalDateFilter transferDate() {
        if (transferDate == null) {
            setTransferDate(new LocalDateFilter());
        }
        return transferDate;
    }

    public void setTransferDate(LocalDateFilter transferDate) {
        this.transferDate = transferDate;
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

    public LongFilter getFromDepartmentId() {
        return fromDepartmentId;
    }

    public Optional<LongFilter> optionalFromDepartmentId() {
        return Optional.ofNullable(fromDepartmentId);
    }

    public LongFilter fromDepartmentId() {
        if (fromDepartmentId == null) {
            setFromDepartmentId(new LongFilter());
        }
        return fromDepartmentId;
    }

    public void setFromDepartmentId(LongFilter fromDepartmentId) {
        this.fromDepartmentId = fromDepartmentId;
    }

    public LongFilter getToDepartmentId() {
        return toDepartmentId;
    }

    public Optional<LongFilter> optionalToDepartmentId() {
        return Optional.ofNullable(toDepartmentId);
    }

    public LongFilter toDepartmentId() {
        if (toDepartmentId == null) {
            setToDepartmentId(new LongFilter());
        }
        return toDepartmentId;
    }

    public void setToDepartmentId(LongFilter toDepartmentId) {
        this.toDepartmentId = toDepartmentId;
    }

    public LongFilter getHandledById() {
        return handledById;
    }

    public Optional<LongFilter> optionalHandledById() {
        return Optional.ofNullable(handledById);
    }

    public LongFilter handledById() {
        if (handledById == null) {
            setHandledById(new LongFilter());
        }
        return handledById;
    }

    public void setHandledById(LongFilter handledById) {
        this.handledById = handledById;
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
        final TransferRecordCriteria that = (TransferRecordCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(transferDate, that.transferDate) &&
            Objects.equals(assetId, that.assetId) &&
            Objects.equals(fromDepartmentId, that.fromDepartmentId) &&
            Objects.equals(toDepartmentId, that.toDepartmentId) &&
            Objects.equals(handledById, that.handledById) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, transferDate, assetId, fromDepartmentId, toDepartmentId, handledById, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TransferRecordCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalTransferDate().map(f -> "transferDate=" + f + ", ").orElse("") +
            optionalAssetId().map(f -> "assetId=" + f + ", ").orElse("") +
            optionalFromDepartmentId().map(f -> "fromDepartmentId=" + f + ", ").orElse("") +
            optionalToDepartmentId().map(f -> "toDepartmentId=" + f + ", ").orElse("") +
            optionalHandledById().map(f -> "handledById=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
