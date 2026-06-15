package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.AssetServiceRecord;
import com.mycompany.myapp.repository.AssetServiceRecordRepository;
import com.mycompany.myapp.service.criteria.AssetServiceRecordCriteria;
import com.mycompany.myapp.service.dto.AssetServiceRecordDTO;
import com.mycompany.myapp.service.mapper.AssetServiceRecordMapper;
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
 * Service for executing complex queries for {@link AssetServiceRecord} entities in the database.
 * The main input is a {@link AssetServiceRecordCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link AssetServiceRecordDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class AssetServiceRecordQueryService extends QueryService<AssetServiceRecord> {

    private static final Logger LOG = LoggerFactory.getLogger(AssetServiceRecordQueryService.class);

    private final AssetServiceRecordRepository assetServiceRecordRepository;

    private final AssetServiceRecordMapper assetServiceRecordMapper;

    private final DepartmentAccessService departmentAccessService;

    public AssetServiceRecordQueryService(
        AssetServiceRecordRepository assetServiceRecordRepository,
        AssetServiceRecordMapper assetServiceRecordMapper,
        DepartmentAccessService departmentAccessService
    ) {
        this.assetServiceRecordRepository = assetServiceRecordRepository;
        this.assetServiceRecordMapper = assetServiceRecordMapper;
        this.departmentAccessService = departmentAccessService;
    }

    /**
     * Return a {@link Page} of {@link AssetServiceRecordDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<AssetServiceRecordDTO> findByCriteria(AssetServiceRecordCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<AssetServiceRecord> specification = createSpecification(criteria);
        return assetServiceRecordRepository.findAll(specification, page).map(assetServiceRecordMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(AssetServiceRecordCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<AssetServiceRecord> specification = createSpecification(criteria);
        return assetServiceRecordRepository.count(specification);
    }

    /**
     * Function to convert {@link AssetServiceRecordCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<AssetServiceRecord> createSpecification(AssetServiceRecordCriteria criteria) {
        Specification<AssetServiceRecord> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), AssetServiceRecord_.id),
                buildRangeSpecification(criteria.getServiceDate(), AssetServiceRecord_.serviceDate),
                buildSpecification(criteria.getType(), AssetServiceRecord_.type),
                buildRangeSpecification(criteria.getCost(), AssetServiceRecord_.cost),
                buildRangeSpecification(criteria.getNextServiceDate(), AssetServiceRecord_.nextServiceDate),
                buildSpecification(criteria.getWarrantyClaim(), AssetServiceRecord_.warrantyClaim),
                buildSpecification(criteria.getAssetId(), root -> root.join(AssetServiceRecord_.asset, JoinType.LEFT).get(Asset_.id)),
                buildSpecification(criteria.getPerformedById(), root ->
                    root.join(AssetServiceRecord_.performedBy, JoinType.LEFT).get(Employee_.id)
                )
            );
        }
        return specification.and(departmentAccessService.assetServiceRecordScopeSpecification());
    }
}
