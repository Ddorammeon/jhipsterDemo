package com.mycompany.myapp.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycompany.myapp.domain.enumeration.ServiceRecordType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A AssetServiceRecord.
 */
@Entity
@Table(name = "asset_service_record")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AssetServiceRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "service_date", nullable = false)
    private LocalDate serviceDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private ServiceRecordType type;

    @Lob
    @Column(name = "description")
    private String description;

    @Column(name = "cost", precision = 21, scale = 2)
    private BigDecimal cost;

    @Column(name = "next_service_date")
    private LocalDate nextServiceDate;

    @Column(name = "warranty_claim")
    private Boolean warrantyClaim;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(
        value = { "category", "department", "location", "supplier", "manufacturer", "countryOfOrigin" },
        allowSetters = true
    )
    private Asset asset;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "department", "position", "accessibleDepartments" }, allowSetters = true)
    private Employee performedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public AssetServiceRecord id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getServiceDate() {
        return this.serviceDate;
    }

    public AssetServiceRecord serviceDate(LocalDate serviceDate) {
        this.setServiceDate(serviceDate);
        return this;
    }

    public void setServiceDate(LocalDate serviceDate) {
        this.serviceDate = serviceDate;
    }

    public ServiceRecordType getType() {
        return this.type;
    }

    public AssetServiceRecord type(ServiceRecordType type) {
        this.setType(type);
        return this;
    }

    public void setType(ServiceRecordType type) {
        this.type = type;
    }

    public String getDescription() {
        return this.description;
    }

    public AssetServiceRecord description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getCost() {
        return this.cost;
    }

    public AssetServiceRecord cost(BigDecimal cost) {
        this.setCost(cost);
        return this;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public LocalDate getNextServiceDate() {
        return this.nextServiceDate;
    }

    public AssetServiceRecord nextServiceDate(LocalDate nextServiceDate) {
        this.setNextServiceDate(nextServiceDate);
        return this;
    }

    public void setNextServiceDate(LocalDate nextServiceDate) {
        this.nextServiceDate = nextServiceDate;
    }

    public Boolean getWarrantyClaim() {
        return this.warrantyClaim;
    }

    public AssetServiceRecord warrantyClaim(Boolean warrantyClaim) {
        this.setWarrantyClaim(warrantyClaim);
        return this;
    }

    public void setWarrantyClaim(Boolean warrantyClaim) {
        this.warrantyClaim = warrantyClaim;
    }

    public Asset getAsset() {
        return this.asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    public AssetServiceRecord asset(Asset asset) {
        this.setAsset(asset);
        return this;
    }

    public Employee getPerformedBy() {
        return this.performedBy;
    }

    public void setPerformedBy(Employee employee) {
        this.performedBy = employee;
    }

    public AssetServiceRecord performedBy(Employee employee) {
        this.setPerformedBy(employee);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AssetServiceRecord)) {
            return false;
        }
        return getId() != null && getId().equals(((AssetServiceRecord) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AssetServiceRecord{" +
            "id=" + getId() +
            ", serviceDate='" + getServiceDate() + "'" +
            ", type='" + getType() + "'" +
            ", description='" + getDescription() + "'" +
            ", cost=" + getCost() +
            ", nextServiceDate='" + getNextServiceDate() + "'" +
            ", warrantyClaim='" + getWarrantyClaim() + "'" +
            "}";
    }
}
