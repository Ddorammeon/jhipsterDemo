package com.mycompany.myapp.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycompany.myapp.domain.enumeration.RepairTicketStatus;
import com.mycompany.myapp.domain.enumeration.RepairType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Phiếu sửa chữa tài sản.
 */
@Entity
@Table(name = "repair_ticket")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RepairTicket implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "ticket_code", nullable = false, unique = true)
    private String ticketCode;

    @NotNull
    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate;

    @Lob
    @Column(name = "description")
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RepairTicketStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "repair_type")
    private RepairType repairType;

    @Column(name = "needs_replacement")
    private Boolean needsReplacement;

    @Column(name = "finance_approved")
    private Boolean financeApproved;

    @Lob
    @Column(name = "finance_note")
    private String financeNote;

    @Lob
    @Column(name = "acceptance_note")
    private String acceptanceNote;

    @Column(name = "completed_date")
    private LocalDate completedDate;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(
        value = { "category", "department", "managingDepartment", "location", "supplier", "manufacturer", "countryOfOrigin" },
        allowSetters = true
    )
    private Asset asset;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "accessibleByEmployees" }, allowSetters = true)
    private Department usingDepartment;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "accessibleByEmployees" }, allowSetters = true)
    private Department managingDepartment;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "department", "position", "accessibleDepartments" }, allowSetters = true)
    private Employee reportedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "department", "position", "accessibleDepartments" }, allowSetters = true)
    private Employee handledBy;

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

    public Asset getAsset() {
        return asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    public Department getUsingDepartment() {
        return usingDepartment;
    }

    public void setUsingDepartment(Department usingDepartment) {
        this.usingDepartment = usingDepartment;
    }

    public Department getManagingDepartment() {
        return managingDepartment;
    }

    public void setManagingDepartment(Department managingDepartment) {
        this.managingDepartment = managingDepartment;
    }

    public Employee getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(Employee reportedBy) {
        this.reportedBy = reportedBy;
    }

    public Employee getHandledBy() {
        return handledBy;
    }

    public void setHandledBy(Employee handledBy) {
        this.handledBy = handledBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RepairTicket)) {
            return false;
        }
        return getId() != null && getId().equals(((RepairTicket) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return (
            "RepairTicket{" +
            "id=" +
            getId() +
            ", ticketCode='" +
            getTicketCode() +
            "'" +
            ", reportDate='" +
            getReportDate() +
            "'" +
            ", status='" +
            getStatus() +
            "'" +
            "}"
        );
    }
}
