package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.repository.InventoryCheckRepository;
import com.mycompany.myapp.service.InventoryCheckQueryService;
import com.mycompany.myapp.service.InventoryCheckService;
import com.mycompany.myapp.service.criteria.InventoryCheckCriteria;
import com.mycompany.myapp.service.dto.InventoryCheckDTO;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.InventoryCheck}.
 */
@RestController
@RequestMapping("/api/inventory-checks")
public class InventoryCheckResource {

    private static final Logger LOG = LoggerFactory.getLogger(InventoryCheckResource.class);

    private static final String ENTITY_NAME = "inventoryCheck";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final InventoryCheckService inventoryCheckService;

    private final InventoryCheckRepository inventoryCheckRepository;

    private final InventoryCheckQueryService inventoryCheckQueryService;

    public InventoryCheckResource(
        InventoryCheckService inventoryCheckService,
        InventoryCheckRepository inventoryCheckRepository,
        InventoryCheckQueryService inventoryCheckQueryService
    ) {
        this.inventoryCheckService = inventoryCheckService;
        this.inventoryCheckRepository = inventoryCheckRepository;
        this.inventoryCheckQueryService = inventoryCheckQueryService;
    }

    /**
     * {@code POST  /inventory-checks} : Create a new inventoryCheck.
     *
     * @param inventoryCheckDTO the inventoryCheckDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new inventoryCheckDTO, or with status {@code 400 (Bad Request)} if the inventoryCheck has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<InventoryCheckDTO> createInventoryCheck(@Valid @RequestBody InventoryCheckDTO inventoryCheckDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save InventoryCheck : {}", inventoryCheckDTO);
        if (inventoryCheckDTO.getId() != null) {
            throw new BadRequestAlertException("A new inventoryCheck cannot already have an ID", ENTITY_NAME, "idexists");
        }
        inventoryCheckDTO = inventoryCheckService.save(inventoryCheckDTO);
        return ResponseEntity.created(new URI("/api/inventory-checks/" + inventoryCheckDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, inventoryCheckDTO.getId().toString()))
            .body(inventoryCheckDTO);
    }

    /**
     * {@code PUT  /inventory-checks/:id} : Updates an existing inventoryCheck.
     *
     * @param id the id of the inventoryCheckDTO to save.
     * @param inventoryCheckDTO the inventoryCheckDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated inventoryCheckDTO,
     * or with status {@code 400 (Bad Request)} if the inventoryCheckDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the inventoryCheckDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<InventoryCheckDTO> updateInventoryCheck(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody InventoryCheckDTO inventoryCheckDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update InventoryCheck : {}, {}", id, inventoryCheckDTO);
        if (inventoryCheckDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, inventoryCheckDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!inventoryCheckRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        inventoryCheckDTO = inventoryCheckService.update(inventoryCheckDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, inventoryCheckDTO.getId().toString()))
            .body(inventoryCheckDTO);
    }

    /**
     * {@code PATCH  /inventory-checks/:id} : Partial updates given fields of an existing inventoryCheck, field will ignore if it is null
     *
     * @param id the id of the inventoryCheckDTO to save.
     * @param inventoryCheckDTO the inventoryCheckDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated inventoryCheckDTO,
     * or with status {@code 400 (Bad Request)} if the inventoryCheckDTO is not valid,
     * or with status {@code 404 (Not Found)} if the inventoryCheckDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the inventoryCheckDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<InventoryCheckDTO> partialUpdateInventoryCheck(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody InventoryCheckDTO inventoryCheckDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update InventoryCheck partially : {}, {}", id, inventoryCheckDTO);
        if (inventoryCheckDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, inventoryCheckDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!inventoryCheckRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<InventoryCheckDTO> result = inventoryCheckService.partialUpdate(inventoryCheckDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, inventoryCheckDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /inventory-checks} : get all the inventoryChecks.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of inventoryChecks in body.
     */
    @GetMapping("")
    public ResponseEntity<List<InventoryCheckDTO>> getAllInventoryChecks(
        InventoryCheckCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get InventoryChecks by criteria: {}", criteria);

        Page<InventoryCheckDTO> page = inventoryCheckQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /inventory-checks/count} : count all the inventoryChecks.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countInventoryChecks(InventoryCheckCriteria criteria) {
        LOG.debug("REST request to count InventoryChecks by criteria: {}", criteria);
        return ResponseEntity.ok().body(inventoryCheckQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /inventory-checks/:id} : get the "id" inventoryCheck.
     *
     * @param id the id of the inventoryCheckDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the inventoryCheckDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<InventoryCheckDTO> getInventoryCheck(@PathVariable("id") Long id) {
        LOG.debug("REST request to get InventoryCheck : {}", id);
        Optional<InventoryCheckDTO> inventoryCheckDTO = inventoryCheckService.findOne(id);
        return ResponseUtil.wrapOrNotFound(inventoryCheckDTO);
    }

    /**
     * {@code DELETE  /inventory-checks/:id} : delete the "id" inventoryCheck.
     *
     * @param id the id of the inventoryCheckDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInventoryCheck(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete InventoryCheck : {}", id);
        inventoryCheckService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
