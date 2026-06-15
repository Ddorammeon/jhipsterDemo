package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Asset;
import com.mycompany.myapp.repository.AssetRepository;
import com.mycompany.myapp.service.dto.AssetDTO;
import com.mycompany.myapp.service.mapper.AssetMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Asset}.
 */
@Service
@Transactional
public class AssetService {

    private static final Logger LOG = LoggerFactory.getLogger(AssetService.class);

    private final AssetRepository assetRepository;

    private final AssetMapper assetMapper;

    private final DepartmentAccessService departmentAccessService;

    public AssetService(AssetRepository assetRepository, AssetMapper assetMapper, DepartmentAccessService departmentAccessService) {
        this.assetRepository = assetRepository;
        this.assetMapper = assetMapper;
        this.departmentAccessService = departmentAccessService;
    }

    /**
     * Save a asset.
     *
     * @param assetDTO the entity to save.
     * @return the persisted entity.
     */
    public AssetDTO save(AssetDTO assetDTO) {
        LOG.debug("Request to save Asset : {}", assetDTO);
        departmentAccessService.assertCanAccessDepartment(assetDTO.getDepartment().getId());
        if (assetDTO.getManagingDepartment() != null && assetDTO.getManagingDepartment().getId() != null) {
            departmentAccessService.assertCanAccessDepartment(assetDTO.getManagingDepartment().getId());
        }
        Asset asset = assetMapper.toEntity(assetDTO);
        asset = assetRepository.save(asset);
        return assetMapper.toDto(asset);
    }

    /**
     * Update a asset.
     *
     * @param assetDTO the entity to save.
     * @return the persisted entity.
     */
    public AssetDTO update(AssetDTO assetDTO) {
        LOG.debug("Request to update Asset : {}", assetDTO);
        departmentAccessService.assertCanAccessAsset(assetDTO.getId());
        departmentAccessService.assertCanAccessDepartment(assetDTO.getDepartment().getId());
        if (assetDTO.getManagingDepartment() != null && assetDTO.getManagingDepartment().getId() != null) {
            departmentAccessService.assertCanAccessDepartment(assetDTO.getManagingDepartment().getId());
        }
        Asset asset = assetMapper.toEntity(assetDTO);
        asset = assetRepository.save(asset);
        return assetMapper.toDto(asset);
    }

    /**
     * Partially update a asset.
     *
     * @param assetDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AssetDTO> partialUpdate(AssetDTO assetDTO) {
        LOG.debug("Request to partially update Asset : {}", assetDTO);

        return assetRepository
            .findById(assetDTO.getId())
            .map(existingAsset -> {
                departmentAccessService.assertCanAccessAsset(existingAsset.getId());
                if (assetDTO.getDepartment() != null && assetDTO.getDepartment().getId() != null) {
                    departmentAccessService.assertCanAccessDepartment(assetDTO.getDepartment().getId());
                }
                assetMapper.partialUpdate(existingAsset, assetDTO);

                return existingAsset;
            })
            .map(assetRepository::save)
            .map(assetMapper::toDto);
    }

    /**
     * Get all the assets with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<AssetDTO> findAllWithEagerRelationships(Pageable pageable) {
        return assetRepository.findAllWithEagerRelationships(pageable).map(assetMapper::toDto);
    }

    /**
     * Get one asset by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AssetDTO> findOne(Long id) {
        LOG.debug("Request to get Asset : {}", id);
        return assetRepository
            .findOneWithEagerRelationships(id)
            .filter(asset -> departmentAccessService.canAccessDepartment(asset.getDepartment().getId()))
            .map(assetMapper::toDto);
    }

    /**
     * Delete the asset by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Asset : {}", id);
        departmentAccessService.assertCanAccessAsset(id);
        assetRepository.deleteById(id);
    }
}
