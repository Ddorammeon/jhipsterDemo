package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*;
import com.mycompany.myapp.repository.AssetRepository;
import com.mycompany.myapp.repository.AssetServiceRecordRepository;
import com.mycompany.myapp.repository.EmployeeRepository;
import com.mycompany.myapp.repository.InventoryCheckRepository;
import com.mycompany.myapp.repository.TransferRecordRepository;
import com.mycompany.myapp.security.AuthoritiesConstants;
import com.mycompany.myapp.security.SecurityUtils;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Enforces department-based data access for non-admin users via {@link Employee#accessibleDepartments}.
 */
@Service
@Transactional(readOnly = true)
public class DepartmentAccessService {

    private final EmployeeRepository employeeRepository;
    private final AssetRepository assetRepository;
    private final AssetServiceRecordRepository assetServiceRecordRepository;
    private final TransferRecordRepository transferRecordRepository;
    private final InventoryCheckRepository inventoryCheckRepository;

    public DepartmentAccessService(
        EmployeeRepository employeeRepository,
        AssetRepository assetRepository,
        AssetServiceRecordRepository assetServiceRecordRepository,
        TransferRecordRepository transferRecordRepository,
        InventoryCheckRepository inventoryCheckRepository
    ) {
        this.employeeRepository = employeeRepository;
        this.assetRepository = assetRepository;
        this.assetServiceRecordRepository = assetServiceRecordRepository;
        this.transferRecordRepository = transferRecordRepository;
        this.inventoryCheckRepository = inventoryCheckRepository;
    }

    public boolean hasUnrestrictedAccess() {
        return SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN);
    }

    /**
     * @return empty if admin (no restriction), otherwise the accessible department ids (possibly empty).
     */
    public Optional<Set<Long>> getAccessibleDepartmentIds() {
        if (hasUnrestrictedAccess()) {
            return Optional.empty();
        }
        return SecurityUtils.getCurrentUserLogin()
            .flatMap(employeeRepository::findOneByUserLoginWithEagerRelationships)
            .map(employee -> employee.getAccessibleDepartments().stream().map(Department::getId).collect(Collectors.toUnmodifiableSet()))
            .or(() -> Optional.of(Collections.emptySet()));
    }

    public boolean canAccessDepartment(Long departmentId) {
        if (departmentId == null) {
            return false;
        }
        Optional<Set<Long>> scope = getAccessibleDepartmentIds();
        return scope.isEmpty() || scope.orElseThrow().contains(departmentId);
    }

    public void assertCanAccessDepartment(Long departmentId) {
        if (!canAccessDepartment(departmentId)) {
            throw new AccessDeniedException("Access denied for department " + departmentId);
        }
    }

    public void assertCanAccessAsset(Long assetId) {
        if (!canAccessAsset(assetId)) {
            throw new AccessDeniedException("Access denied for asset " + assetId);
        }
    }

    public boolean canAccessAsset(Long assetId) {
        if (assetId == null) {
            return false;
        }
        if (hasUnrestrictedAccess()) {
            return true;
        }
        return assetRepository.findById(assetId).map(asset -> canAccessDepartment(asset.getDepartment().getId())).orElse(false);
    }

    public void assertCanAccessAssetServiceRecord(Long recordId) {
        if (hasUnrestrictedAccess()) {
            return;
        }
        Long assetId = assetServiceRecordRepository
            .findById(recordId)
            .map(record -> record.getAsset().getId())
            .orElseThrow(() -> new AccessDeniedException("Access denied for asset service record " + recordId));
        assertCanAccessAsset(assetId);
    }

    public void assertCanAccessTransferRecord(Long recordId) {
        if (hasUnrestrictedAccess()) {
            return;
        }
        TransferRecord record = transferRecordRepository
            .findById(recordId)
            .orElseThrow(() -> new AccessDeniedException("Access denied for transfer record " + recordId));
        if (!canAccessDepartment(record.getFromDepartment().getId()) && !canAccessDepartment(record.getToDepartment().getId())) {
            throw new AccessDeniedException("Access denied for transfer record " + recordId);
        }
    }

    public void assertCanAccessInventoryCheck(Long recordId) {
        if (hasUnrestrictedAccess()) {
            return;
        }
        Long departmentId = inventoryCheckRepository
            .findById(recordId)
            .map(check -> check.getDepartment().getId())
            .orElseThrow(() -> new AccessDeniedException("Access denied for inventory check " + recordId));
        assertCanAccessDepartment(departmentId);
    }

    public boolean canAccessTransferRecord(TransferRecord record) {
        if (hasUnrestrictedAccess()) {
            return true;
        }
        return canAccessDepartment(record.getFromDepartment().getId()) || canAccessDepartment(record.getToDepartment().getId());
    }

    public boolean canAccessInventoryCheck(InventoryCheck record) {
        return canAccessDepartment(record.getDepartment().getId());
    }

    public Specification<Asset> assetDepartmentScopeSpecification() {
        return scopeToSpecification(this::assetDepartmentIn);
    }

    public Specification<Department> departmentScopeSpecification() {
        return scopeToSpecification(this::departmentIn);
    }

    public Specification<AssetServiceRecord> assetServiceRecordScopeSpecification() {
        return scopeToSpecification(this::assetServiceRecordIn);
    }

    public Specification<TransferRecord> transferRecordScopeSpecification() {
        return scopeToSpecification(this::transferRecordIn);
    }

    public Specification<InventoryCheck> inventoryCheckScopeSpecification() {
        return scopeToSpecification(this::inventoryCheckIn);
    }

    private <T> Specification<T> scopeToSpecification(ScopeBuilder<T> builder) {
        Optional<Set<Long>> scope = getAccessibleDepartmentIds();
        if (scope.isEmpty()) {
            return Specification.where(null);
        }
        Set<Long> departmentIds = scope.orElseThrow();
        if (departmentIds.isEmpty()) {
            return (root, query, criteriaBuilder) -> criteriaBuilder.disjunction();
        }
        return builder.build(departmentIds);
    }

    private Specification<Asset> assetDepartmentIn(Set<Long> departmentIds) {
        return (root, query, criteriaBuilder) -> {
            Join<Asset, Department> department = root.join(Asset_.department, JoinType.INNER);
            return department.get(Department_.id).in(departmentIds);
        };
    }

    private Specification<Department> departmentIn(Set<Long> departmentIds) {
        return (root, query, criteriaBuilder) -> root.get(Department_.id).in(departmentIds);
    }

    private Specification<AssetServiceRecord> assetServiceRecordIn(Set<Long> departmentIds) {
        return (root, query, criteriaBuilder) -> {
            Join<AssetServiceRecord, Asset> asset = root.join(AssetServiceRecord_.asset, JoinType.INNER);
            Join<Asset, Department> department = asset.join(Asset_.department, JoinType.INNER);
            return department.get(Department_.id).in(departmentIds);
        };
    }

    private Specification<TransferRecord> transferRecordIn(Set<Long> departmentIds) {
        return (root, query, criteriaBuilder) -> {
            Join<TransferRecord, Department> fromDepartment = root.join(TransferRecord_.fromDepartment, JoinType.INNER);
            Join<TransferRecord, Department> toDepartment = root.join(TransferRecord_.toDepartment, JoinType.INNER);
            return criteriaBuilder.or(
                fromDepartment.get(Department_.id).in(departmentIds),
                toDepartment.get(Department_.id).in(departmentIds)
            );
        };
    }

    private Specification<InventoryCheck> inventoryCheckIn(Set<Long> departmentIds) {
        return (root, query, criteriaBuilder) -> {
            Join<InventoryCheck, Department> department = root.join(InventoryCheck_.department, JoinType.INNER);
            return department.get(Department_.id).in(departmentIds);
        };
    }

    @FunctionalInterface
    private interface ScopeBuilder<T> {
        Specification<T> build(Set<Long> departmentIds);
    }
}
