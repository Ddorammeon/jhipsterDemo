package com.mycompany.myapp.service.criteria;

import com.mycompany.myapp.domain.enumeration.ServiceRecordType;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.mycompany.myapp.domain.AssetServiceRecord} entity. This class is used
 * in {@link com.mycompany.myapp.web.rest.AssetServiceRecordResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /asset-service-records?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AssetServiceRecordCriteria implements Serializable, Criteria {

    /**
     * Class for filtering ServiceRecordType
     */
    public static class ServiceRecordTypeFilter extends Filter<ServiceRecordType> {

        public ServiceRecordTypeFilter() {}

        public ServiceRecordTypeFilter(ServiceRecordTypeFilter filter) {
            super(filter);
        }

        @Override
        public ServiceRecordTypeFilter copy() {
            return new ServiceRecordTypeFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private LocalDateFilter serviceDate;

    private ServiceRecordTypeFilter type;

    private BigDecimalFilter cost;

    private LocalDateFilter nextServiceDate;

    private BooleanFilter warrantyClaim;

    private LongFilter assetId;

    private LongFilter performedById;

    private Boolean distinct;

    public AssetServiceRecordCriteria() {}

    public AssetServiceRecordCriteria(AssetServiceRecordCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.serviceDate = other.optionalServiceDate().map(LocalDateFilter::copy).orElse(null);
        this.type = other.optionalType().map(ServiceRecordTypeFilter::copy).orElse(null);
        this.cost = other.optionalCost().map(BigDecimalFilter::copy).orElse(null);
        this.nextServiceDate = other.optionalNextServiceDate().map(LocalDateFilter::copy).orElse(null);
        this.warrantyClaim = other.optionalWarrantyClaim().map(BooleanFilter::copy).orElse(null);
        this.assetId = other.optionalAssetId().map(LongFilter::copy).orElse(null);
        this.performedById = other.optionalPerformedById().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public AssetServiceRecordCriteria copy() {
        return new AssetServiceRecordCriteria(this);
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

    public LocalDateFilter getServiceDate() {
        return serviceDate;
    }

    public Optional<LocalDateFilter> optionalServiceDate() {
        return Optional.ofNullable(serviceDate);
    }

    public LocalDateFilter serviceDate() {
        if (serviceDate == null) {
            setServiceDate(new LocalDateFilter());
        }
        return serviceDate;
    }

    public void setServiceDate(LocalDateFilter serviceDate) {
        this.serviceDate = serviceDate;
    }

    public ServiceRecordTypeFilter getType() {
        return type;
    }

    public Optional<ServiceRecordTypeFilter> optionalType() {
        return Optional.ofNullable(type);
    }

    public ServiceRecordTypeFilter type() {
        if (type == null) {
            setType(new ServiceRecordTypeFilter());
        }
        return type;
    }

    public void setType(ServiceRecordTypeFilter type) {
        this.type = type;
    }

    public BigDecimalFilter getCost() {
        return cost;
    }

    public Optional<BigDecimalFilter> optionalCost() {
        return Optional.ofNullable(cost);
    }

    public BigDecimalFilter cost() {
        if (cost == null) {
            setCost(new BigDecimalFilter());
        }
        return cost;
    }

    public void setCost(BigDecimalFilter cost) {
        this.cost = cost;
    }

    public LocalDateFilter getNextServiceDate() {
        return nextServiceDate;
    }

    public Optional<LocalDateFilter> optionalNextServiceDate() {
        return Optional.ofNullable(nextServiceDate);
    }

    public LocalDateFilter nextServiceDate() {
        if (nextServiceDate == null) {
            setNextServiceDate(new LocalDateFilter());
        }
        return nextServiceDate;
    }

    public void setNextServiceDate(LocalDateFilter nextServiceDate) {
        this.nextServiceDate = nextServiceDate;
    }

    public BooleanFilter getWarrantyClaim() {
        return warrantyClaim;
    }

    public Optional<BooleanFilter> optionalWarrantyClaim() {
        return Optional.ofNullable(warrantyClaim);
    }

    public BooleanFilter warrantyClaim() {
        if (warrantyClaim == null) {
            setWarrantyClaim(new BooleanFilter());
        }
        return warrantyClaim;
    }

    public void setWarrantyClaim(BooleanFilter warrantyClaim) {
        this.warrantyClaim = warrantyClaim;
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

    public LongFilter getPerformedById() {
        return performedById;
    }

    public Optional<LongFilter> optionalPerformedById() {
        return Optional.ofNullable(performedById);
    }

    public LongFilter performedById() {
        if (performedById == null) {
            setPerformedById(new LongFilter());
        }
        return performedById;
    }

    public void setPerformedById(LongFilter performedById) {
        this.performedById = performedById;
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
        final AssetServiceRecordCriteria that = (AssetServiceRecordCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(serviceDate, that.serviceDate) &&
            Objects.equals(type, that.type) &&
            Objects.equals(cost, that.cost) &&
            Objects.equals(nextServiceDate, that.nextServiceDate) &&
            Objects.equals(warrantyClaim, that.warrantyClaim) &&
            Objects.equals(assetId, that.assetId) &&
            Objects.equals(performedById, that.performedById) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, serviceDate, type, cost, nextServiceDate, warrantyClaim, assetId, performedById, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AssetServiceRecordCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalServiceDate().map(f -> "serviceDate=" + f + ", ").orElse("") +
            optionalType().map(f -> "type=" + f + ", ").orElse("") +
            optionalCost().map(f -> "cost=" + f + ", ").orElse("") +
            optionalNextServiceDate().map(f -> "nextServiceDate=" + f + ", ").orElse("") +
            optionalWarrantyClaim().map(f -> "warrantyClaim=" + f + ", ").orElse("") +
            optionalAssetId().map(f -> "assetId=" + f + ", ").orElse("") +
            optionalPerformedById().map(f -> "performedById=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
