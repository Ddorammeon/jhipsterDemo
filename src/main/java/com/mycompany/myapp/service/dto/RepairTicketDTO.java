package com.mycompany.myapp.service.dto;

import com.mycompany.myapp.domain.enumeration.RepairTicketStatus;
import com.mycompany.myapp.domain.enumeration.RepairType;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class RepairTicketDTO implements Serializable {

    private Long id;

    private String ticketCode;

    @NotNull
    private LocalDate reportDate;

    @Lob
    private String description;

    private RepairTicketStatus status;

    private RepairType repairType;

    private Boolean needsReplacement;

    private Boolean financeApproved;

    @Lob
    private String financeNote;

    @Lob
    private String acceptanceNote;

    private LocalDate completedDate;

    @NotNull
    private AssetDTO asset;

    private DepartmentDTO usingDepartment;

    private DepartmentDTO managingDepartment;

    @NotNull
    private EmployeeDTO reportedBy;

    private EmployeeDTO handledBy;

    private RepairTicketWorkflowPermissionsDTO workflowPermissions;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public RepairTicketStatus getStatus() {
        return status;
    }

    public void setStatus(RepairTicketStatus status) {
        this.status = status;
    }

    public RepairType getRepairType() {
        return repairType;
    }

    public void setRepairType(RepairType repairType) {
        this.repairType = repairType;
    }

    public Boolean getNeedsReplacement() {
        return needsReplacement;
    }

    public void setNeedsReplacement(Boolean needsReplacement) {
        this.needsReplacement = needsReplacement;
    }

    public Boolean getFinanceApproved() {
        return financeApproved;
    }

    public void setFinanceApproved(Boolean financeApproved) {
        this.financeApproved = financeApproved;
    }

    public String getFinanceNote() {
        return financeNote;
    }

    public void setFinanceNote(String financeNote) {
        this.financeNote = financeNote;
    }

    public String getAcceptanceNote() {
        return acceptanceNote;
    }

    public void setAcceptanceNote(String acceptanceNote) {
        this.acceptanceNote = acceptanceNote;
    }

    public LocalDate getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(LocalDate completedDate) {
        this.completedDate = completedDate;
    }

    public AssetDTO getAsset() {
        return asset;
    }

    public void setAsset(AssetDTO asset) {
        this.asset = asset;
    }

    public DepartmentDTO getUsingDepartment() {
        return usingDepartment;
    }

    public void setUsingDepartment(DepartmentDTO usingDepartment) {
        this.usingDepartment = usingDepartment;
    }

    public DepartmentDTO getManagingDepartment() {
        return managingDepartment;
    }

    public void setManagingDepartment(DepartmentDTO managingDepartment) {
        this.managingDepartment = managingDepartment;
    }

    public EmployeeDTO getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(EmployeeDTO reportedBy) {
        this.reportedBy = reportedBy;
    }

    public EmployeeDTO getHandledBy() {
        return handledBy;
    }

    public void setHandledBy(EmployeeDTO handledBy) {
        this.handledBy = handledBy;
    }

    public RepairTicketWorkflowPermissionsDTO getWorkflowPermissions() {
        return workflowPermissions;
    }

    public void setWorkflowPermissions(RepairTicketWorkflowPermissionsDTO workflowPermissions) {
        this.workflowPermissions = workflowPermissions;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RepairTicketDTO)) {
            return false;
        }
        RepairTicketDTO that = (RepairTicketDTO) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
