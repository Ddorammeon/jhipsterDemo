package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.repository.RepairTicketRepository;
import com.mycompany.myapp.service.RepairTicketService;
import com.mycompany.myapp.service.dto.RepairTicketActionDTO;
import com.mycompany.myapp.service.dto.RepairTicketDTO;
import com.mycompany.myapp.service.dto.RepairTicketWorkflowContextDTO;
import com.mycompany.myapp.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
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

@RestController
@RequestMapping("/api/repair-tickets")
public class RepairTicketResource {

    private static final Logger LOG = LoggerFactory.getLogger(RepairTicketResource.class);
    private static final String ENTITY_NAME = "repairTicket";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final RepairTicketService repairTicketService;
    private final RepairTicketRepository repairTicketRepository;

    public RepairTicketResource(RepairTicketService repairTicketService, RepairTicketRepository repairTicketRepository) {
        this.repairTicketService = repairTicketService;
        this.repairTicketRepository = repairTicketRepository;
    }

    @PostMapping("")
    public ResponseEntity<RepairTicketDTO> createRepairTicket(@Valid @RequestBody RepairTicketDTO repairTicketDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save RepairTicket : {}", repairTicketDTO);
        if (repairTicketDTO.getId() != null) {
            throw new BadRequestAlertException("A new repair ticket cannot already have an ID", ENTITY_NAME, "idexists");
        }
        repairTicketDTO = repairTicketService.save(repairTicketDTO);
        return ResponseEntity.created(new URI("/api/repair-tickets/" + repairTicketDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, repairTicketDTO.getId().toString()))
            .body(repairTicketDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RepairTicketDTO> updateRepairTicket(@PathVariable Long id, @Valid @RequestBody RepairTicketDTO repairTicketDTO)
        throws URISyntaxException {
        LOG.debug("REST request to update RepairTicket : {}, {}", id, repairTicketDTO);
        if (repairTicketDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, repairTicketDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!repairTicketRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        repairTicketDTO = repairTicketService.update(repairTicketDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, repairTicketDTO.getId().toString()))
            .body(repairTicketDTO);
    }

    @GetMapping("/workflow-context")
    public ResponseEntity<RepairTicketWorkflowContextDTO> getWorkflowContext() {
        return ResponseEntity.ok(repairTicketService.getWorkflowContext());
    }

    @GetMapping("")
    public ResponseEntity<List<RepairTicketDTO>> getAllRepairTickets(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        LOG.debug("REST request to get RepairTickets");
        Page<RepairTicketDTO> page = repairTicketService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RepairTicketDTO> getRepairTicket(@PathVariable Long id) {
        LOG.debug("REST request to get RepairTicket : {}", id);
        Optional<RepairTicketDTO> repairTicketDTO = repairTicketService.findOne(id);
        return ResponseUtil.wrapOrNotFound(repairTicketDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRepairTicket(@PathVariable Long id) {
        LOG.debug("REST request to delete RepairTicket : {}", id);
        repairTicketService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    @PostMapping("/{id}/receive")
    public ResponseEntity<RepairTicketDTO> receive(@PathVariable Long id, @RequestBody(required = false) RepairTicketActionDTO action) {
        return ResponseEntity.ok(repairTicketService.receive(id, action != null ? action : new RepairTicketActionDTO()));
    }

    @PostMapping("/{id}/assess")
    public ResponseEntity<RepairTicketDTO> assess(@PathVariable Long id, @RequestBody RepairTicketActionDTO action) {
        return ResponseEntity.ok(repairTicketService.assess(id, action));
    }

    @PostMapping("/{id}/approve-finance")
    public ResponseEntity<RepairTicketDTO> approveFinance(
        @PathVariable Long id,
        @RequestBody(required = false) RepairTicketActionDTO action
    ) {
        return ResponseEntity.ok(repairTicketService.approveFinance(id, action != null ? action : new RepairTicketActionDTO()));
    }

    @PostMapping("/{id}/reject-finance")
    public ResponseEntity<RepairTicketDTO> rejectFinance(
        @PathVariable Long id,
        @RequestBody(required = false) RepairTicketActionDTO action
    ) {
        return ResponseEntity.ok(repairTicketService.rejectFinance(id, action != null ? action : new RepairTicketActionDTO()));
    }

    @PostMapping("/{id}/complete-repair")
    public ResponseEntity<RepairTicketDTO> completeRepair(
        @PathVariable Long id,
        @RequestBody(required = false) RepairTicketActionDTO action
    ) {
        return ResponseEntity.ok(repairTicketService.completeRepair(id, action != null ? action : new RepairTicketActionDTO()));
    }

    @PostMapping("/{id}/send-for-acceptance")
    public ResponseEntity<RepairTicketDTO> sendForAcceptance(@PathVariable Long id) {
        return ResponseEntity.ok(repairTicketService.sendForAcceptance(id));
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<RepairTicketDTO> accept(@PathVariable Long id, @RequestBody(required = false) RepairTicketActionDTO action) {
        return ResponseEntity.ok(repairTicketService.accept(id, action != null ? action : new RepairTicketActionDTO()));
    }

    @PostMapping("/{id}/reject-acceptance")
    public ResponseEntity<RepairTicketDTO> rejectAcceptance(@PathVariable Long id, @RequestBody RepairTicketActionDTO action) {
        return ResponseEntity.ok(repairTicketService.rejectAcceptance(id, action));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<RepairTicketDTO> cancel(@PathVariable Long id, @RequestBody(required = false) RepairTicketActionDTO action) {
        return ResponseEntity.ok(repairTicketService.cancel(id, action != null ? action : new RepairTicketActionDTO()));
    }
}
