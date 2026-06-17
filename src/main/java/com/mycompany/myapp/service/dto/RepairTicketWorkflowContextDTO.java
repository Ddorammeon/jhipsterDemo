package com.mycompany.myapp.service.dto;

import java.io.Serializable;

/**
 * Current user's repair-ticket workflow role (for list/create UI).
 */
public class RepairTicketWorkflowContextDTO implements Serializable {

    private String role;

    private boolean canCreate;

    private String departmentCode;

    private String departmentName;

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isCanCreate() {
        return canCreate;
    }

    public void setCanCreate(boolean canCreate) {
        this.canCreate = canCreate;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }
}
