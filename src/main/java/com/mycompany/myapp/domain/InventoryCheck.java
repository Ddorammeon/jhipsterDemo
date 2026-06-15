package com.mycompany.myapp.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycompany.myapp.domain.enumeration.InventoryResult;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A InventoryCheck.
 */
@Entity
@Table(name = "inventory_check")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class InventoryCheck implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "check_date", nullable = false)
    private LocalDate checkDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false)
    private InventoryResult result;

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
    private Department department;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "department", "position", "accessibleDepartments" }, allowSetters = true)
    private Employee checkedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public InventoryCheck id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getCheckDate() {
        return this.checkDate;
    }

    public InventoryCheck checkDate(LocalDate checkDate) {
        this.setCheckDate(checkDate);
        return this;
    }

    public void setCheckDate(LocalDate checkDate) {
        this.checkDate = checkDate;
    }

    public InventoryResult getResult() {
        return this.result;
    }

    public InventoryCheck result(InventoryResult result) {
        this.setResult(result);
        return this;
    }

    public void setResult(InventoryResult result) {
        this.result = result;
    }

    public String getNote() {
        return this.note;
    }

    public InventoryCheck note(String note) {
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

    public InventoryCheck asset(Asset asset) {
        this.setAsset(asset);
        return this;
    }

    public Department getDepartment() {
        return this.department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public InventoryCheck department(Department department) {
        this.setDepartment(department);
        return this;
    }

    public Employee getCheckedBy() {
        return this.checkedBy;
    }

    public void setCheckedBy(Employee employee) {
        this.checkedBy = employee;
    }

    public InventoryCheck checkedBy(Employee employee) {
        this.setCheckedBy(employee);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InventoryCheck)) {
            return false;
        }
        return getId() != null && getId().equals(((InventoryCheck) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "InventoryCheck{" +
            "id=" + getId() +
            ", checkDate='" + getCheckDate() + "'" +
            ", result='" + getResult() + "'" +
            ", note='" + getNote() + "'" +
            "}";
    }
}
