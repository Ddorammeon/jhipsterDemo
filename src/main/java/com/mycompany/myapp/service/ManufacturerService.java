package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Manufacturer;
import com.mycompany.myapp.repository.ManufacturerRepository;
import com.mycompany.myapp.service.dto.ManufacturerDTO;
import com.mycompany.myapp.service.mapper.ManufacturerMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Manufacturer}.
 */
@Service
@Transactional
public class ManufacturerService {

    private static final Logger LOG = LoggerFactory.getLogger(ManufacturerService.class);

    private final ManufacturerRepository manufacturerRepository;

    private final ManufacturerMapper manufacturerMapper;

    public ManufacturerService(ManufacturerRepository manufacturerRepository, ManufacturerMapper manufacturerMapper) {
        this.manufacturerRepository = manufacturerRepository;
        this.manufacturerMapper = manufacturerMapper;
    }

    /**
     * Save a manufacturer.
     *
     * @param manufacturerDTO the entity to save.
     * @return the persisted entity.
     */
    public ManufacturerDTO save(ManufacturerDTO manufacturerDTO) {
        LOG.debug("Request to save Manufacturer : {}", manufacturerDTO);
        Manufacturer manufacturer = manufacturerMapper.toEntity(manufacturerDTO);
        manufacturer = manufacturerRepository.save(manufacturer);
        return manufacturerMapper.toDto(manufacturer);
    }

    /**
     * Update a manufacturer.
     *
     * @param manufacturerDTO the entity to save.
     * @return the persisted entity.
     */
    public ManufacturerDTO update(ManufacturerDTO manufacturerDTO) {
        LOG.debug("Request to update Manufacturer : {}", manufacturerDTO);
        Manufacturer manufacturer = manufacturerMapper.toEntity(manufacturerDTO);
        manufacturer = manufacturerRepository.save(manufacturer);
        return manufacturerMapper.toDto(manufacturer);
    }

    /**
     * Partially update a manufacturer.
     *
     * @param manufacturerDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ManufacturerDTO> partialUpdate(ManufacturerDTO manufacturerDTO) {
        LOG.debug("Request to partially update Manufacturer : {}", manufacturerDTO);

        return manufacturerRepository
            .findById(manufacturerDTO.getId())
            .map(existingManufacturer -> {
                manufacturerMapper.partialUpdate(existingManufacturer, manufacturerDTO);

                return existingManufacturer;
            })
            .map(manufacturerRepository::save)
            .map(manufacturerMapper::toDto);
    }

    /**
     * Get one manufacturer by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ManufacturerDTO> findOne(Long id) {
        LOG.debug("Request to get Manufacturer : {}", id);
        return manufacturerRepository.findById(id).map(manufacturerMapper::toDto);
    }

    /**
     * Delete the manufacturer by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Manufacturer : {}", id);
        manufacturerRepository.deleteById(id);
    }
}
