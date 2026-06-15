package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.Asset;
import com.mycompany.myapp.repository.AssetRepository;
import com.mycompany.myapp.service.criteria.AssetCriteria;
import com.mycompany.myapp.service.dto.AssetDTO;
import com.mycompany.myapp.service.mapper.AssetMapper;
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
 * Service for executing complex queries for {@link Asset} entities in the database.
 * The main input is a {@link AssetCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link AssetDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class AssetQueryService extends QueryService<Asset> {

    private static final Logger LOG = LoggerFactory.getLogger(AssetQueryService.class);

    private final AssetRepository assetRepository;

    private final AssetMapper assetMapper;

    private final DepartmentAccessService departmentAccessService;

    public AssetQueryService(AssetRepository assetRepository, AssetMapper assetMapper, DepartmentAccessService departmentAccessService) {
        this.assetRepository = assetRepository;
        this.assetMapper = assetMapper;
        this.departmentAccessService = departmentAccessService;
    }

    /**
     * Return a {@link Page} of {@link AssetDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<AssetDTO> findByCriteria(AssetCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Asset> specification = createSpecification(criteria);
        return assetRepository.findAll(specification, page).map(assetMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(AssetCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Asset> specification = createSpecification(criteria);
        return assetRepository.count(specification);
    }

    /**
     * Function to convert {@link AssetCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Asset> createSpecification(AssetCriteria criteria) {
        Specification<Asset> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Asset_.id),
                buildStringSpecification(criteria.getCode(), Asset_.code),
                buildStringSpecification(criteria.getName(), Asset_.name),
                buildStringSpecification(criteria.getSerialNumber(), Asset_.serialNumber),
                buildStringSpecification(criteria.getModel(), Asset_.model),
                buildRangeSpecification(criteria.getPurchaseDate(), Asset_.purchaseDate),
                buildRangeSpecification(criteria.getWarrantyUntil(), Asset_.warrantyUntil),
                buildRangeSpecification(criteria.getOriginalCost(), Asset_.originalCost),
                buildRangeSpecification(criteria.getCurrentValue(), Asset_.currentValue),
                buildSpecification(criteria.getStatus(), Asset_.status),
                buildSpecification(criteria.getCategoryId(), root -> root.join(Asset_.category, JoinType.LEFT).get(AssetCategory_.id)),
                buildSpecification(criteria.getDepartmentId(), root -> root.join(Asset_.department, JoinType.LEFT).get(Department_.id)),
                buildSpecification(criteria.getLocationId(), root -> root.join(Asset_.location, JoinType.LEFT).get(Location_.id)),
                buildSpecification(criteria.getSupplierId(), root -> root.join(Asset_.supplier, JoinType.LEFT).get(Supplier_.id)),
                buildSpecification(criteria.getManufacturerId(), root -> root.join(Asset_.manufacturer, JoinType.LEFT).get(Manufacturer_.id)
                ),
                buildSpecification(criteria.getCountryOfOriginId(), root ->
                    root.join(Asset_.countryOfOrigin, JoinType.LEFT).get(CountryOfOrigin_.id)
                )
            );
        }
        return specification.and(departmentAccessService.assetDepartmentScopeSpecification());
    }
}
