package com.mycompany.myapp.service.dto;

import com.mycompany.myapp.domain.enumeration.AssetStatus;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycompany.myapp.domain.Asset} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AssetDTO implements Serializable {

    private Long id;

    @NotNull
    private String code;

    @NotNull
    private String name;

    private String serialNumber;

    private String model;

    private LocalDate purchaseDate;

    private LocalDate warrantyUntil;

    @NotNull
    private BigDecimal originalCost;

    private BigDecimal currentValue;

    @NotNull
    private AssetStatus status;

    @Lob
    private String note;

    @NotNull
    private AssetCategoryDTO category;

    @NotNull
    private DepartmentDTO department;

    @NotNull
    private DepartmentDTO managingDepartment;

    private LocationDTO location;

    private SupplierDTO supplier;

    private ManufacturerDTO manufacturer;

    private CountryOfOriginDTO countryOfOrigin;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public LocalDate getWarrantyUntil() {
        return warrantyUntil;
    }

    public void setWarrantyUntil(LocalDate warrantyUntil) {
        this.warrantyUntil = warrantyUntil;
    }

    public BigDecimal getOriginalCost() {
        return originalCost;
    }

    public void setOriginalCost(BigDecimal originalCost) {
        this.originalCost = originalCost;
    }

    public BigDecimal getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(BigDecimal currentValue) {
        this.currentValue = currentValue;
    }

    public AssetStatus getStatus() {
        return status;
    }

    public void setStatus(AssetStatus status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public AssetCategoryDTO getCategory() {
        return category;
    }

    public void setCategory(AssetCategoryDTO category) {
        this.category = category;
    }

    public DepartmentDTO getDepartment() {
        return department;
    }

    public void setDepartment(DepartmentDTO department) {
        this.department = department;
    }

    public DepartmentDTO getManagingDepartment() {
        return managingDepartment;
    }

    public void setManagingDepartment(DepartmentDTO managingDepartment) {
        this.managingDepartment = managingDepartment;
    }

    public LocationDTO getLocation() {
        return location;
    }

    public void setLocation(LocationDTO location) {
        this.location = location;
    }

    public SupplierDTO getSupplier() {
        return supplier;
    }

    public void setSupplier(SupplierDTO supplier) {
        this.supplier = supplier;
    }

    public ManufacturerDTO getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(ManufacturerDTO manufacturer) {
        this.manufacturer = manufacturer;
    }

    public CountryOfOriginDTO getCountryOfOrigin() {
        return countryOfOrigin;
    }

    public void setCountryOfOrigin(CountryOfOriginDTO countryOfOrigin) {
        this.countryOfOrigin = countryOfOrigin;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AssetDTO)) {
            return false;
        }

        AssetDTO assetDTO = (AssetDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, assetDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AssetDTO{" +
            "id=" + getId() +
            ", code='" + getCode() + "'" +
            ", name='" + getName() + "'" +
            ", serialNumber='" + getSerialNumber() + "'" +
            ", model='" + getModel() + "'" +
            ", purchaseDate='" + getPurchaseDate() + "'" +
            ", warrantyUntil='" + getWarrantyUntil() + "'" +
            ", originalCost=" + getOriginalCost() +
            ", currentValue=" + getCurrentValue() +
            ", status='" + getStatus() + "'" +
            ", note='" + getNote() + "'" +
            ", category=" + getCategory() +
            ", department=" + getDepartment() +
            ", location=" + getLocation() +
            ", supplier=" + getSupplier() +
            ", manufacturer=" + getManufacturer() +
            ", countryOfOrigin=" + getCountryOfOrigin() +
            "}";
    }
}
