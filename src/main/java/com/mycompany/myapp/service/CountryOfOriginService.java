package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.CountryOfOrigin;
import com.mycompany.myapp.repository.CountryOfOriginRepository;
import com.mycompany.myapp.service.dto.CountryOfOriginDTO;
import com.mycompany.myapp.service.mapper.CountryOfOriginMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.CountryOfOrigin}.
 */
@Service
@Transactional
public class CountryOfOriginService {

    private static final Logger LOG = LoggerFactory.getLogger(CountryOfOriginService.class);

    private final CountryOfOriginRepository countryOfOriginRepository;

    private final CountryOfOriginMapper countryOfOriginMapper;

    public CountryOfOriginService(CountryOfOriginRepository countryOfOriginRepository, CountryOfOriginMapper countryOfOriginMapper) {
        this.countryOfOriginRepository = countryOfOriginRepository;
        this.countryOfOriginMapper = countryOfOriginMapper;
    }

    /**
     * Save a countryOfOrigin.
     *
     * @param countryOfOriginDTO the entity to save.
     * @return the persisted entity.
     */
    public CountryOfOriginDTO save(CountryOfOriginDTO countryOfOriginDTO) {
        LOG.debug("Request to save CountryOfOrigin : {}", countryOfOriginDTO);
        CountryOfOrigin countryOfOrigin = countryOfOriginMapper.toEntity(countryOfOriginDTO);
        countryOfOrigin = countryOfOriginRepository.save(countryOfOrigin);
        return countryOfOriginMapper.toDto(countryOfOrigin);
    }

    /**
     * Update a countryOfOrigin.
     *
     * @param countryOfOriginDTO the entity to save.
     * @return the persisted entity.
     */
    public CountryOfOriginDTO update(CountryOfOriginDTO countryOfOriginDTO) {
        LOG.debug("Request to update CountryOfOrigin : {}", countryOfOriginDTO);
        CountryOfOrigin countryOfOrigin = countryOfOriginMapper.toEntity(countryOfOriginDTO);
        countryOfOrigin = countryOfOriginRepository.save(countryOfOrigin);
        return countryOfOriginMapper.toDto(countryOfOrigin);
    }

    /**
     * Partially update a countryOfOrigin.
     *
     * @param countryOfOriginDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<CountryOfOriginDTO> partialUpdate(CountryOfOriginDTO countryOfOriginDTO) {
        LOG.debug("Request to partially update CountryOfOrigin : {}", countryOfOriginDTO);

        return countryOfOriginRepository
            .findById(countryOfOriginDTO.getId())
            .map(existingCountryOfOrigin -> {
                countryOfOriginMapper.partialUpdate(existingCountryOfOrigin, countryOfOriginDTO);

                return existingCountryOfOrigin;
            })
            .map(countryOfOriginRepository::save)
            .map(countryOfOriginMapper::toDto);
    }

    /**
     * Get one countryOfOrigin by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<CountryOfOriginDTO> findOne(Long id) {
        LOG.debug("Request to get CountryOfOrigin : {}", id);
        return countryOfOriginRepository.findById(id).map(countryOfOriginMapper::toDto);
    }

    /**
     * Delete the countryOfOrigin by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete CountryOfOrigin : {}", id);
        countryOfOriginRepository.deleteById(id);
    }
}
