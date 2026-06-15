package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.InventoryCheck;
import com.mycompany.myapp.repository.InventoryCheckRepository;
import com.mycompany.myapp.service.criteria.InventoryCheckCriteria;
import com.mycompany.myapp.service.dto.InventoryCheckDTO;
import com.mycompany.myapp.service.mapper.InventoryCheckMapper;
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
 * Service for executing complex queries for {@link InventoryCheck} entities in the database.
 * The main input is a {@link InventoryCheckCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link InventoryCheckDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class InventoryCheckQueryService extends QueryService<InventoryCheck> {

    private static final Logger LOG = LoggerFactory.getLogger(InventoryCheckQueryService.class);

    private final InventoryCheckRepository inventoryCheckRepository;

    private final InventoryCheckMapper inventoryCheckMapper;

    private final DepartmentAccessService departmentAccessService;

    public InventoryCheckQueryService(
        InventoryCheckRepository inventoryCheckRepository,
        InventoryCheckMapper inventoryCheckMapper,
        DepartmentAccessService departmentAccessService
    ) {
        this.inventoryCheckRepository = inventoryCheckRepository;
        this.inventoryCheckMapper = inventoryCheckMapper;
        this.departmentAccessService = departmentAccessService;
    }

    /**
     * Return a {@link Page} of {@link InventoryCheckDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<InventoryCheckDTO> findByCriteria(InventoryCheckCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<InventoryCheck> specification = createSpecification(criteria);
        return inventoryCheckRepository.findAll(specification, page).map(inventoryCheckMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(InventoryCheckCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<InventoryCheck> specification = createSpecification(criteria);
        return inventoryCheckRepository.count(specification);
    }

    /**
     * Function to convert {@link InventoryCheckCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<InventoryCheck> createSpecification(InventoryCheckCriteria criteria) {
        Specification<InventoryCheck> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), InventoryCheck_.id),
                buildRangeSpecification(criteria.getCheckDate(), InventoryCheck_.checkDate),
                buildSpecification(criteria.getResult(), InventoryCheck_.result),
                buildSpecification(criteria.getAssetId(), root -> root.join(InventoryCheck_.asset, JoinType.LEFT).get(Asset_.id)),
                buildSpecification(criteria.getDepartmentId(), root ->
                    root.join(InventoryCheck_.department, JoinType.LEFT).get(Department_.id)
                ),
                buildSpecification(criteria.getCheckedById(), root -> root.join(InventoryCheck_.checkedBy, JoinType.LEFT).get(Employee_.id))
            );
        }
        return specification.and(departmentAccessService.inventoryCheckScopeSpecification());
    }
}
