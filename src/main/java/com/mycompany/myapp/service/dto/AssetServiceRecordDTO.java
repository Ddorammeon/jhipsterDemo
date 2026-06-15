package com.mycompany.myapp.service.dto;

import com.mycompany.myapp.domain.enumeration.ServiceRecordType;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycompany.myapp.domain.AssetServiceRecord} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AssetServiceRecordDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate serviceDate;

    @NotNull
    private ServiceRecordType type;

    @Lob
    private String description;

    private BigDecimal cost;

    private LocalDate nextServiceDate;

    private Boolean warrantyClaim;

    @NotNull
    private AssetDTO asset;

    @NotNull
    private EmployeeDTO performedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getServiceDate() {
        return serviceDate;
    }

    public void setServiceDate(LocalDate serviceDate) {
        this.serviceDate = serviceDate;
    }

    public ServiceRecordType getType() {
        return type;
    }

    public void setType(ServiceRecordType type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public LocalDate getNextServiceDate() {
        return nextServiceDate;
    }

    public void setNextServiceDate(LocalDate nextServiceDate) {
        this.nextServiceDate = nextServiceDate;
    }

    public Boolean getWarrantyClaim() {
        return warrantyClaim;
    }

    public void setWarrantyClaim(Boolean warrantyClaim) {
        this.warrantyClaim = warrantyClaim;
    }

    public AssetDTO getAsset() {
        return asset;
    }

    public void setAsset(AssetDTO asset) {
        this.asset = asset;
    }

    public EmployeeDTO getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(EmployeeDTO performedBy) {
        this.performedBy = performedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AssetServiceRecordDTO)) {
            return false;
        }

        AssetServiceRecordDTO assetServiceRecordDTO = (AssetServiceRecordDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, assetServiceRecordDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AssetServiceRecordDTO{" +
            "id=" + getId() +
            ", serviceDate='" + getServiceDate() + "'" +
            ", type='" + getType() + "'" +
            ", description='" + getDescription() + "'" +
            ", cost=" + getCost() +
            ", nextServiceDate='" + getNextServiceDate() + "'" +
            ", warrantyClaim='" + getWarrantyClaim() + "'" +
            ", asset=" + getAsset() +
            ", performedBy=" + getPerformedBy() +
            "}";
    }
}
