package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Department;
import com.mycompany.myapp.domain.Employee;
import com.mycompany.myapp.domain.RepairTicket;
import com.mycompany.myapp.domain.enumeration.RepairTicketStatus;
import com.mycompany.myapp.repository.DepartmentRepository;
import com.mycompany.myapp.repository.EmployeeRepository;
import com.mycompany.myapp.security.SecurityUtils;
import com.mycompany.myapp.service.dto.RepairTicketWorkflowContextDTO;
import com.mycompany.myapp.service.dto.RepairTicketWorkflowPermissionsDTO;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Phân quyền quy trình phiếu sửa chữa theo phòng ban:
 * <ul>
 *   <li>Vật tư (KCC, NOI, NGOAI, CDHA, DUOC) — tạo phiếu, nghiệm thu</li>
 *   <li>CNTT — tiếp nhận kỹ thuật, đánh giá, sửa chữa</li>
 *   <li>QLTS — tiếp nhận quản lý tài sản</li>
 *   <li>HC — duyệt thay thế (TCKT/Hành chính)</li>
 * </ul>
 */
@Service
@Transactional(readOnly = true)
public class RepairTicketAccessService {

    public static final Set<String> SUPPLY_DEPARTMENT_CODES = Set.of("KCC", "NOI", "NGOAI", "CDHA", "DUOC");
    public static final String CNTT_CODE = "CNTT";
    public static final String QLTS_CODE = "QLTS";
    public static final String HC_CODE = "HC";

    public enum RepairWorkflowRole {
        ADMIN,
        SUPPLY,
        CNTT,
        QLTS,
        HC,
        NONE,
    }

    public enum RepairWorkflowAction {
        CREATE,
        UPDATE,
        DELETE,
        RECEIVE,
        ASSESS,
        APPROVE_FINANCE,
        REJECT_FINANCE,
        COMPLETE_REPAIR,
        SEND_FOR_ACCEPTANCE,
        ACCEPT,
        REJECT_ACCEPTANCE,
        CANCEL,
    }

