package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.AssetServiceRecord;
import com.mycompany.myapp.repository.AssetServiceRecordRepository;
import com.mycompany.myapp.service.dto.AssetServiceRecordDTO;
import com.mycompany.myapp.service.mapper.AssetServiceRecordMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.AssetServiceRecord}.
 */
@Service
@Transactional
public class AssetServiceRecordService {

    private static final Logger LOG = LoggerFactory.getLogger(AssetServiceRecordService.class);

    private final AssetServiceRecordRepository assetServiceRecordRepository;

    private final AssetServiceRecordMapper assetServiceRecordMapper;

    private final DepartmentAccessService departmentAccessService;

    public AssetServiceRecordService(
        AssetServiceRecordRepository assetServiceRecordRepository,
        AssetServiceRecordMapper assetServiceRecordMapper,
        DepartmentAccessService departmentAccessService
    ) {
        this.assetServiceRecordRepository = assetServiceRecordRepository;
        this.assetServiceRecordMapper = assetServiceRecordMapper;
        this.departmentAccessService = departmentAccessService;
    }

    /**
     * Save a assetServiceRecord.
     *
     * @param assetServiceRecordDTO the entity to save.
     * @return the persisted entity.
     */
    public AssetServiceRecordDTO save(AssetServiceRecordDTO assetServiceRecordDTO) {
        LOG.debug("Request to save AssetServiceRecord : {}", assetServiceRecordDTO);
        departmentAccessService.assertCanAccessAsset(assetServiceRecordDTO.getAsset().getId());
        AssetServiceRecord assetServiceRecord = assetServiceRecordMapper.toEntity(assetServiceRecordDTO);
        assetServiceRecord = assetServiceRecordRepository.save(assetServiceRecord);
        return assetServiceRecordMapper.toDto(assetServiceRecord);
    }

    /**
     * Update a assetServiceRecord.
     *
     * @param assetServiceRecordDTO the entity to save.
     * @return the persisted entity.
     */
    public AssetServiceRecordDTO update(AssetServiceRecordDTO assetServiceRecordDTO) {
        LOG.debug("Request to update AssetServiceRecord : {}", assetServiceRecordDTO);
        departmentAccessService.assertCanAccessAssetServiceRecord(assetServiceRecordDTO.getId());
        departmentAccessService.assertCanAccessAsset(assetServiceRecordDTO.getAsset().getId());
        AssetServiceRecord assetServiceRecord = assetServiceRecordMapper.toEntity(assetServiceRecordDTO);
        assetServiceRecord = assetServiceRecordRepository.save(assetServiceRecord);
        return assetServiceRecordMapper.toDto(assetServiceRecord);
    }

    /**
     * Partially update a assetServiceRecord.
     *
     * @param assetServiceRecordDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AssetServiceRecordDTO> partialUpdate(AssetServiceRecordDTO assetServiceRecordDTO) {
        LOG.debug("Request to partially update AssetServiceRecord : {}", assetServiceRecordDTO);

        return assetServiceRecordRepository
            .findById(assetServiceRecordDTO.getId())
            .map(existingAssetServiceRecord -> {
                departmentAccessService.assertCanAccessAssetServiceRecord(existingAssetServiceRecord.getId());
                if (assetServiceRecordDTO.getAsset() != null && assetServiceRecordDTO.getAsset().getId() != null) {
                    departmentAccessService.assertCanAccessAsset(assetServiceRecordDTO.getAsset().getId());
                }
                assetServiceRecordMapper.partialUpdate(existingAssetServiceRecord, assetServiceRecordDTO);

                return existingAssetServiceRecord;
            })
            .map(assetServiceRecordRepository::save)
            .map(assetServiceRecordMapper::toDto);
    }

    /**
     * Get all the assetServiceRecords with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<AssetServiceRecordDTO> findAllWithEagerRelationships(Pageable pageable) {
        return assetServiceRecordRepository.findAllWithEagerRelationships(pageable).map(assetServiceRecordMapper::toDto);
    }

    /**
     * Get one assetServiceRecord by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AssetServiceRecordDTO> findOne(Long id) {
        LOG.debug("Request to get AssetServiceRecord : {}", id);
        return assetServiceRecordRepository
            .findOneWithEagerRelationships(id)
            .filter(record -> departmentAccessService.canAccessAsset(record.getAsset().getId()))
            .map(assetServiceRecordMapper::toDto);
    }

    /**
     * Delete the assetServiceRecord by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete AssetServiceRecord : {}", id);
        departmentAccessService.assertCanAccessAssetServiceRecord(id);
        assetServiceRecordRepository.deleteById(id);
    }
}
