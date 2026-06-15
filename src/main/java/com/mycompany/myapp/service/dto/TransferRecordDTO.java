package com.mycompany.myapp.service.dto;

import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycompany.myapp.domain.TransferRecord} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TransferRecordDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate transferDate;

    @Lob
    private String note;

    @NotNull
    private AssetDTO asset;

    @NotNull
    private DepartmentDTO fromDepartment;

    @NotNull
    private DepartmentDTO toDepartment;

    @NotNull
    private EmployeeDTO handledBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public void setTransferDate(LocalDate transferDate) {
        this.transferDate = transferDate;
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

    public DepartmentDTO getFromDepartment() {
        return fromDepartment;
    }

    public void setFromDepartment(DepartmentDTO fromDepartment) {
        this.fromDepartment = fromDepartment;
    }

    public DepartmentDTO getToDepartment() {
        return toDepartment;
    }

    public void setToDepartment(DepartmentDTO toDepartment) {
        this.toDepartment = toDepartment;
    }

    public EmployeeDTO getHandledBy() {
        return handledBy;
    }

    public void setHandledBy(EmployeeDTO handledBy) {
        this.handledBy = handledBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TransferRecordDTO)) {
            return false;
        }

        TransferRecordDTO transferRecordDTO = (TransferRecordDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, transferRecordDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TransferRecordDTO{" +
            "id=" + getId() +
            ", transferDate='" + getTransferDate() + "'" +
            ", note='" + getNote() + "'" +
            ", asset=" + getAsset() +
            ", fromDepartment=" + getFromDepartment() +
            ", toDepartment=" + getToDepartment() +
            ", handledBy=" + getHandledBy() +
            "}";
    }
}
