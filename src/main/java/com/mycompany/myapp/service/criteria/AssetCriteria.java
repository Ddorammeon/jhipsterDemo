package com.mycompany.myapp.service.criteria;

import com.mycompany.myapp.domain.enumeration.AssetStatus;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.mycompany.myapp.domain.Asset} entity. This class is used
 * in {@link com.mycompany.myapp.web.rest.AssetResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /assets?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AssetCriteria implements Serializable, Criteria {

    /**
     * Class for filtering AssetStatus
     */
    public static class AssetStatusFilter extends Filter<AssetStatus> {

        public AssetStatusFilter() {}

        public AssetStatusFilter(AssetStatusFilter filter) {
            super(filter);
        }

        @Override
        public AssetStatusFilter copy() {
            return new AssetStatusFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter code;

    private StringFilter name;

    private StringFilter serialNumber;

    private StringFilter model;

    private LocalDateFilter purchaseDate;

    private LocalDateFilter warrantyUntil;

    private BigDecimalFilter originalCost;

    private BigDecimalFilter currentValue;

    private AssetStatusFilter status;

    private LongFilter categoryId;

    private LongFilter departmentId;

    private LongFilter locationId;

    private LongFilter supplierId;

    private LongFilter manufacturerId;

    private LongFilter countryOfOriginId;

    private Boolean distinct;

    public AssetCriteria() {}

    public AssetCriteria(AssetCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.code = other.optionalCode().map(StringFilter::copy).orElse(null);
        this.name = other.optionalName().map(StringFilter::copy).orElse(null);
        this.serialNumber = other.optionalSerialNumber().map(StringFilter::copy).orElse(null);
        this.model = other.optionalModel().map(StringFilter::copy).orElse(null);
        this.purchaseDate = other.optionalPurchaseDate().map(LocalDateFilter::copy).orElse(null);
        this.warrantyUntil = other.optionalWarrantyUntil().map(LocalDateFilter::copy).orElse(null);
        this.originalCost = other.optionalOriginalCost().map(BigDecimalFilter::copy).orElse(null);
        this.currentValue = other.optionalCurrentValue().map(BigDecimalFilter::copy).orElse(null);
        this.status = other.optionalStatus().map(AssetStatusFilter::copy).orElse(null);
        this.categoryId = other.optionalCategoryId().map(LongFilter::copy).orElse(null);
        this.departmentId = other.optionalDepartmentId().map(LongFilter::copy).orElse(null);
        this.locationId = other.optionalLocationId().map(LongFilter::copy).orElse(null);
        this.supplierId = other.optionalSupplierId().map(LongFilter::copy).orElse(null);
        this.manufacturerId = other.optionalManufacturerId().map(LongFilter::copy).orElse(null);
        this.countryOfOriginId = other.optionalCountryOfOriginId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public AssetCriteria copy() {
        return new AssetCriteria(this);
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

    public StringFilter getCode() {
        return code;
    }

    public Optional<StringFilter> optionalCode() {
        return Optional.ofNullable(code);
    }

    public StringFilter code() {
        if (code == null) {
            setCode(new StringFilter());
        }
        return code;
    }

    public void setCode(StringFilter code) {
        this.code = code;
    }

    public StringFilter getName() {
        return name;
    }

    public Optional<StringFilter> optionalName() {
        return Optional.ofNullable(name);
    }

    public StringFilter name() {
        if (name == null) {
            setName(new StringFilter());
        }
        return name;
    }

    public void setName(StringFilter name) {
        this.name = name;
    }

    public StringFilter getSerialNumber() {
        return serialNumber;
    }

    public Optional<StringFilter> optionalSerialNumber() {
        return Optional.ofNullable(serialNumber);
    }

    public StringFilter serialNumber() {
        if (serialNumber == null) {
            setSerialNumber(new StringFilter());
        }
        return serialNumber;
    }

    public void setSerialNumber(StringFilter serialNumber) {
        this.serialNumber = serialNumber;
    }

    public StringFilter getModel() {
        return model;
    }

    public Optional<StringFilter> optionalModel() {
        return Optional.ofNullable(model);
    }

    public StringFilter model() {
        if (model == null) {
            setModel(new StringFilter());
        }
        return model;
    }

    public void setModel(StringFilter model) {
        this.model = model;
    }

    public LocalDateFilter getPurchaseDate() {
        return purchaseDate;
    }

    public Optional<LocalDateFilter> optionalPurchaseDate() {
        return Optional.ofNullable(purchaseDate);
    }

    public LocalDateFilter purchaseDate() {
        if (purchaseDate == null) {
            setPurchaseDate(new LocalDateFilter());
        }
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDateFilter purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public LocalDateFilter getWarrantyUntil() {
        return warrantyUntil;
    }

    public Optional<LocalDateFilter> optionalWarrantyUntil() {
        return Optional.ofNullable(warrantyUntil);
    }

    public LocalDateFilter warrantyUntil() {
        if (warrantyUntil == null) {
            setWarrantyUntil(new LocalDateFilter());
        }
        return warrantyUntil;
    }

    public void setWarrantyUntil(LocalDateFilter warrantyUntil) {
        this.warrantyUntil = warrantyUntil;
    }

    public BigDecimalFilter getOriginalCost() {
        return originalCost;
    }

    public Optional<BigDecimalFilter> optionalOriginalCost() {
        return Optional.ofNullable(originalCost);
    }

    public BigDecimalFilter originalCost() {
        if (originalCost == null) {
            setOriginalCost(new BigDecimalFilter());
        }
        return originalCost;
    }

    public void setOriginalCost(BigDecimalFilter originalCost) {
        this.originalCost = originalCost;
    }

    public BigDecimalFilter getCurrentValue() {
        return currentValue;
    }

    public Optional<BigDecimalFilter> optionalCurrentValue() {
        return Optional.ofNullable(currentValue);
    }

    public BigDecimalFilter currentValue() {
        if (currentValue == null) {
            setCurrentValue(new BigDecimalFilter());
        }
        return currentValue;
    }

    public void setCurrentValue(BigDecimalFilter currentValue) {
        this.currentValue = currentValue;
    }

    public AssetStatusFilter getStatus() {
        return status;
    }

    public Optional<AssetStatusFilter> optionalStatus() {
        return Optional.ofNullable(status);
    }

    public AssetStatusFilter status() {
        if (status == null) {
            setStatus(new AssetStatusFilter());
        }
        return status;
    }

    public void setStatus(AssetStatusFilter status) {
        this.status = status;
    }

    public LongFilter getCategoryId() {
        return categoryId;
    }

    public Optional<LongFilter> optionalCategoryId() {
        return Optional.ofNullable(categoryId);
    }

    public LongFilter categoryId() {
        if (categoryId == null) {
            setCategoryId(new LongFilter());
        }
        return categoryId;
    }

    public void setCategoryId(LongFilter categoryId) {
        this.categoryId = categoryId;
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

    public LongFilter getLocationId() {
        return locationId;
    }

    public Optional<LongFilter> optionalLocationId() {
        return Optional.ofNullable(locationId);
    }

    public LongFilter locationId() {
        if (locationId == null) {
            setLocationId(new LongFilter());
        }
        return locationId;
    }

    public void setLocationId(LongFilter locationId) {
        this.locationId = locationId;
    }

    public LongFilter getSupplierId() {
        return supplierId;
    }

    public Optional<LongFilter> optionalSupplierId() {
        return Optional.ofNullable(supplierId);
    }

    public LongFilter supplierId() {
        if (supplierId == null) {
            setSupplierId(new LongFilter());
        }
        return supplierId;
    }

    public void setSupplierId(LongFilter supplierId) {
        this.supplierId = supplierId;
    }

    public LongFilter getManufacturerId() {
        return manufacturerId;
    }

    public Optional<LongFilter> optionalManufacturerId() {
        return Optional.ofNullable(manufacturerId);
    }

    public LongFilter manufacturerId() {
        if (manufacturerId == null) {
            setManufacturerId(new LongFilter());
        }
        return manufacturerId;
    }

    public void setManufacturerId(LongFilter manufacturerId) {
        this.manufacturerId = manufacturerId;
    }

    public LongFilter getCountryOfOriginId() {
        return countryOfOriginId;
    }

    public Optional<LongFilter> optionalCountryOfOriginId() {
        return Optional.ofNullable(countryOfOriginId);
    }

    public LongFilter countryOfOriginId() {
        if (countryOfOriginId == null) {
            setCountryOfOriginId(new LongFilter());
        }
        return countryOfOriginId;
    }

    public void setCountryOfOriginId(LongFilter countryOfOriginId) {
        this.countryOfOriginId = countryOfOriginId;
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
        final AssetCriteria that = (AssetCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(code, that.code) &&
            Objects.equals(name, that.name) &&
            Objects.equals(serialNumber, that.serialNumber) &&
            Objects.equals(model, that.model) &&
            Objects.equals(purchaseDate, that.purchaseDate) &&
            Objects.equals(warrantyUntil, that.warrantyUntil) &&
            Objects.equals(originalCost, that.originalCost) &&
            Objects.equals(currentValue, that.currentValue) &&
            Objects.equals(status, that.status) &&
            Objects.equals(categoryId, that.categoryId) &&
            Objects.equals(departmentId, that.departmentId) &&
            Objects.equals(locationId, that.locationId) &&
            Objects.equals(supplierId, that.supplierId) &&
            Objects.equals(manufacturerId, that.manufacturerId) &&
            Objects.equals(countryOfOriginId, that.countryOfOriginId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            code,
            name,
            serialNumber,
            model,
            purchaseDate,
            warrantyUntil,
            originalCost,
            currentValue,
            status,
            categoryId,
            departmentId,
            locationId,
            supplierId,
            manufacturerId,
            countryOfOriginId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AssetCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalCode().map(f -> "code=" + f + ", ").orElse("") +
            optionalName().map(f -> "name=" + f + ", ").orElse("") +
            optionalSerialNumber().map(f -> "serialNumber=" + f + ", ").orElse("") +
            optionalModel().map(f -> "model=" + f + ", ").orElse("") +
            optionalPurchaseDate().map(f -> "purchaseDate=" + f + ", ").orElse("") +
            optionalWarrantyUntil().map(f -> "warrantyUntil=" + f + ", ").orElse("") +
            optionalOriginalCost().map(f -> "originalCost=" + f + ", ").orElse("") +
            optionalCurrentValue().map(f -> "currentValue=" + f + ", ").orElse("") +
            optionalStatus().map(f -> "status=" + f + ", ").orElse("") +
            optionalCategoryId().map(f -> "categoryId=" + f + ", ").orElse("") +
            optionalDepartmentId().map(f -> "departmentId=" + f + ", ").orElse("") +
            optionalLocationId().map(f -> "locationId=" + f + ", ").orElse("") +
            optionalSupplierId().map(f -> "supplierId=" + f + ", ").orElse("") +
            optionalManufacturerId().map(f -> "manufacturerId=" + f + ", ").orElse("") +
            optionalCountryOfOriginId().map(f -> "countryOfOriginId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
