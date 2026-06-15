package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.AssetCategory;
import com.mycompany.myapp.repository.AssetCategoryRepository;
import com.mycompany.myapp.service.dto.AssetCategoryDTO;
import com.mycompany.myapp.service.mapper.AssetCategoryMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.AssetCategory}.
 */
@Service
@Transactional
public class AssetCategoryService {

    private static final Logger LOG = LoggerFactory.getLogger(AssetCategoryService.class);

    private final AssetCategoryRepository assetCategoryRepository;

    private final AssetCategoryMapper assetCategoryMapper;

    public AssetCategoryService(AssetCategoryRepository assetCategoryRepository, AssetCategoryMapper assetCategoryMapper) {
        this.assetCategoryRepository = assetCategoryRepository;
        this.assetCategoryMapper = assetCategoryMapper;
    }

    /**
     * Save a assetCategory.
     *
     * @param assetCategoryDTO the entity to save.
     * @return the persisted entity.
     */
    public AssetCategoryDTO save(AssetCategoryDTO assetCategoryDTO) {
        LOG.debug("Request to save AssetCategory : {}", assetCategoryDTO);
        AssetCategory assetCategory = assetCategoryMapper.toEntity(assetCategoryDTO);
        assetCategory = assetCategoryRepository.save(assetCategory);
        return assetCategoryMapper.toDto(assetCategory);
    }

    /**
     * Update a assetCategory.
     *
     * @param assetCategoryDTO the entity to save.
     * @return the persisted entity.
     */
    public AssetCategoryDTO update(AssetCategoryDTO assetCategoryDTO) {
        LOG.debug("Request to update AssetCategory : {}", assetCategoryDTO);
        AssetCategory assetCategory = assetCategoryMapper.toEntity(assetCategoryDTO);
        assetCategory = assetCategoryRepository.save(assetCategory);
        return assetCategoryMapper.toDto(assetCategory);
    }

    /**
     * Partially update a assetCategory.
     *
     * @param assetCategoryDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AssetCategoryDTO> partialUpdate(AssetCategoryDTO assetCategoryDTO) {
        LOG.debug("Request to partially update AssetCategory : {}", assetCategoryDTO);

        return assetCategoryRepository
            .findById(assetCategoryDTO.getId())
            .map(existingAssetCategory -> {
                assetCategoryMapper.partialUpdate(existingAssetCategory, assetCategoryDTO);

                return existingAssetCategory;
            })
            .map(assetCategoryRepository::save)
            .map(assetCategoryMapper::toDto);
    }

    /**
     * Get one assetCategory by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AssetCategoryDTO> findOne(Long id) {
        LOG.debug("Request to get AssetCategory : {}", id);
        return assetCategoryRepository.findById(id).map(assetCategoryMapper::toDto);
    }

    /**
     * Delete the assetCategory by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete AssetCategory : {}", id);
        assetCategoryRepository.deleteById(id);
    }
}
