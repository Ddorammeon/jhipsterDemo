package com.mycompany.myapp.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A TransferRecord.
 */
@Entity
@Table(name = "transfer_record")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TransferRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "transfer_date", nullable = false)
    private LocalDate transferDate;

    @Lob
    @Column(name = "note")
    private String note;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(
        value = { "category", "department", "location", "supplier", "manufacturer", "countryOfOrigin" },
        allowSetters = true
    )
    private Asset asset;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "accessibleByEmployees" }, allowSetters = true)
    private Department fromDepartment;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "accessibleByEmployees" }, allowSetters = true)
    private Department toDepartment;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "department", "position", "accessibleDepartments" }, allowSetters = true)
    private Employee handledBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public TransferRecord id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getTransferDate() {
        return this.transferDate;
    }

    public TransferRecord transferDate(LocalDate transferDate) {
        this.setTransferDate(transferDate);
        return this;
    }

    public void setTransferDate(LocalDate transferDate) {
        this.transferDate = transferDate;
    }

    public String getNote() {
        return this.note;
    }

    public TransferRecord note(String note) {
        this.setNote(note);
        return this;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Asset getAsset() {
        return this.asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    public TransferRecord asset(Asset asset) {
        this.setAsset(asset);
        return this;
    }

    public Department getFromDepartment() {
        return this.fromDepartment;
    }

    public void setFromDepartment(Department department) {
        this.fromDepartment = department;
    }

    public TransferRecord fromDepartment(Department department) {
        this.setFromDepartment(department);
        return this;
    }

    public Department getToDepartment() {
        return this.toDepartment;
    }

    public void setToDepartment(Department department) {
        this.toDepartment = department;
    }

    public TransferRecord toDepartment(Department department) {
        this.setToDepartment(department);
        return this;
    }

    public Employee getHandledBy() {
        return this.handledBy;
    }

    public void setHandledBy(Employee employee) {
        this.handledBy = employee;
    }

    public TransferRecord handledBy(Employee employee) {
        this.setHandledBy(employee);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TransferRecord)) {
            return false;
        }
        return getId() != null && getId().equals(((TransferRecord) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TransferRecord{" +
            "id=" + getId() +
            ", transferDate='" + getTransferDate() + "'" +
            ", note='" + getNote() + "'" +
            "}";
    }
}