    private final DepartmentAccessService departmentAccessService;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public RepairTicketAccessService(
        DepartmentAccessService departmentAccessService,
        EmployeeRepository employeeRepository,
        DepartmentRepository departmentRepository
    ) {
        this.departmentAccessService = departmentAccessService;
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    public RepairWorkflowRole getCurrentUserRole() {
        if (departmentAccessService.hasUnrestrictedAccess()) {
            return RepairWorkflowRole.ADMIN;
        }
        return getCurrentEmployee()
            .map(employee -> roleFromDepartmentCode(employee.getDepartment().getCode()))
            .orElse(RepairWorkflowRole.NONE);
    }

    public RepairTicketWorkflowContextDTO getWorkflowContext() {
        RepairTicketWorkflowContextDTO context = new RepairTicketWorkflowContextDTO();
        RepairWorkflowRole role = getCurrentUserRole();
        context.setRole(role.name());
        context.setCanCreate(role == RepairWorkflowRole.ADMIN || role == RepairWorkflowRole.SUPPLY);
        getCurrentEmployee()
            .ifPresent(employee -> {
                context.setDepartmentCode(employee.getDepartment().getCode());
                context.setDepartmentName(employee.getDepartment().getName());
            });
        return context;
    }

    public RepairTicketWorkflowPermissionsDTO buildPermissions(RepairTicket ticket) {
        RepairTicketWorkflowPermissionsDTO permissions = new RepairTicketWorkflowPermissionsDTO();
        RepairWorkflowRole role = getCurrentUserRole();
        permissions.setCurrentUserRole(role.name());

        for (RepairWorkflowAction action : RepairWorkflowAction.values()) {
            if (canPerform(ticket, action)) {
                permissions.getAllowedActions().add(toActionKey(action));
            }
        }

        getResponsibleDepartment(ticket).ifPresent(department -> {
            permissions.setResponsibleDepartmentCode(department.getCode());
            permissions.setResponsibleDepartmentName(department.getName());
        });

        boolean canActOnStep = getWorkflowActionsForStatus(ticket.getStatus()).stream().anyMatch(action -> canPerform(ticket, action));
        permissions.setCanAct(canActOnStep);
        permissions.setWaitingForApproval(isInProgress(ticket.getStatus()) && !canActOnStep);
        return permissions;
    }

    public void assertCanPerform(RepairTicket ticket, RepairWorkflowAction action) {
        if (!canPerform(ticket, action)) {
            throw new AccessDeniedException(buildDeniedMessage(ticket, action));
        }
    }

    public void assertCanCreateForAsset(Long usingDepartmentId) {
        if (!canCreateForDepartment(usingDepartmentId)) {
            throw new AccessDeniedException("Only supply departments can create repair tickets for their department assets");
        }
    }

    public boolean canPerform(RepairTicket ticket, RepairWorkflowAction action) {
        RepairWorkflowRole role = getCurrentUserRole();
        if (role == RepairWorkflowRole.ADMIN) {
            return true;
        }
        if (role == RepairWorkflowRole.NONE) {
            return false;
        }

        switch (action) {
            case CREATE:
                return false;
            case UPDATE:
            case DELETE:
                return (
                    role == RepairWorkflowRole.SUPPLY &&
                    ticket.getStatus() == RepairTicketStatus.CREATED &&
                    isSupplyForDepartment(ticket.getUsingDepartment().getId())
                );
            case RECEIVE:
                return role == RepairWorkflowRole.QLTS && ticket.getStatus() == RepairTicketStatus.CREATED;
            case ASSESS:
                return role == RepairWorkflowRole.CNTT && ticket.getStatus() == RepairTicketStatus.RECEIVED;
            case APPROVE_FINANCE:
            case REJECT_FINANCE:
                return role == RepairWorkflowRole.HC && ticket.getStatus() == RepairTicketStatus.PENDING_FINANCE;
            case COMPLETE_REPAIR:
                return (
                    role == RepairWorkflowRole.CNTT &&
                    (ticket.getStatus() == RepairTicketStatus.IN_REPAIR ||
                        ticket.getStatus() == RepairTicketStatus.ACCEPTANCE_FAILED ||
                        ticket.getStatus() == RepairTicketStatus.FINANCE_REJECTED)
                );
            case SEND_FOR_ACCEPTANCE:
                return role == RepairWorkflowRole.CNTT && ticket.getStatus() == RepairTicketStatus.REPAIR_COMPLETED;
            case ACCEPT:
            case REJECT_ACCEPTANCE:
                return (
                    role == RepairWorkflowRole.SUPPLY &&
                    ticket.getStatus() == RepairTicketStatus.PENDING_ACCEPTANCE &&
                    isSupplyForDepartment(ticket.getUsingDepartment().getId())
                );
            case CANCEL:
                if (ticket.getStatus() == RepairTicketStatus.COMPLETED || ticket.getStatus() == RepairTicketStatus.CANCELLED) {
                    return false;
                }
                return (
                    role == RepairWorkflowRole.CNTT ||
                    role == RepairWorkflowRole.QLTS ||
                    (role == RepairWorkflowRole.SUPPLY && isSupplyForDepartment(ticket.getUsingDepartment().getId()))
                );
            default:
                return false;
        }
    }

    public boolean canCreateForDepartment(Long usingDepartmentId) {
        RepairWorkflowRole role = getCurrentUserRole();
        if (role == RepairWorkflowRole.ADMIN) {
            return true;
        }
        return role == RepairWorkflowRole.SUPPLY && isSupplyForDepartment(usingDepartmentId);
    }

    private Optional<Department> getResponsibleDepartment(RepairTicket ticket) {
        if (ticket.getStatus() == null || !isInProgress(ticket.getStatus())) {
            return Optional.empty();
        }
        switch (ticket.getStatus()) {
            case CREATED:
                return departmentRepository.findByCode(QLTS_CODE);
            case RECEIVED:
                return departmentRepository.findByCode(CNTT_CODE);
            case PENDING_FINANCE:
                return departmentRepository.findByCode(HC_CODE);
            case IN_REPAIR:
            case ACCEPTANCE_FAILED:
            case FINANCE_REJECTED:
            case REPAIR_COMPLETED:
                return departmentRepository.findByCode(CNTT_CODE);
            case PENDING_ACCEPTANCE:
                return Optional.ofNullable(ticket.getUsingDepartment());
            default:
                return Optional.empty();
        }
    }

    private List<RepairWorkflowAction> getWorkflowActionsForStatus(RepairTicketStatus status) {
        switch (status) {
            case CREATED:
                return List.of(RepairWorkflowAction.RECEIVE, RepairWorkflowAction.UPDATE, RepairWorkflowAction.DELETE);
            case RECEIVED:
                return List.of(RepairWorkflowAction.ASSESS);
            case PENDING_FINANCE:
                return List.of(RepairWorkflowAction.APPROVE_FINANCE, RepairWorkflowAction.REJECT_FINANCE);
            case IN_REPAIR:
            case ACCEPTANCE_FAILED:
            case FINANCE_REJECTED:
                return List.of(RepairWorkflowAction.COMPLETE_REPAIR);
            case REPAIR_COMPLETED:
                return List.of(RepairWorkflowAction.SEND_FOR_ACCEPTANCE);
            case PENDING_ACCEPTANCE:
                return List.of(RepairWorkflowAction.ACCEPT, RepairWorkflowAction.REJECT_ACCEPTANCE);
            default:
                return List.of();
        }
    }

    private boolean isInProgress(RepairTicketStatus status) {
        return status != RepairTicketStatus.COMPLETED && status != RepairTicketStatus.CANCELLED;
    }

    private boolean isSupplyForDepartment(Long departmentId) {
        if (departmentId == null) {
            return false;
        }
        Optional<Employee> employee = getCurrentEmployee();
        if (employee.isEmpty()) {
            return false;
        }
        Employee current = employee.orElseThrow();
        if (current.getDepartment().getId().equals(departmentId)) {
            return true;
        }
        return current.getAccessibleDepartments().stream().anyMatch(department -> department.getId().equals(departmentId));
    }

    private RepairWorkflowRole roleFromDepartmentCode(String code) {
        if (SUPPLY_DEPARTMENT_CODES.contains(code)) {
            return RepairWorkflowRole.SUPPLY;
        }
        if (CNTT_CODE.equals(code)) {
            return RepairWorkflowRole.CNTT;
        }
        if (QLTS_CODE.equals(code)) {
            return RepairWorkflowRole.QLTS;
        }
        if (HC_CODE.equals(code)) {
            return RepairWorkflowRole.HC;
        }
        return RepairWorkflowRole.NONE;
    }

    private Optional<Employee> getCurrentEmployee() {
        return SecurityUtils.getCurrentUserLogin().flatMap(employeeRepository::findOneByUserLoginWithEagerRelationships);
    }

    private String toActionKey(RepairWorkflowAction action) {
        switch (action) {
            case APPROVE_FINANCE:
                return "approveFinance";
            case REJECT_FINANCE:
                return "rejectFinance";
            case COMPLETE_REPAIR:
                return "completeRepair";
            case SEND_FOR_ACCEPTANCE:
                return "sendForAcceptance";
            case REJECT_ACCEPTANCE:
                return "rejectAcceptance";
            default:
                return action.name().toLowerCase();
        }
    }

    private String buildDeniedMessage(RepairTicket ticket, RepairWorkflowAction action) {
        String responsible = getResponsibleDepartment(ticket).map(Department::getName).orElse("phòng ban phụ trách");
        return "Bạn không có quyền thực hiện thao tác này. Phiếu đang chờ " + responsible + " xử lý.";
    }
}
