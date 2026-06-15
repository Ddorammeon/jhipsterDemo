package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.InventoryCheck;
import com.mycompany.myapp.repository.InventoryCheckRepository;
import com.mycompany.myapp.service.dto.InventoryCheckDTO;
import com.mycompany.myapp.service.mapper.InventoryCheckMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.InventoryCheck}.
 */
@Service
@Transactional
public class InventoryCheckService {

    private static final Logger LOG = LoggerFactory.getLogger(InventoryCheckService.class);

    private final InventoryCheckRepository inventoryCheckRepository;

    private final InventoryCheckMapper inventoryCheckMapper;

    private final DepartmentAccessService departmentAccessService;

    public InventoryCheckService(
        InventoryCheckRepository inventoryCheckRepository,
        InventoryCheckMapper inventoryCheckMapper,
        DepartmentAccessService departmentAccessService
    ) {
        this.inventoryCheckRepository = inventoryCheckRepository;
        this.inventoryCheckMapper = inventoryCheckMapper;
        this.departmentAccessService = departmentAccessService;
    }

    /**
     * Save a inventoryCheck.
     *
     * @param inventoryCheckDTO the entity to save.
     * @return the persisted entity.
     */
    public InventoryCheckDTO save(InventoryCheckDTO inventoryCheckDTO) {
        LOG.debug("Request to save InventoryCheck : {}", inventoryCheckDTO);
        departmentAccessService.assertCanAccessAsset(inventoryCheckDTO.getAsset().getId());
        departmentAccessService.assertCanAccessDepartment(inventoryCheckDTO.getDepartment().getId());
        InventoryCheck inventoryCheck = inventoryCheckMapper.toEntity(inventoryCheckDTO);
        inventoryCheck = inventoryCheckRepository.save(inventoryCheck);
        return inventoryCheckMapper.toDto(inventoryCheck);
    }

    /**
     * Update a inventoryCheck.
     *
     * @param inventoryCheckDTO the entity to save.
     * @return the persisted entity.
     */
    public InventoryCheckDTO update(InventoryCheckDTO inventoryCheckDTO) {
        LOG.debug("Request to update InventoryCheck : {}", inventoryCheckDTO);
        departmentAccessService.assertCanAccessInventoryCheck(inventoryCheckDTO.getId());
        departmentAccessService.assertCanAccessAsset(inventoryCheckDTO.getAsset().getId());
        departmentAccessService.assertCanAccessDepartment(inventoryCheckDTO.getDepartment().getId());
        InventoryCheck inventoryCheck = inventoryCheckMapper.toEntity(inventoryCheckDTO);
        inventoryCheck = inventoryCheckRepository.save(inventoryCheck);
        return inventoryCheckMapper.toDto(inventoryCheck);
    }

    /**
     * Partially update a inventoryCheck.
     *
     * @param inventoryCheckDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<InventoryCheckDTO> partialUpdate(InventoryCheckDTO inventoryCheckDTO) {
        LOG.debug("Request to partially update InventoryCheck : {}", inventoryCheckDTO);

        return inventoryCheckRepository
            .findById(inventoryCheckDTO.getId())
            .map(existingInventoryCheck -> {
                departmentAccessService.assertCanAccessInventoryCheck(existingInventoryCheck.getId());
                if (inventoryCheckDTO.getAsset() != null && inventoryCheckDTO.getAsset().getId() != null) {
                    departmentAccessService.assertCanAccessAsset(inventoryCheckDTO.getAsset().getId());
                }
                if (inventoryCheckDTO.getDepartment() != null && inventoryCheckDTO.getDepartment().getId() != null) {
                    departmentAccessService.assertCanAccessDepartment(inventoryCheckDTO.getDepartment().getId());
                }
                inventoryCheckMapper.partialUpdate(existingInventoryCheck, inventoryCheckDTO);

                return existingInventoryCheck;
            })
            .map(inventoryCheckRepository::save)
            .map(inventoryCheckMapper::toDto);
    }

    /**
     * Get all the inventoryChecks with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<InventoryCheckDTO> findAllWithEagerRelationships(Pageable pageable) {
        return inventoryCheckRepository.findAllWithEagerRelationships(pageable).map(inventoryCheckMapper::toDto);
    }

    /**
     * Get one inventoryCheck by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<InventoryCheckDTO> findOne(Long id) {
        LOG.debug("Request to get InventoryCheck : {}", id);
        return inventoryCheckRepository
            .findOneWithEagerRelationships(id)
            .filter(departmentAccessService::canAccessInventoryCheck)
            .map(inventoryCheckMapper::toDto);
    }

    /**
     * Delete the inventoryCheck by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete InventoryCheck : {}", id);
        departmentAccessService.assertCanAccessInventoryCheck(id);
        inventoryCheckRepository.deleteById(id);
    }
}
