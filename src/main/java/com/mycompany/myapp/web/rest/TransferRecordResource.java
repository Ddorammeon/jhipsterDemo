package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.repository.TransferRecordRepository;
import com.mycompany.myapp.service.TransferRecordQueryService;
import com.mycompany.myapp.service.TransferRecordService;
import com.mycompany.myapp.service.criteria.TransferRecordCriteria;
import com.mycompany.myapp.service.dto.TransferRecordDTO;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.TransferRecord}.
 */
@RestController
@RequestMapping("/api/transfer-records")
public class TransferRecordResource {

    private static final Logger LOG = LoggerFactory.getLogger(TransferRecordResource.class);

    private static final String ENTITY_NAME = "transferRecord";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TransferRecordService transferRecordService;

    private final TransferRecordRepository transferRecordRepository;

    private final TransferRecordQueryService transferRecordQueryService;

    public TransferRecordResource(
        TransferRecordService transferRecordService,
        TransferRecordRepository transferRecordRepository,
        TransferRecordQueryService transferRecordQueryService
    ) {
        this.transferRecordService = transferRecordService;
        this.transferRecordRepository = transferRecordRepository;
        this.transferRecordQueryService = transferRecordQueryService;
    }

    /**
     * {@code POST  /transfer-records} : Create a new transferRecord.
     *
     * @param transferRecordDTO the transferRecordDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new transferRecordDTO, or with status {@code 400 (Bad Request)} if the transferRecord has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<TransferRecordDTO> createTransferRecord(@Valid @RequestBody TransferRecordDTO transferRecordDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save TransferRecord : {}", transferRecordDTO);
        if (transferRecordDTO.getId() != null) {
            throw new BadRequestAlertException("A new transferRecord cannot already have an ID", ENTITY_NAME, "idexists");
        }
        transferRecordDTO = transferRecordService.save(transferRecordDTO);
        return ResponseEntity.created(new URI("/api/transfer-records/" + transferRecordDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, transferRecordDTO.getId().toString()))
            .body(transferRecordDTO);
    }

    /**
     * {@code PUT  /transfer-records/:id} : Updates an existing transferRecord.
     *
     * @param id the id of the transferRecordDTO to save.
     * @param transferRecordDTO the transferRecordDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated transferRecordDTO,
     * or with status {@code 400 (Bad Request)} if the transferRecordDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the transferRecordDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TransferRecordDTO> updateTransferRecord(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TransferRecordDTO transferRecordDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update TransferRecord : {}, {}", id, transferRecordDTO);
        if (transferRecordDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, transferRecordDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!transferRecordRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        transferRecordDTO = transferRecordService.update(transferRecordDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, transferRecordDTO.getId().toString()))
            .body(transferRecordDTO);
    }

    /**
     * {@code PATCH  /transfer-records/:id} : Partial updates given fields of an existing transferRecord, field will ignore if it is null
     *
     * @param id the id of the transferRecordDTO to save.
     * @param transferRecordDTO the transferRecordDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated transferRecordDTO,
     * or with status {@code 400 (Bad Request)} if the transferRecordDTO is not valid,
     * or with status {@code 404 (Not Found)} if the transferRecordDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the transferRecordDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TransferRecordDTO> partialUpdateTransferRecord(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TransferRecordDTO transferRecordDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update TransferRecord partially : {}, {}", id, transferRecordDTO);
        if (transferRecordDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, transferRecordDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!transferRecordRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<TransferRecordDTO> result = transferRecordService.partialUpdate(transferRecordDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, transferRecordDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /transfer-records} : get all the transferRecords.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of transferRecords in body.
     */
    @GetMapping("")
    public ResponseEntity<List<TransferRecordDTO>> getAllTransferRecords(
        TransferRecordCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get TransferRecords by criteria: {}", criteria);

        Page<TransferRecordDTO> page = transferRecordQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /transfer-records/count} : count all the transferRecords.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countTransferRecords(TransferRecordCriteria criteria) {
        LOG.debug("REST request to count TransferRecords by criteria: {}", criteria);
        return ResponseEntity.ok().body(transferRecordQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /transfer-records/:id} : get the "id" transferRecord.
     *
     * @param id the id of the transferRecordDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the transferRecordDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TransferRecordDTO> getTransferRecord(@PathVariable("id") Long id) {
        LOG.debug("REST request to get TransferRecord : {}", id);
        Optional<TransferRecordDTO> transferRecordDTO = transferRecordService.findOne(id);
        return ResponseUtil.wrapOrNotFound(transferRecordDTO);
    }

    /**
     * {@code DELETE  /transfer-records/:id} : delete the "id" transferRecord.
     *
     * @param id the id of the transferRecordDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransferRecord(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete TransferRecord : {}", id);
        transferRecordService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
