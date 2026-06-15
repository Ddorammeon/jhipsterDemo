package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.TransferRecord;
import com.mycompany.myapp.repository.TransferRecordRepository;
import com.mycompany.myapp.service.dto.TransferRecordDTO;
import com.mycompany.myapp.service.mapper.TransferRecordMapper;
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

    private final TransferRecordRepository transferRecordRepository;

    private final TransferRecordMapper transferRecordMapper;

    public TransferRecordService(TransferRecordRepository transferRecordRepository, TransferRecordMapper transferRecordMapper) {
        this.transferRecordRepository = transferRecordRepository;
        this.transferRecordMapper = transferRecordMapper;
    }

    /**
     * Save a transferRecord.
     *
     * @param transferRecordDTO the entity to save.
     * @return the persisted entity.
     */
    public TransferRecordDTO save(TransferRecordDTO transferRecordDTO) {
        LOG.debug("Request to save TransferRecord : {}", transferRecordDTO);
        TransferRecord transferRecord = transferRecordMapper.toEntity(transferRecordDTO);
        transferRecord = transferRecordRepository.save(transferRecord);
        return transferRecordMapper.toDto(transferRecord);
    }

    /**
     * Update a transferRecord.
     *
     * @param transferRecordDTO the entity to save.
     * @return the persisted entity.
     */
    public TransferRecordDTO update(TransferRecordDTO transferRecordDTO) {
        LOG.debug("Request to update TransferRecord : {}", transferRecordDTO);
        TransferRecord transferRecord = transferRecordMapper.toEntity(transferRecordDTO);
        transferRecord = transferRecordRepository.save(transferRecord);
        return transferRecordMapper.toDto(transferRecord);
    }

    /**
     * Partially update a transferRecord.
     *
     * @param transferRecordDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<TransferRecordDTO> partialUpdate(TransferRecordDTO transferRecordDTO) {
        LOG.debug("Request to partially update TransferRecord : {}", transferRecordDTO);

        return transferRecordRepository
            .findById(transferRecordDTO.getId())
            .map(existingTransferRecord -> {
                transferRecordMapper.partialUpdate(existingTransferRecord, transferRecordDTO);

                return existingTransferRecord;
            })
            .map(transferRecordRepository::save)
            .map(transferRecordMapper::toDto);
    }

    /**
     * Get all the transferRecords with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<TransferRecordDTO> findAllWithEagerRelationships(Pageable pageable) {
        return transferRecordRepository.findAllWithEagerRelationships(pageable).map(transferRecordMapper::toDto);
    }

    /**
     * Get one transferRecord by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<TransferRecordDTO> findOne(Long id) {
        LOG.debug("Request to get TransferRecord : {}", id);
        return transferRecordRepository.findOneWithEagerRelationships(id).map(transferRecordMapper::toDto);
    }

    /**
     * Delete the transferRecord by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete TransferRecord : {}", id);
        transferRecordRepository.deleteById(id);
    }
}
