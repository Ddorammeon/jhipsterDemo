package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.repository.AssetServiceRecordRepository;
import com.mycompany.myapp.service.AssetServiceRecordQueryService;
import com.mycompany.myapp.service.AssetServiceRecordService;
import com.mycompany.myapp.service.criteria.AssetServiceRecordCriteria;
import com.mycompany.myapp.service.dto.AssetServiceRecordDTO;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycompany.myapp.domain.AssetServiceRecord}.
 */
@RestController
@RequestMapping("/api/asset-service-records")
public class AssetServiceRecordResource {

    private static final Logger LOG = LoggerFactory.getLogger(AssetServiceRecordResource.class);

    private static final String ENTITY_NAME = "assetServiceRecord";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final AssetServiceRecordService assetServiceRecordService;

    private final AssetServiceRecordRepository assetServiceRecordRepository;

    private final AssetServiceRecordQueryService assetServiceRecordQueryService;

    public AssetServiceRecordResource(
        AssetServiceRecordService assetServiceRecordService,
        AssetServiceRecordRepository assetServiceRecordRepository,
        AssetServiceRecordQueryService assetServiceRecordQueryService
    ) {
        this.assetServiceRecordService = assetServiceRecordService;
        this.assetServiceRecordRepository = assetServiceRecordRepository;
        this.assetServiceRecordQueryService = assetServiceRecordQueryService;
    }

    /**
     * {@code POST  /asset-service-records} : Create a new assetServiceRecord.
     *
     * @param assetServiceRecordDTO the assetServiceRecordDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new assetServiceRecordDTO, or with status {@code 400 (Bad Request)} if the assetServiceRecord has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<AssetServiceRecordDTO> createAssetServiceRecord(@Valid @RequestBody AssetServiceRecordDTO assetServiceRecordDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save AssetServiceRecord : {}", assetServiceRecordDTO);
        if (assetServiceRecordDTO.getId() != null) {
            throw new BadRequestAlertException("A new assetServiceRecord cannot already have an ID", ENTITY_NAME, "idexists");
        }
        assetServiceRecordDTO = assetServiceRecordService.save(assetServiceRecordDTO);
        return ResponseEntity.created(new URI("/api/asset-service-records/" + assetServiceRecordDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, assetServiceRecordDTO.getId().toString()))
            .body(assetServiceRecordDTO);
    }

    /**
     * {@code PUT  /asset-service-records/:id} : Updates an existing assetServiceRecord.
     *
     * @param id the id of the assetServiceRecordDTO to save.
     * @param assetServiceRecordDTO the assetServiceRecordDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated assetServiceRecordDTO,
     * or with status {@code 400 (Bad Request)} if the assetServiceRecordDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the assetServiceRecordDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AssetServiceRecordDTO> updateAssetServiceRecord(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody AssetServiceRecordDTO assetServiceRecordDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update AssetServiceRecord : {}, {}", id, assetServiceRecordDTO);
        if (assetServiceRecordDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, assetServiceRecordDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!assetServiceRecordRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        assetServiceRecordDTO = assetServiceRecordService.update(assetServiceRecordDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, assetServiceRecordDTO.getId().toString()))
            .body(assetServiceRecordDTO);
    }

    /**
     * {@code PATCH  /asset-service-records/:id} : Partial updates given fields of an existing assetServiceRecord, field will ignore if it is null
     *
     * @param id the id of the assetServiceRecordDTO to save.
     * @param assetServiceRecordDTO the assetServiceRecordDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated assetServiceRecordDTO,
     * or with status {@code 400 (Bad Request)} if the assetServiceRecordDTO is not valid,
     * or with status {@code 404 (Not Found)} if the assetServiceRecordDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the assetServiceRecordDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<AssetServiceRecordDTO> partialUpdateAssetServiceRecord(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody AssetServiceRecordDTO assetServiceRecordDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update AssetServiceRecord partially : {}, {}", id, assetServiceRecordDTO);
        if (assetServiceRecordDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, assetServiceRecordDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!assetServiceRecordRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<AssetServiceRecordDTO> result = assetServiceRecordService.partialUpdate(assetServiceRecordDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, assetServiceRecordDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /asset-service-records} : get all the assetServiceRecords.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of assetServiceRecords in body.
     */
    @GetMapping("")
    public ResponseEntity<List<AssetServiceRecordDTO>> getAllAssetServiceRecords(
        AssetServiceRecordCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get AssetServiceRecords by criteria: {}", criteria);

        Page<AssetServiceRecordDTO> page = assetServiceRecordQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /asset-service-records/count} : count all the assetServiceRecords.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countAssetServiceRecords(AssetServiceRecordCriteria criteria) {
        LOG.debug("REST request to count AssetServiceRecords by criteria: {}", criteria);
        return ResponseEntity.ok().body(assetServiceRecordQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /asset-service-records/:id} : get the "id" assetServiceRecord.
     *
     * @param id the id of the assetServiceRecordDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the assetServiceRecordDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AssetServiceRecordDTO> getAssetServiceRecord(@PathVariable("id") Long id) {
        LOG.debug("REST request to get AssetServiceRecord : {}", id);
        Optional<AssetServiceRecordDTO> assetServiceRecordDTO = assetServiceRecordService.findOne(id);
        return ResponseUtil.wrapOrNotFound(assetServiceRecordDTO);
    }

    /**
     * {@code DELETE  /asset-service-records/:id} : delete the "id" assetServiceRecord.
     *
     * @param id the id of the assetServiceRecordDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAssetServiceRecord(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete AssetServiceRecord : {}", id);
        assetServiceRecordService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
