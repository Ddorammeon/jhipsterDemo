package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.TransferRecordAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Asset;
import com.mycompany.myapp.domain.Department;
import com.mycompany.myapp.domain.Employee;
import com.mycompany.myapp.domain.TransferRecord;
import com.mycompany.myapp.repository.TransferRecordRepository;
import com.mycompany.myapp.service.TransferRecordService;
import com.mycompany.myapp.service.dto.TransferRecordDTO;
import com.mycompany.myapp.service.mapper.TransferRecordMapper;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link TransferRecordResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class TransferRecordResourceIT {

    private static final LocalDate DEFAULT_TRANSFER_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_TRANSFER_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_TRANSFER_DATE = LocalDate.ofEpochDay(-1L);

    private static final String DEFAULT_NOTE = "AAAAAAAAAA";
    private static final String UPDATED_NOTE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/transfer-records";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TransferRecordRepository transferRecordRepository;

    @Mock
    private TransferRecordRepository transferRecordRepositoryMock;

    @Autowired
    private TransferRecordMapper transferRecordMapper;

    @Mock
    private TransferRecordService transferRecordServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTransferRecordMockMvc;

    private TransferRecord transferRecord;

    private TransferRecord insertedTransferRecord;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TransferRecord createEntity(EntityManager em) {
        TransferRecord transferRecord = new TransferRecord().transferDate(DEFAULT_TRANSFER_DATE).note(DEFAULT_NOTE);
        // Add required entity
        Asset asset;
        if (TestUtil.findAll(em, Asset.class).isEmpty()) {
            asset = AssetResourceIT.createEntity(em);
            em.persist(asset);
            em.flush();
        } else {
            asset = TestUtil.findAll(em, Asset.class).get(0);
        }
        transferRecord.setAsset(asset);
        // Add required entity
        Department department;
        if (TestUtil.findAll(em, Department.class).isEmpty()) {
            department = DepartmentResourceIT.createEntity();
            em.persist(department);
            em.flush();
        } else {
            department = TestUtil.findAll(em, Department.class).get(0);
        }
        transferRecord.setFromDepartment(department);
        // Add required entity
        transferRecord.setToDepartment(department);
        // Add required entity
        Employee employee;
        if (TestUtil.findAll(em, Employee.class).isEmpty()) {
            employee = EmployeeResourceIT.createEntity(em);
            em.persist(employee);
            em.flush();
        } else {
            employee = TestUtil.findAll(em, Employee.class).get(0);
        }
        transferRecord.setHandledBy(employee);
        return transferRecord;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TransferRecord createUpdatedEntity(EntityManager em) {
        TransferRecord updatedTransferRecord = new TransferRecord().transferDate(UPDATED_TRANSFER_DATE).note(UPDATED_NOTE);
        // Add required entity
        Asset asset;
        if (TestUtil.findAll(em, Asset.class).isEmpty()) {
            asset = AssetResourceIT.createUpdatedEntity(em);
            em.persist(asset);
            em.flush();
        } else {
            asset = TestUtil.findAll(em, Asset.class).get(0);
        }
        updatedTransferRecord.setAsset(asset);
        // Add required entity
        Department department;
        if (TestUtil.findAll(em, Department.class).isEmpty()) {
            department = DepartmentResourceIT.createUpdatedEntity();
            em.persist(department);
            em.flush();
        } else {
            department = TestUtil.findAll(em, Department.class).get(0);
        }
        updatedTransferRecord.setFromDepartment(department);
        // Add required entity
        updatedTransferRecord.setToDepartment(department);
        // Add required entity
        Employee employee;
        if (TestUtil.findAll(em, Employee.class).isEmpty()) {
            employee = EmployeeResourceIT.createUpdatedEntity(em);
            em.persist(employee);
            em.flush();
        } else {
            employee = TestUtil.findAll(em, Employee.class).get(0);
        }
        updatedTransferRecord.setHandledBy(employee);
        return updatedTransferRecord;
    }

    @BeforeEach
    void initTest() {
        transferRecord = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedTransferRecord != null) {
            transferRecordRepository.delete(insertedTransferRecord);
            insertedTransferRecord = null;
        }
    }

    @Test
    @Transactional
    void createTransferRecord() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the TransferRecord
        TransferRecordDTO transferRecordDTO = transferRecordMapper.toDto(transferRecord);
        var returnedTransferRecordDTO = om.readValue(
            restTransferRecordMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transferRecordDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TransferRecordDTO.class
        );

        // Validate the TransferRecord in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTransferRecord = transferRecordMapper.toEntity(returnedTransferRecordDTO);
        assertTransferRecordUpdatableFieldsEquals(returnedTransferRecord, getPersistedTransferRecord(returnedTransferRecord));

        insertedTransferRecord = returnedTransferRecord;
    }

    @Test
    @Transactional
    void createTransferRecordWithExistingId() throws Exception {
        // Create the TransferRecord with an existing ID
        transferRecord.setId(1L);
        TransferRecordDTO transferRecordDTO = transferRecordMapper.toDto(transferRecord);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTransferRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transferRecordDTO)))
            .andExpect(status().isBadRequest());

        // Validate the TransferRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTransferDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        transferRecord.setTransferDate(null);

        // Create the TransferRecord, which fails.
        TransferRecordDTO transferRecordDTO = transferRecordMapper.toDto(transferRecord);

        restTransferRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transferRecordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllTransferRecords() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        // Get all the transferRecordList
        restTransferRecordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(transferRecord.getId().intValue())))
            .andExpect(jsonPath("$.[*].transferDate").value(hasItem(DEFAULT_TRANSFER_DATE.toString())))
            .andExpect(jsonPath("$.[*].note").value(hasItem(DEFAULT_NOTE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTransferRecordsWithEagerRelationshipsIsEnabled() throws Exception {
        when(transferRecordServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTransferRecordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(transferRecordServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTransferRecordsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(transferRecordServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTransferRecordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(transferRecordRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getTransferRecord() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        // Get the transferRecord
        restTransferRecordMockMvc
            .perform(get(ENTITY_API_URL_ID, transferRecord.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(transferRecord.getId().intValue()))
            .andExpect(jsonPath("$.transferDate").value(DEFAULT_TRANSFER_DATE.toString()))
            .andExpect(jsonPath("$.note").value(DEFAULT_NOTE));
    }

    @Test
    @Transactional
    void getTransferRecordsByIdFiltering() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        Long id = transferRecord.getId();

        defaultTransferRecordFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultTransferRecordFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultTransferRecordFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllTransferRecordsByTransferDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        // Get all the transferRecordList where transferDate equals to
        defaultTransferRecordFiltering("transferDate.equals=" + DEFAULT_TRANSFER_DATE, "transferDate.equals=" + UPDATED_TRANSFER_DATE);
    }

    @Test
    @Transactional
    void getAllTransferRecordsByTransferDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        // Get all the transferRecordList where transferDate in
        defaultTransferRecordFiltering(
            "transferDate.in=" + DEFAULT_TRANSFER_DATE + "," + UPDATED_TRANSFER_DATE,
            "transferDate.in=" + UPDATED_TRANSFER_DATE
        );
    }

    @Test
    @Transactional
    void getAllTransferRecordsByTransferDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        // Get all the transferRecordList where transferDate is not null
        defaultTransferRecordFiltering("transferDate.specified=true", "transferDate.specified=false");
    }

    @Test
    @Transactional
    void getAllTransferRecordsByTransferDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        // Get all the transferRecordList where transferDate is greater than or equal to
        defaultTransferRecordFiltering(
            "transferDate.greaterThanOrEqual=" + DEFAULT_TRANSFER_DATE,
            "transferDate.greaterThanOrEqual=" + UPDATED_TRANSFER_DATE
        );
    }

    @Test
    @Transactional
    void getAllTransferRecordsByTransferDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        // Get all the transferRecordList where transferDate is less than or equal to
        defaultTransferRecordFiltering(
            "transferDate.lessThanOrEqual=" + DEFAULT_TRANSFER_DATE,
            "transferDate.lessThanOrEqual=" + SMALLER_TRANSFER_DATE
        );
    }

    @Test
    @Transactional
    void getAllTransferRecordsByTransferDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        // Get all the transferRecordList where transferDate is less than
        defaultTransferRecordFiltering("transferDate.lessThan=" + UPDATED_TRANSFER_DATE, "transferDate.lessThan=" + DEFAULT_TRANSFER_DATE);
    }

    @Test
    @Transactional
    void getAllTransferRecordsByTransferDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        // Get all the transferRecordList where transferDate is greater than
        defaultTransferRecordFiltering(
            "transferDate.greaterThan=" + SMALLER_TRANSFER_DATE,
            "transferDate.greaterThan=" + DEFAULT_TRANSFER_DATE
        );
    }

    @Test
    @Transactional
    void getAllTransferRecordsByAssetIsEqualToSomething() throws Exception {
        Asset asset;
        if (TestUtil.findAll(em, Asset.class).isEmpty()) {
            transferRecordRepository.saveAndFlush(transferRecord);
            asset = AssetResourceIT.createEntity(em);
        } else {
            asset = TestUtil.findAll(em, Asset.class).get(0);
        }
        em.persist(asset);
        em.flush();
        transferRecord.setAsset(asset);
        transferRecordRepository.saveAndFlush(transferRecord);
        Long assetId = asset.getId();
        // Get all the transferRecordList where asset equals to assetId
        defaultTransferRecordShouldBeFound("assetId.equals=" + assetId);

        // Get all the transferRecordList where asset equals to (assetId + 1)
        defaultTransferRecordShouldNotBeFound("assetId.equals=" + (assetId + 1));
    }

    @Test
    @Transactional
    void getAllTransferRecordsByFromDepartmentIsEqualToSomething() throws Exception {
        Department fromDepartment;
        if (TestUtil.findAll(em, Department.class).isEmpty()) {
            transferRecordRepository.saveAndFlush(transferRecord);
            fromDepartment = DepartmentResourceIT.createEntity();
        } else {
            fromDepartment = TestUtil.findAll(em, Department.class).get(0);
        }
        em.persist(fromDepartment);
        em.flush();
        transferRecord.setFromDepartment(fromDepartment);
        transferRecordRepository.saveAndFlush(transferRecord);
        Long fromDepartmentId = fromDepartment.getId();
        // Get all the transferRecordList where fromDepartment equals to fromDepartmentId
        defaultTransferRecordShouldBeFound("fromDepartmentId.equals=" + fromDepartmentId);

        // Get all the transferRecordList where fromDepartment equals to (fromDepartmentId + 1)
        defaultTransferRecordShouldNotBeFound("fromDepartmentId.equals=" + (fromDepartmentId + 1));
    }

    @Test
    @Transactional
    void getAllTransferRecordsByToDepartmentIsEqualToSomething() throws Exception {
        Department toDepartment;
        if (TestUtil.findAll(em, Department.class).isEmpty()) {
            transferRecordRepository.saveAndFlush(transferRecord);
            toDepartment = DepartmentResourceIT.createEntity();
        } else {
            toDepartment = TestUtil.findAll(em, Department.class).get(0);
        }
        em.persist(toDepartment);
        em.flush();
        transferRecord.setToDepartment(toDepartment);
        transferRecordRepository.saveAndFlush(transferRecord);
        Long toDepartmentId = toDepartment.getId();
        // Get all the transferRecordList where toDepartment equals to toDepartmentId
        defaultTransferRecordShouldBeFound("toDepartmentId.equals=" + toDepartmentId);

        // Get all the transferRecordList where toDepartment equals to (toDepartmentId + 1)
        defaultTransferRecordShouldNotBeFound("toDepartmentId.equals=" + (toDepartmentId + 1));
    }

    @Test
    @Transactional
    void getAllTransferRecordsByHandledByIsEqualToSomething() throws Exception {
        Employee handledBy;
        if (TestUtil.findAll(em, Employee.class).isEmpty()) {
            transferRecordRepository.saveAndFlush(transferRecord);
            handledBy = EmployeeResourceIT.createEntity(em);
        } else {
            handledBy = TestUtil.findAll(em, Employee.class).get(0);
        }
        em.persist(handledBy);
        em.flush();
        transferRecord.setHandledBy(handledBy);
        transferRecordRepository.saveAndFlush(transferRecord);
        Long handledById = handledBy.getId();
        // Get all the transferRecordList where handledBy equals to handledById
        defaultTransferRecordShouldBeFound("handledById.equals=" + handledById);

        // Get all the transferRecordList where handledBy equals to (handledById + 1)
        defaultTransferRecordShouldNotBeFound("handledById.equals=" + (handledById + 1));
    }

    private void defaultTransferRecordFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultTransferRecordShouldBeFound(shouldBeFound);
        defaultTransferRecordShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultTransferRecordShouldBeFound(String filter) throws Exception {
        restTransferRecordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(transferRecord.getId().intValue())))
            .andExpect(jsonPath("$.[*].transferDate").value(hasItem(DEFAULT_TRANSFER_DATE.toString())))
            .andExpect(jsonPath("$.[*].note").value(hasItem(DEFAULT_NOTE)));

        // Check, that the count call also returns 1
        restTransferRecordMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultTransferRecordShouldNotBeFound(String filter) throws Exception {
        restTransferRecordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restTransferRecordMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingTransferRecord() throws Exception {
        // Get the transferRecord
        restTransferRecordMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTransferRecord() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the transferRecord
        TransferRecord updatedTransferRecord = transferRecordRepository.findById(transferRecord.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTransferRecord are not directly saved in db
        em.detach(updatedTransferRecord);
        updatedTransferRecord.transferDate(UPDATED_TRANSFER_DATE).note(UPDATED_NOTE);
        TransferRecordDTO transferRecordDTO = transferRecordMapper.toDto(updatedTransferRecord);

        restTransferRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, transferRecordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(transferRecordDTO))
            )
            .andExpect(status().isOk());

        // Validate the TransferRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTransferRecordToMatchAllProperties(updatedTransferRecord);
    }

    @Test
    @Transactional
    void putNonExistingTransferRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transferRecord.setId(longCount.incrementAndGet());

        // Create the TransferRecord
        TransferRecordDTO transferRecordDTO = transferRecordMapper.toDto(transferRecord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTransferRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, transferRecordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(transferRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TransferRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTransferRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transferRecord.setId(longCount.incrementAndGet());

        // Create the TransferRecord
        TransferRecordDTO transferRecordDTO = transferRecordMapper.toDto(transferRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransferRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(transferRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TransferRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTransferRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transferRecord.setId(longCount.incrementAndGet());

        // Create the TransferRecord
        TransferRecordDTO transferRecordDTO = transferRecordMapper.toDto(transferRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransferRecordMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transferRecordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TransferRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTransferRecordWithPatch() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the transferRecord using partial update
        TransferRecord partialUpdatedTransferRecord = new TransferRecord();
        partialUpdatedTransferRecord.setId(transferRecord.getId());

        partialUpdatedTransferRecord.transferDate(UPDATED_TRANSFER_DATE);

        restTransferRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTransferRecord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTransferRecord))
            )
            .andExpect(status().isOk());

        // Validate the TransferRecord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTransferRecordUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedTransferRecord, transferRecord),
            getPersistedTransferRecord(transferRecord)
        );
    }

    @Test
    @Transactional
    void fullUpdateTransferRecordWithPatch() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the transferRecord using partial update
        TransferRecord partialUpdatedTransferRecord = new TransferRecord();
        partialUpdatedTransferRecord.setId(transferRecord.getId());

        partialUpdatedTransferRecord.transferDate(UPDATED_TRANSFER_DATE).note(UPDATED_NOTE);

        restTransferRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTransferRecord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTransferRecord))
            )
            .andExpect(status().isOk());

        // Validate the TransferRecord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTransferRecordUpdatableFieldsEquals(partialUpdatedTransferRecord, getPersistedTransferRecord(partialUpdatedTransferRecord));
    }

    @Test
    @Transactional
    void patchNonExistingTransferRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transferRecord.setId(longCount.incrementAndGet());

        // Create the TransferRecord
        TransferRecordDTO transferRecordDTO = transferRecordMapper.toDto(transferRecord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTransferRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, transferRecordDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(transferRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TransferRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTransferRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transferRecord.setId(longCount.incrementAndGet());

        // Create the TransferRecord
        TransferRecordDTO transferRecordDTO = transferRecordMapper.toDto(transferRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransferRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(transferRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TransferRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTransferRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transferRecord.setId(longCount.incrementAndGet());

        // Create the TransferRecord
        TransferRecordDTO transferRecordDTO = transferRecordMapper.toDto(transferRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransferRecordMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(transferRecordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TransferRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTransferRecord() throws Exception {
        // Initialize the database
        insertedTransferRecord = transferRecordRepository.saveAndFlush(transferRecord);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the transferRecord
        restTransferRecordMockMvc
            .perform(delete(ENTITY_API_URL_ID, transferRecord.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return transferRecordRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected TransferRecord getPersistedTransferRecord(TransferRecord transferRecord) {
        return transferRecordRepository.findById(transferRecord.getId()).orElseThrow();
    }

    protected void assertPersistedTransferRecordToMatchAllProperties(TransferRecord expectedTransferRecord) {
        assertTransferRecordAllPropertiesEquals(expectedTransferRecord, getPersistedTransferRecord(expectedTransferRecord));
    }

    protected void assertPersistedTransferRecordToMatchUpdatableProperties(TransferRecord expectedTransferRecord) {
        assertTransferRecordAllUpdatablePropertiesEquals(expectedTransferRecord, getPersistedTransferRecord(expectedTransferRecord));
    }
}
