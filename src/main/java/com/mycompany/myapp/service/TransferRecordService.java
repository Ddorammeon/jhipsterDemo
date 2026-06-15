package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Asset;
import com.mycompany.myapp.domain.Department;
import com.mycompany.myapp.domain.TransferRecord;
import com.mycompany.myapp.repository.AssetRepository;
import com.mycompany.myapp.repository.DepartmentRepository;
import com.mycompany.myapp.repository.TransferRecordRepository;
import com.mycompany.myapp.service.dto.TransferRecordDTO;
import com.mycompany.myapp.service.mapper.TransferRecordMapper;
import com.mycompany.myapp.web.rest.errors.BadRequestAlertException;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.TransferRecord}.
 */
@Service
@Transactional
public class TransferRecordService {

    private static final Logger LOG = LoggerFactory.getLogger(TransferRecordService.class);
    private static final String ENTITY_NAME = "transferRecord";

    private final TransferRecordRepository transferRecordRepository;
    private final TransferRecordMapper transferRecordMapper;
    private final DepartmentAccessService departmentAccessService;
    private final AssetRepository assetRepository;
    private final DepartmentRepository departmentRepository;

    public TransferRecordService(
        TransferRecordRepository transferRecordRepository,
        TransferRecordMapper transferRecordMapper,
        DepartmentAccessService departmentAccessService,
        AssetRepository assetRepository,
        DepartmentRepository departmentRepository
    ) {
        this.transferRecordRepository = transferRecordRepository;
        this.transferRecordMapper = transferRecordMapper;
        this.departmentAccessService = departmentAccessService;
        this.assetRepository = assetRepository;
        this.departmentRepository = departmentRepository;
    }

    public TransferRecordDTO save(TransferRecordDTO transferRecordDTO) {
        LOG.debug("Request to save TransferRecord : {}", transferRecordDTO);
        departmentAccessService.assertCanAccessAsset(transferRecordDTO.getAsset().getId());
        departmentAccessService.assertCanAccessDepartment(transferRecordDTO.getFromDepartment().getId());
        departmentAccessService.assertCanAccessDepartment(transferRecordDTO.getToDepartment().getId());
        validateFromDepartmentMatchesAsset(transferRecordDTO);
        TransferRecord transferRecord = transferRecordMapper.toEntity(transferRecordDTO);
        transferRecord = transferRecordRepository.save(transferRecord);
        updateAssetDepartment(transferRecordDTO);
        return transferRecordMapper.toDto(transferRecord);
    }

    public TransferRecordDTO update(TransferRecordDTO transferRecordDTO) {
        LOG.debug("Request to update TransferRecord : {}", transferRecordDTO);
        departmentAccessService.assertCanAccessTransferRecord(transferRecordDTO.getId());
        departmentAccessService.assertCanAccessAsset(transferRecordDTO.getAsset().getId());
        departmentAccessService.assertCanAccessDepartment(transferRecordDTO.getFromDepartment().getId());
        departmentAccessService.assertCanAccessDepartment(transferRecordDTO.getToDepartment().getId());
        validateFromDepartmentMatchesAsset(transferRecordDTO);
        TransferRecord transferRecord = transferRecordMapper.toEntity(transferRecordDTO);
        transferRecord = transferRecordRepository.save(transferRecord);
        updateAssetDepartment(transferRecordDTO);
        return transferRecordMapper.toDto(transferRecord);
    }

    public Optional<TransferRecordDTO> partialUpdate(TransferRecordDTO transferRecordDTO) {
        LOG.debug("Request to partially update TransferRecord : {}", transferRecordDTO);

        return transferRecordRepository
            .findById(transferRecordDTO.getId())
            .map(existingTransferRecord -> {
                departmentAccessService.assertCanAccessTransferRecord(existingTransferRecord.getId());
                if (transferRecordDTO.getAsset() != null && transferRecordDTO.getAsset().getId() != null) {
                    departmentAccessService.assertCanAccessAsset(transferRecordDTO.getAsset().getId());
                }
                if (transferRecordDTO.getFromDepartment() != null && transferRecordDTO.getFromDepartment().getId() != null) {
                    departmentAccessService.assertCanAccessDepartment(transferRecordDTO.getFromDepartment().getId());
                }
                if (transferRecordDTO.getToDepartment() != null && transferRecordDTO.getToDepartment().getId() != null) {
                    departmentAccessService.assertCanAccessDepartment(transferRecordDTO.getToDepartment().getId());
                }
                transferRecordMapper.partialUpdate(existingTransferRecord, transferRecordDTO);

                return existingTransferRecord;
            })
            .map(transferRecordRepository::save)
            .map(saved -> {
                TransferRecordDTO dto = transferRecordMapper.toDto(saved);
                if (dto.getToDepartment() != null && dto.getToDepartment().getId() != null) {
                    updateAssetDepartment(dto);
                }
                return dto;
            });
    }

    public Page<TransferRecordDTO> findAllWithEagerRelationships(Pageable pageable) {
        return transferRecordRepository.findAllWithEagerRelationships(pageable).map(transferRecordMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<TransferRecordDTO> findOne(Long id) {
        LOG.debug("Request to get TransferRecord : {}", id);
        return transferRecordRepository
            .findOneWithEagerRelationships(id)
            .filter(departmentAccessService::canAccessTransferRecord)
            .map(transferRecordMapper::toDto);
    }

    public void delete(Long id) {
        LOG.debug("Request to delete TransferRecord : {}", id);
        departmentAccessService.assertCanAccessTransferRecord(id);
        transferRecordRepository.deleteById(id);
    }

    private void validateFromDepartmentMatchesAsset(TransferRecordDTO transferRecordDTO) {
        Asset asset = assetRepository
            .findById(transferRecordDTO.getAsset().getId())
            .orElseThrow(() -> new BadRequestAlertException("Asset not found", "asset", "idnotfound"));

        if (
            asset.getDepartment() != null && !Objects.equals(asset.getDepartment().getId(), transferRecordDTO.getFromDepartment().getId())
        ) {
            throw new BadRequestAlertException(
                "From department must match the asset's current using department",
                ENTITY_NAME,
                "fromdepartmentmismatch"
            );
        }
    }

    private void updateAssetDepartment(TransferRecordDTO transferRecordDTO) {
        Asset asset = assetRepository
            .findById(transferRecordDTO.getAsset().getId())
            .orElseThrow(() -> new BadRequestAlertException("Asset not found", "asset", "idnotfound"));
        Department toDepartment = departmentRepository
            .findById(transferRecordDTO.getToDepartment().getId())
            .orElseThrow(() -> new BadRequestAlertException("Department not found", "department", "idnotfound"));
        asset.setDepartment(toDepartment);
        assetRepository.save(asset);
        LOG.debug("Updated asset {} department to {}", asset.getCode(), toDepartment.getName());
    }
}
