package com.mycompany.myapp.service.dto;

import com.mycompany.myapp.domain.enumeration.InventoryResult;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycompany.myapp.domain.InventoryCheck} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class InventoryCheckDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate checkDate;

    @NotNull
    private InventoryResult result;

    @Lob
    private String note;

    @NotNull
    private AssetDTO asset;

    @NotNull
    private DepartmentDTO department;

    @NotNull
    private EmployeeDTO checkedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getCheckDate() {
        return checkDate;
    }

    public void setCheckDate(LocalDate checkDate) {
        this.checkDate = checkDate;
    }

    public InventoryResult getResult() {
        return result;
    }

    public void setResult(InventoryResult result) {
        this.result = result;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public AssetDTO getAsset() {
        return asset;
    }

    public void setAsset(AssetDTO asset) {
        this.asset = asset;
    }

    public DepartmentDTO getDepartment() {
        return department;
    }

    public void setDepartment(DepartmentDTO department) {
        this.department = department;
    }

    public EmployeeDTO getCheckedBy() {
        return checkedBy;
    }

    public void setCheckedBy(EmployeeDTO checkedBy) {
        this.checkedBy = checkedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InventoryCheckDTO)) {
            return false;
        }

        InventoryCheckDTO inventoryCheckDTO = (InventoryCheckDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, inventoryCheckDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "InventoryCheckDTO{" +
            "id=" + getId() +
            ", checkDate='" + getCheckDate() + "'" +
            ", result='" + getResult() + "'" +
            ", note='" + getNote() + "'" +
            ", asset=" + getAsset() +
            ", department=" + getDepartment() +
            ", checkedBy=" + getCheckedBy() +
            "}";
    }
}
