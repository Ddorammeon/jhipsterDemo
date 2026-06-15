package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*;
import com.mycompany.myapp.domain.enumeration.AssetStatus;
import com.mycompany.myapp.domain.enumeration.RepairTicketStatus;
import com.mycompany.myapp.domain.enumeration.RepairType;
import com.mycompany.myapp.repository.*;
import com.mycompany.myapp.service.dto.RepairTicketActionDTO;
import com.mycompany.myapp.service.dto.RepairTicketDTO;
import com.mycompany.myapp.service.mapper.RepairTicketMapper;
import com.mycompany.myapp.web.rest.errors.BadRequestAlertException;
import java.time.LocalDate;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RepairTicketService {

    private static final Logger LOG = LoggerFactory.getLogger(RepairTicketService.class);
    private static final String ENTITY_NAME = "repairTicket";

    private final RepairTicketRepository repairTicketRepository;
    private final RepairTicketMapper repairTicketMapper;
    private final AssetRepository assetRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentAccessService departmentAccessService;

    public RepairTicketService(
        RepairTicketRepository repairTicketRepository,
        RepairTicketMapper repairTicketMapper,
        AssetRepository assetRepository,
        DepartmentRepository departmentRepository,
        EmployeeRepository employeeRepository,
        DepartmentAccessService departmentAccessService
    ) {
        this.repairTicketRepository = repairTicketRepository;
        this.repairTicketMapper = repairTicketMapper;
        this.assetRepository = assetRepository;
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.departmentAccessService = departmentAccessService;
    }

    public RepairTicketDTO save(RepairTicketDTO dto) {
        LOG.debug("Request to save RepairTicket : {}", dto);
        if (dto.getId() != null) {
            throw new BadRequestAlertException("A new repair ticket cannot already have an ID", ENTITY_NAME, "idexists");
        }
        Asset asset = loadAsset(dto.getAsset().getId());
        departmentAccessService.assertCanAccessAsset(asset.getId());
        if (asset.getManagingDepartment() == null) {
            throw new BadRequestAlertException("Asset must have a managing department", "asset", "managingdepartmentnull");
        }

        RepairTicket ticket = repairTicketMapper.toEntity(dto);
        ticket.setAsset(asset);
        ticket.setUsingDepartment(asset.getDepartment());
        ticket.setManagingDepartment(asset.getManagingDepartment());
        ticket.setStatus(RepairTicketStatus.CREATED);
        if (ticket.getTicketCode() == null || ticket.getTicketCode().isBlank()) {
            ticket.setTicketCode(generateTicketCode());
        }
        if (repairTicketRepository.findByTicketCode(ticket.getTicketCode()).isPresent()) {
            throw new BadRequestAlertException("Ticket code already exists", ENTITY_NAME, "ticketcodeexists");
        }

        asset.setStatus(AssetStatus.BROKEN);
        assetRepository.save(asset);

        ticket = repairTicketRepository.save(ticket);
        return repairTicketMapper.toDto(ticket);
    }

    public RepairTicketDTO update(RepairTicketDTO dto) {
        LOG.debug("Request to update RepairTicket : {}", dto);
        RepairTicket existing = loadTicket(dto.getId());
        if (existing.getStatus() != RepairTicketStatus.CREATED) {
            throw new BadRequestAlertException("Only CREATED tickets can be edited", ENTITY_NAME, "statusinvalid");
        }
        repairTicketMapper.partialUpdate(existing, dto);
        return repairTicketMapper.toDto(repairTicketRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public Page<RepairTicketDTO> findAll(Pageable pageable) {
        return repairTicketRepository.findAllWithEagerRelationships(pageable).map(repairTicketMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<RepairTicketDTO> findOne(Long id) {
        return repairTicketRepository.findOneWithEagerRelationships(id).map(repairTicketMapper::toDto);
    }

    public void delete(Long id) {
        RepairTicket ticket = loadTicket(id);
        if (ticket.getStatus() != RepairTicketStatus.CREATED) {
            throw new BadRequestAlertException("Only CREATED tickets can be deleted", ENTITY_NAME, "statusinvalid");
        }
        repairTicketRepository.deleteById(id);
    }

    /** Đơn vị quản lý tiếp nhận kiểm tra */
    public RepairTicketDTO receive(Long id, RepairTicketActionDTO action) {
        RepairTicket ticket = loadTicket(id);
        assertStatus(ticket, RepairTicketStatus.CREATED);
        ticket.setStatus(RepairTicketStatus.RECEIVED);
        setHandledBy(ticket, action);
        return saveAndReturn(ticket);
    }

    /** Xác định cần thay thế -> trình TCKT hoặc sửa chữa trực tiếp */
    public RepairTicketDTO assess(Long id, RepairTicketActionDTO action) {
        RepairTicket ticket = loadTicket(id);
        assertStatus(ticket, RepairTicketStatus.RECEIVED);
        boolean needsReplacement = Boolean.TRUE.equals(action.getNeedsReplacement());
        ticket.setNeedsReplacement(needsReplacement);
        if (action.getRepairType() != null) {
            ticket.setRepairType(RepairType.valueOf(action.getRepairType()));
        } else {
            ticket.setRepairType(needsReplacement ? RepairType.REPLACEMENT : RepairType.REPAIR);
        }
        if (needsReplacement) {
            ticket.setStatus(RepairTicketStatus.PENDING_FINANCE);
        } else {
            ticket.setStatus(RepairTicketStatus.IN_REPAIR);
        }
        setHandledBy(ticket, action);
        return saveAndReturn(ticket);
    }

    /** TCKT duyệt thay thế */
    public RepairTicketDTO approveFinance(Long id, RepairTicketActionDTO action) {
        RepairTicket ticket = loadTicket(id);
        assertStatus(ticket, RepairTicketStatus.PENDING_FINANCE);
        ticket.setFinanceApproved(true);
        ticket.setFinanceNote(action.getFinanceNote());
        ticket.setStatus(RepairTicketStatus.IN_REPAIR);
        return saveAndReturn(ticket);
    }

    /** TCKT từ chối */
    public RepairTicketDTO rejectFinance(Long id, RepairTicketActionDTO action) {
        RepairTicket ticket = loadTicket(id);
        assertStatus(ticket, RepairTicketStatus.PENDING_FINANCE);
        ticket.setFinanceApproved(false);
        ticket.setFinanceNote(action.getFinanceNote());
        ticket.setStatus(RepairTicketStatus.FINANCE_REJECTED);
        return saveAndReturn(ticket);
    }

    /** Hoàn thành sửa chữa / thay thế */
    public RepairTicketDTO completeRepair(Long id, RepairTicketActionDTO action) {
        RepairTicket ticket = loadTicket(id);
        if (
            ticket.getStatus() != RepairTicketStatus.IN_REPAIR &&
            ticket.getStatus() != RepairTicketStatus.ACCEPTANCE_FAILED &&
            ticket.getStatus() != RepairTicketStatus.FINANCE_REJECTED
        ) {
            throw invalidStatus(ticket);
        }
        ticket.setStatus(RepairTicketStatus.REPAIR_COMPLETED);
        setHandledBy(ticket, action);
        return saveAndReturn(ticket);
    }

    /** Chuyển đơn vị sử dụng nghiệm thu */
    public RepairTicketDTO sendForAcceptance(Long id) {
        RepairTicket ticket = loadTicket(id);
        assertStatus(ticket, RepairTicketStatus.REPAIR_COMPLETED);
        ticket.setStatus(RepairTicketStatus.PENDING_ACCEPTANCE);
        Asset asset = ticket.getAsset();
        asset.setStatus(AssetStatus.MAINTENANCE);
        assetRepository.save(asset);
        return saveAndReturn(ticket);
    }

    /** Đơn vị SD nghiệm thu đạt */
    public RepairTicketDTO accept(Long id, RepairTicketActionDTO action) {
        RepairTicket ticket = loadTicket(id);
        assertStatus(ticket, RepairTicketStatus.PENDING_ACCEPTANCE);
        ticket.setAcceptanceNote(action.getAcceptanceNote());
        ticket.setStatus(RepairTicketStatus.COMPLETED);
        ticket.setCompletedDate(LocalDate.now());
        Asset asset = ticket.getAsset();
        asset.setStatus(AssetStatus.IN_USE);
        assetRepository.save(asset);
        return saveAndReturn(ticket);
    }

    /** Đơn vị SD nghiệm thu không đạt */
    public RepairTicketDTO rejectAcceptance(Long id, RepairTicketActionDTO action) {
        RepairTicket ticket = loadTicket(id);
        assertStatus(ticket, RepairTicketStatus.PENDING_ACCEPTANCE);
        ticket.setAcceptanceNote(action.getAcceptanceNote());
        ticket.setStatus(RepairTicketStatus.ACCEPTANCE_FAILED);
        return saveAndReturn(ticket);
    }

    /** Báo hủy - không sửa được */
    public RepairTicketDTO cancel(Long id, RepairTicketActionDTO action) {
        RepairTicket ticket = loadTicket(id);
        if (ticket.getStatus() == RepairTicketStatus.COMPLETED || ticket.getStatus() == RepairTicketStatus.CANCELLED) {
            throw invalidStatus(ticket);
        }
        ticket.setAcceptanceNote(action.getAcceptanceNote());
        ticket.setStatus(RepairTicketStatus.CANCELLED);
        ticket.setCompletedDate(LocalDate.now());
        Asset asset = ticket.getAsset();
        asset.setStatus(AssetStatus.DISPOSED);
        assetRepository.save(asset);
        return saveAndReturn(ticket);
    }

    private RepairTicket loadTicket(Long id) {
        return repairTicketRepository
            .findOneWithEagerRelationships(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
    }

    private Asset loadAsset(Long id) {
        return assetRepository.findById(id).orElseThrow(() -> new BadRequestAlertException("Asset not found", "asset", "idnotfound"));
    }

    private void assertStatus(RepairTicket ticket, RepairTicketStatus expected) {
        if (ticket.getStatus() != expected) {
            throw invalidStatus(ticket);
        }
    }

    private BadRequestAlertException invalidStatus(RepairTicket ticket) {
        return new BadRequestAlertException("Invalid status transition from " + ticket.getStatus(), ENTITY_NAME, "statusinvalid");
    }

    private void setHandledBy(RepairTicket ticket, RepairTicketActionDTO action) {
        if (action != null && action.getHandledById() != null) {
            Employee employee = employeeRepository
                .findById(action.getHandledById())
                .orElseThrow(() -> new BadRequestAlertException("Employee not found", "employee", "idnotfound"));
            ticket.setHandledBy(employee);
        }
    }

    private RepairTicketDTO saveAndReturn(RepairTicket ticket) {
        return repairTicketMapper.toDto(repairTicketRepository.save(ticket));
    }

    private String generateTicketCode() {
        long count = repairTicketRepository.count() + 1;
        return "SC-" + LocalDate.now().getYear() + "-" + String.format("%05d", count);
    }
}
