package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.TransferRecord;
import com.mycompany.myapp.repository.TransferRecordRepository;
import com.mycompany.myapp.service.criteria.TransferRecordCriteria;
import com.mycompany.myapp.service.dto.TransferRecordDTO;
import com.mycompany.myapp.service.mapper.TransferRecordMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link TransferRecord} entities in the database.
 * The main input is a {@link TransferRecordCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link TransferRecordDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class TransferRecordQueryService extends QueryService<TransferRecord> {

    private static final Logger LOG = LoggerFactory.getLogger(TransferRecordQueryService.class);

    private final TransferRecordRepository transferRecordRepository;

    private final TransferRecordMapper transferRecordMapper;

    private final DepartmentAccessService departmentAccessService;

    public TransferRecordQueryService(
        TransferRecordRepository transferRecordRepository,
        TransferRecordMapper transferRecordMapper,
        DepartmentAccessService departmentAccessService
    ) {
        this.transferRecordRepository = transferRecordRepository;
        this.transferRecordMapper = transferRecordMapper;
        this.departmentAccessService = departmentAccessService;
    }

    /**
     * Return a {@link Page} of {@link TransferRecordDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<TransferRecordDTO> findByCriteria(TransferRecordCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<TransferRecord> specification = createSpecification(criteria);
        return transferRecordRepository.findAll(specification, page).map(transferRecordMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(TransferRecordCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<TransferRecord> specification = createSpecification(criteria);
        return transferRecordRepository.count(specification);
    }

    /**
     * Function to convert {@link TransferRecordCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<TransferRecord> createSpecification(TransferRecordCriteria criteria) {
        Specification<TransferRecord> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), TransferRecord_.id),
                buildRangeSpecification(criteria.getTransferDate(), TransferRecord_.transferDate),
                buildSpecification(criteria.getAssetId(), root -> root.join(TransferRecord_.asset, JoinType.LEFT).get(Asset_.id)),
                buildSpecification(criteria.getFromDepartmentId(), root ->
                    root.join(TransferRecord_.fromDepartment, JoinType.LEFT).get(Department_.id)
                ),
                buildSpecification(criteria.getToDepartmentId(), root ->
                    root.join(TransferRecord_.toDepartment, JoinType.LEFT).get(Department_.id)
                ),
                buildSpecification(criteria.getHandledById(), root -> root.join(TransferRecord_.handledBy, JoinType.LEFT).get(Employee_.id))
            );
        }
        return specification.and(departmentAccessService.transferRecordScopeSpecification());
    }
}
