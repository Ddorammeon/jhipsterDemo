package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.repository.CountryOfOriginRepository;
import com.mycompany.myapp.service.CountryOfOriginQueryService;
import com.mycompany.myapp.service.CountryOfOriginService;
import com.mycompany.myapp.service.criteria.CountryOfOriginCriteria;
import com.mycompany.myapp.service.dto.CountryOfOriginDTO;
import com.mycompany.myapp.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycompany.myapp.domain.CountryOfOrigin}.
 */
@RestController
@RequestMapping("/api/country-of-origins")
public class CountryOfOriginResource {

    private static final Logger LOG = LoggerFactory.getLogger(CountryOfOriginResource.class);

    private static final String ENTITY_NAME = "countryOfOrigin";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final CountryOfOriginService countryOfOriginService;

    private final CountryOfOriginRepository countryOfOriginRepository;

    private final CountryOfOriginQueryService countryOfOriginQueryService;

    public CountryOfOriginResource(
        CountryOfOriginService countryOfOriginService,
        CountryOfOriginRepository countryOfOriginRepository,
        CountryOfOriginQueryService countryOfOriginQueryService
    ) {
        this.countryOfOriginService = countryOfOriginService;
        this.countryOfOriginRepository = countryOfOriginRepository;
        this.countryOfOriginQueryService = countryOfOriginQueryService;
    }

    /**
     * {@code POST  /country-of-origins} : Create a new countryOfOrigin.
     *
     * @param countryOfOriginDTO the countryOfOriginDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new countryOfOriginDTO, or with status {@code 400 (Bad Request)} if the countryOfOrigin has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<CountryOfOriginDTO> createCountryOfOrigin(@Valid @RequestBody CountryOfOriginDTO countryOfOriginDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save CountryOfOrigin : {}", countryOfOriginDTO);
        if (countryOfOriginDTO.getId() != null) {
            throw new BadRequestAlertException("A new countryOfOrigin cannot already have an ID", ENTITY_NAME, "idexists");
        }
        countryOfOriginDTO = countryOfOriginService.save(countryOfOriginDTO);
        return ResponseEntity.created(new URI("/api/country-of-origins/" + countryOfOriginDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, countryOfOriginDTO.getId().toString()))
            .body(countryOfOriginDTO);
    }

    /**
     * {@code PUT  /country-of-origins/:id} : Updates an existing countryOfOrigin.
     *
     * @param id the id of the countryOfOriginDTO to save.
     * @param countryOfOriginDTO the countryOfOriginDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated countryOfOriginDTO,
     * or with status {@code 400 (Bad Request)} if the countryOfOriginDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the countryOfOriginDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CountryOfOriginDTO> updateCountryOfOrigin(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody CountryOfOriginDTO countryOfOriginDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update CountryOfOrigin : {}, {}", id, countryOfOriginDTO);
        if (countryOfOriginDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, countryOfOriginDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!countryOfOriginRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        countryOfOriginDTO = countryOfOriginService.update(countryOfOriginDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, countryOfOriginDTO.getId().toString()))
            .body(countryOfOriginDTO);
    }

    /**
     * {@code PATCH  /country-of-origins/:id} : Partial updates given fields of an existing countryOfOrigin, field will ignore if it is null
     *
     * @param id the id of the countryOfOriginDTO to save.
     * @param countryOfOriginDTO the countryOfOriginDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated countryOfOriginDTO,
     * or with status {@code 400 (Bad Request)} if the countryOfOriginDTO is not valid,
     * or with status {@code 404 (Not Found)} if the countryOfOriginDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the countryOfOriginDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<CountryOfOriginDTO> partialUpdateCountryOfOrigin(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody CountryOfOriginDTO countryOfOriginDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update CountryOfOrigin partially : {}, {}", id, countryOfOriginDTO);
        if (countryOfOriginDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, countryOfOriginDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!countryOfOriginRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<CountryOfOriginDTO> result = countryOfOriginService.partialUpdate(countryOfOriginDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, countryOfOriginDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /country-of-origins} : get all the countryOfOrigins.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of countryOfOrigins in body.
     */
    @GetMapping("")
    public ResponseEntity<List<CountryOfOriginDTO>> getAllCountryOfOrigins(CountryOfOriginCriteria criteria) {
        LOG.debug("REST request to get CountryOfOrigins by criteria: {}", criteria);

        List<CountryOfOriginDTO> entityList = countryOfOriginQueryService.findByCriteria(criteria);
        return ResponseEntity.ok().body(entityList);
    }

    /**
     * {@code GET  /country-of-origins/count} : count all the countryOfOrigins.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countCountryOfOrigins(CountryOfOriginCriteria criteria) {
        LOG.debug("REST request to count CountryOfOrigins by criteria: {}", criteria);
        return ResponseEntity.ok().body(countryOfOriginQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /country-of-origins/:id} : get the "id" countryOfOrigin.
     *
     * @param id the id of the countryOfOriginDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the countryOfOriginDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CountryOfOriginDTO> getCountryOfOrigin(@PathVariable("id") Long id) {
        LOG.debug("REST request to get CountryOfOrigin : {}", id);
        Optional<CountryOfOriginDTO> countryOfOriginDTO = countryOfOriginService.findOne(id);
        return ResponseUtil.wrapOrNotFound(countryOfOriginDTO);
    }

    /**
     * {@code DELETE  /country-of-origins/:id} : delete the "id" countryOfOrigin.
     *
     * @param id the id of the countryOfOriginDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCountryOfOrigin(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete CountryOfOrigin : {}", id);
        countryOfOriginService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
