package com.mycompany.myapp.service.dto;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * Workflow permissions for the current user on a repair ticket.
 */
public class RepairTicketWorkflowPermissionsDTO implements Serializable {

    private Set<String> allowedActions = new HashSet<>();

    private boolean canAct;

    private boolean waitingForApproval;

    private String responsibleDepartmentCode;

    private String responsibleDepartmentName;

    private String currentUserRole;

    public Set<String> getAllowedActions() {
        return allowedActions;
    }

    public void setAllowedActions(Set<String> allowedActions) {
        this.allowedActions = allowedActions;
    }

    public boolean isCanAct() {
        return canAct;
    }

    public void setCanAct(boolean canAct) {
        this.canAct = canAct;
    }

    public boolean isWaitingForApproval() {
        return waitingForApproval;
    }

    public void setWaitingForApproval(boolean waitingForApproval) {
        this.waitingForApproval = waitingForApproval;
    }

    public String getResponsibleDepartmentCode() {
        return responsibleDepartmentCode;
    }

    public void setResponsibleDepartmentCode(String responsibleDepartmentCode) {
        this.responsibleDepartmentCode = responsibleDepartmentCode;
    }

    public String getResponsibleDepartmentName() {
        return responsibleDepartmentName;
    }

    public void setResponsibleDepartmentName(String responsibleDepartmentName) {
        this.responsibleDepartmentName = responsibleDepartmentName;
    }

    public String getCurrentUserRole() {
        return currentUserRole;
    }

    public void setCurrentUserRole(String currentUserRole) {
        this.currentUserRole = currentUserRole;
    }
}
