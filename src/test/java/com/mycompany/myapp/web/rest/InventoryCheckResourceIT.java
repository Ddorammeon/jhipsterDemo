package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.InventoryCheckAsserts.*;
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
import com.mycompany.myapp.domain.InventoryCheck;
import com.mycompany.myapp.domain.enumeration.InventoryResult;
import com.mycompany.myapp.repository.InventoryCheckRepository;
import com.mycompany.myapp.service.InventoryCheckService;
import com.mycompany.myapp.service.dto.InventoryCheckDTO;
import com.mycompany.myapp.service.mapper.InventoryCheckMapper;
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
 * Integration tests for the {@link InventoryCheckResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class InventoryCheckResourceIT {

    private static final LocalDate DEFAULT_CHECK_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_CHECK_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_CHECK_DATE = LocalDate.ofEpochDay(-1L);

    private static final InventoryResult DEFAULT_RESULT = InventoryResult.MATCHED;
    private static final InventoryResult UPDATED_RESULT = InventoryResult.MISSING;

    private static final String DEFAULT_NOTE = "AAAAAAAAAA";
    private static final String UPDATED_NOTE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/inventory-checks";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private InventoryCheckRepository inventoryCheckRepository;

    @Mock
    private InventoryCheckRepository inventoryCheckRepositoryMock;

    @Autowired
    private InventoryCheckMapper inventoryCheckMapper;

    @Mock
    private InventoryCheckService inventoryCheckServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restInventoryCheckMockMvc;

    private InventoryCheck inventoryCheck;

    private InventoryCheck insertedInventoryCheck;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static InventoryCheck createEntity(EntityManager em) {
        InventoryCheck inventoryCheck = new InventoryCheck().checkDate(DEFAULT_CHECK_DATE).result(DEFAULT_RESULT).note(DEFAULT_NOTE);
        // Add required entity
        Asset asset;
        if (TestUtil.findAll(em, Asset.class).isEmpty()) {
            asset = AssetResourceIT.createEntity(em);
            em.persist(asset);
            em.flush();
        } else {
            asset = TestUtil.findAll(em, Asset.class).get(0);
        }
        inventoryCheck.setAsset(asset);
        // Add required entity
        Department department;
        if (TestUtil.findAll(em, Department.class).isEmpty()) {
            department = DepartmentResourceIT.createEntity();
            em.persist(department);
            em.flush();
        } else {
            department = TestUtil.findAll(em, Department.class).get(0);
        }
        inventoryCheck.setDepartment(department);
        // Add required entity
        Employee employee;
        if (TestUtil.findAll(em, Employee.class).isEmpty()) {
            employee = EmployeeResourceIT.createEntity(em);
            em.persist(employee);
            em.flush();
        } else {
            employee = TestUtil.findAll(em, Employee.class).get(0);
        }
        inventoryCheck.setCheckedBy(employee);
        return inventoryCheck;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static InventoryCheck createUpdatedEntity(EntityManager em) {
        InventoryCheck updatedInventoryCheck = new InventoryCheck().checkDate(UPDATED_CHECK_DATE).result(UPDATED_RESULT).note(UPDATED_NOTE);
        // Add required entity
        Asset asset;
        if (TestUtil.findAll(em, Asset.class).isEmpty()) {
            asset = AssetResourceIT.createUpdatedEntity(em);
            em.persist(asset);
            em.flush();
        } else {
            asset = TestUtil.findAll(em, Asset.class).get(0);
        }
        updatedInventoryCheck.setAsset(asset);
        // Add required entity
        Department department;
        if (TestUtil.findAll(em, Department.class).isEmpty()) {
            department = DepartmentResourceIT.createUpdatedEntity();
            em.persist(department);
            em.flush();
        } else {
            department = TestUtil.findAll(em, Department.class).get(0);
        }
        updatedInventoryCheck.setDepartment(department);
        // Add required entity
        Employee employee;
        if (TestUtil.findAll(em, Employee.class).isEmpty()) {
            employee = EmployeeResourceIT.createUpdatedEntity(em);
            em.persist(employee);
            em.flush();
        } else {
            employee = TestUtil.findAll(em, Employee.class).get(0);
        }
        updatedInventoryCheck.setCheckedBy(employee);
        return updatedInventoryCheck;
    }

    @BeforeEach
    void initTest() {
        inventoryCheck = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedInventoryCheck != null) {
            inventoryCheckRepository.delete(insertedInventoryCheck);
            insertedInventoryCheck = null;
        }
    }

    @Test
    @Transactional
    void createInventoryCheck() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the InventoryCheck
        InventoryCheckDTO inventoryCheckDTO = inventoryCheckMapper.toDto(inventoryCheck);
        var returnedInventoryCheckDTO = om.readValue(
            restInventoryCheckMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryCheckDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            InventoryCheckDTO.class
        );

        // Validate the InventoryCheck in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedInventoryCheck = inventoryCheckMapper.toEntity(returnedInventoryCheckDTO);
        assertInventoryCheckUpdatableFieldsEquals(returnedInventoryCheck, getPersistedInventoryCheck(returnedInventoryCheck));

        insertedInventoryCheck = returnedInventoryCheck;
    }

    @Test
    @Transactional
    void createInventoryCheckWithExistingId() throws Exception {
        // Create the InventoryCheck with an existing ID
        inventoryCheck.setId(1L);
        InventoryCheckDTO inventoryCheckDTO = inventoryCheckMapper.toDto(inventoryCheck);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restInventoryCheckMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryCheckDTO)))
            .andExpect(status().isBadRequest());

        // Validate the InventoryCheck in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCheckDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        inventoryCheck.setCheckDate(null);

        // Create the InventoryCheck, which fails.
        InventoryCheckDTO inventoryCheckDTO = inventoryCheckMapper.toDto(inventoryCheck);

        restInventoryCheckMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryCheckDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkResultIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        inventoryCheck.setResult(null);

        // Create the InventoryCheck, which fails.
        InventoryCheckDTO inventoryCheckDTO = inventoryCheckMapper.toDto(inventoryCheck);

        restInventoryCheckMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryCheckDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllInventoryChecks() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        // Get all the inventoryCheckList
        restInventoryCheckMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(inventoryCheck.getId().intValue())))
            .andExpect(jsonPath("$.[*].checkDate").value(hasItem(DEFAULT_CHECK_DATE.toString())))
            .andExpect(jsonPath("$.[*].result").value(hasItem(DEFAULT_RESULT.toString())))
            .andExpect(jsonPath("$.[*].note").value(hasItem(DEFAULT_NOTE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllInventoryChecksWithEagerRelationshipsIsEnabled() throws Exception {
        when(inventoryCheckServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restInventoryCheckMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(inventoryCheckServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllInventoryChecksWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(inventoryCheckServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restInventoryCheckMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(inventoryCheckRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getInventoryCheck() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        // Get the inventoryCheck
        restInventoryCheckMockMvc
            .perform(get(ENTITY_API_URL_ID, inventoryCheck.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(inventoryCheck.getId().intValue()))
            .andExpect(jsonPath("$.checkDate").value(DEFAULT_CHECK_DATE.toString()))
            .andExpect(jsonPath("$.result").value(DEFAULT_RESULT.toString()))
            .andExpect(jsonPath("$.note").value(DEFAULT_NOTE));
    }

    @Test
    @Transactional
    void getInventoryChecksByIdFiltering() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        Long id = inventoryCheck.getId();

        defaultInventoryCheckFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultInventoryCheckFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultInventoryCheckFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllInventoryChecksByCheckDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        // Get all the inventoryCheckList where checkDate equals to
        defaultInventoryCheckFiltering("checkDate.equals=" + DEFAULT_CHECK_DATE, "checkDate.equals=" + UPDATED_CHECK_DATE);
    }

    @Test
    @Transactional
    void getAllInventoryChecksByCheckDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        // Get all the inventoryCheckList where checkDate in
        defaultInventoryCheckFiltering(
            "checkDate.in=" + DEFAULT_CHECK_DATE + "," + UPDATED_CHECK_DATE,
            "checkDate.in=" + UPDATED_CHECK_DATE
        );
    }

    @Test
    @Transactional
    void getAllInventoryChecksByCheckDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        // Get all the inventoryCheckList where checkDate is not null
        defaultInventoryCheckFiltering("checkDate.specified=true", "checkDate.specified=false");
    }

    @Test
    @Transactional
    void getAllInventoryChecksByCheckDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        // Get all the inventoryCheckList where checkDate is greater than or equal to
        defaultInventoryCheckFiltering(
            "checkDate.greaterThanOrEqual=" + DEFAULT_CHECK_DATE,
            "checkDate.greaterThanOrEqual=" + UPDATED_CHECK_DATE
        );
    }

    @Test
    @Transactional
    void getAllInventoryChecksByCheckDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        // Get all the inventoryCheckList where checkDate is less than or equal to
        defaultInventoryCheckFiltering(
            "checkDate.lessThanOrEqual=" + DEFAULT_CHECK_DATE,
            "checkDate.lessThanOrEqual=" + SMALLER_CHECK_DATE
        );
    }

    @Test
    @Transactional
    void getAllInventoryChecksByCheckDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        // Get all the inventoryCheckList where checkDate is less than
        defaultInventoryCheckFiltering("checkDate.lessThan=" + UPDATED_CHECK_DATE, "checkDate.lessThan=" + DEFAULT_CHECK_DATE);
    }

    @Test
    @Transactional
    void getAllInventoryChecksByCheckDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        // Get all the inventoryCheckList where checkDate is greater than
        defaultInventoryCheckFiltering("checkDate.greaterThan=" + SMALLER_CHECK_DATE, "checkDate.greaterThan=" + DEFAULT_CHECK_DATE);
    }

    @Test
    @Transactional
    void getAllInventoryChecksByResultIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        // Get all the inventoryCheckList where result equals to
        defaultInventoryCheckFiltering("result.equals=" + DEFAULT_RESULT, "result.equals=" + UPDATED_RESULT);
    }

    @Test
    @Transactional
    void getAllInventoryChecksByResultIsInShouldWork() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        // Get all the inventoryCheckList where result in
        defaultInventoryCheckFiltering("result.in=" + DEFAULT_RESULT + "," + UPDATED_RESULT, "result.in=" + UPDATED_RESULT);
    }

    @Test
    @Transactional
    void getAllInventoryChecksByResultIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        // Get all the inventoryCheckList where result is not null
        defaultInventoryCheckFiltering("result.specified=true", "result.specified=false");
    }

    @Test
    @Transactional
    void getAllInventoryChecksByAssetIsEqualToSomething() throws Exception {
        Asset asset;
        if (TestUtil.findAll(em, Asset.class).isEmpty()) {
            inventoryCheckRepository.saveAndFlush(inventoryCheck);
            asset = AssetResourceIT.createEntity(em);
        } else {
            asset = TestUtil.findAll(em, Asset.class).get(0);
        }
        em.persist(asset);
        em.flush();
        inventoryCheck.setAsset(asset);
        inventoryCheckRepository.saveAndFlush(inventoryCheck);
        Long assetId = asset.getId();
        // Get all the inventoryCheckList where asset equals to assetId
        defaultInventoryCheckShouldBeFound("assetId.equals=" + assetId);

        // Get all the inventoryCheckList where asset equals to (assetId + 1)
        defaultInventoryCheckShouldNotBeFound("assetId.equals=" + (assetId + 1));
    }

    @Test
    @Transactional
    void getAllInventoryChecksByDepartmentIsEqualToSomething() throws Exception {
        Department department;
        if (TestUtil.findAll(em, Department.class).isEmpty()) {
            inventoryCheckRepository.saveAndFlush(inventoryCheck);
            department = DepartmentResourceIT.createEntity();
        } else {
            department = TestUtil.findAll(em, Department.class).get(0);
        }
        em.persist(department);
        em.flush();
        inventoryCheck.setDepartment(department);
        inventoryCheckRepository.saveAndFlush(inventoryCheck);
        Long departmentId = department.getId();
        // Get all the inventoryCheckList where department equals to departmentId
        defaultInventoryCheckShouldBeFound("departmentId.equals=" + departmentId);

        // Get all the inventoryCheckList where department equals to (departmentId + 1)
        defaultInventoryCheckShouldNotBeFound("departmentId.equals=" + (departmentId + 1));
    }

    @Test
    @Transactional
    void getAllInventoryChecksByCheckedByIsEqualToSomething() throws Exception {
        Employee checkedBy;
        if (TestUtil.findAll(em, Employee.class).isEmpty()) {
            inventoryCheckRepository.saveAndFlush(inventoryCheck);
            checkedBy = EmployeeResourceIT.createEntity(em);
        } else {
            checkedBy = TestUtil.findAll(em, Employee.class).get(0);
        }
        em.persist(checkedBy);
        em.flush();
        inventoryCheck.setCheckedBy(checkedBy);
        inventoryCheckRepository.saveAndFlush(inventoryCheck);
        Long checkedById = checkedBy.getId();
        // Get all the inventoryCheckList where checkedBy equals to checkedById
        defaultInventoryCheckShouldBeFound("checkedById.equals=" + checkedById);

        // Get all the inventoryCheckList where checkedBy equals to (checkedById + 1)
        defaultInventoryCheckShouldNotBeFound("checkedById.equals=" + (checkedById + 1));
    }

    private void defaultInventoryCheckFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultInventoryCheckShouldBeFound(shouldBeFound);
        defaultInventoryCheckShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultInventoryCheckShouldBeFound(String filter) throws Exception {
        restInventoryCheckMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(inventoryCheck.getId().intValue())))
            .andExpect(jsonPath("$.[*].checkDate").value(hasItem(DEFAULT_CHECK_DATE.toString())))
            .andExpect(jsonPath("$.[*].result").value(hasItem(DEFAULT_RESULT.toString())))
            .andExpect(jsonPath("$.[*].note").value(hasItem(DEFAULT_NOTE)));

        // Check, that the count call also returns 1
        restInventoryCheckMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultInventoryCheckShouldNotBeFound(String filter) throws Exception {
        restInventoryCheckMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restInventoryCheckMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingInventoryCheck() throws Exception {
        // Get the inventoryCheck
        restInventoryCheckMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingInventoryCheck() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the inventoryCheck
        InventoryCheck updatedInventoryCheck = inventoryCheckRepository.findById(inventoryCheck.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedInventoryCheck are not directly saved in db
        em.detach(updatedInventoryCheck);
        updatedInventoryCheck.checkDate(UPDATED_CHECK_DATE).result(UPDATED_RESULT).note(UPDATED_NOTE);
        InventoryCheckDTO inventoryCheckDTO = inventoryCheckMapper.toDto(updatedInventoryCheck);

        restInventoryCheckMockMvc
            .perform(
                put(ENTITY_API_URL_ID, inventoryCheckDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(inventoryCheckDTO))
            )
            .andExpect(status().isOk());

        // Validate the InventoryCheck in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedInventoryCheckToMatchAllProperties(updatedInventoryCheck);
    }

    @Test
    @Transactional
    void putNonExistingInventoryCheck() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryCheck.setId(longCount.incrementAndGet());

        // Create the InventoryCheck
        InventoryCheckDTO inventoryCheckDTO = inventoryCheckMapper.toDto(inventoryCheck);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restInventoryCheckMockMvc
            .perform(
                put(ENTITY_API_URL_ID, inventoryCheckDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(inventoryCheckDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the InventoryCheck in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchInventoryCheck() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryCheck.setId(longCount.incrementAndGet());

        // Create the InventoryCheck
        InventoryCheckDTO inventoryCheckDTO = inventoryCheckMapper.toDto(inventoryCheck);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryCheckMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(inventoryCheckDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the InventoryCheck in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamInventoryCheck() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryCheck.setId(longCount.incrementAndGet());

        // Create the InventoryCheck
        InventoryCheckDTO inventoryCheckDTO = inventoryCheckMapper.toDto(inventoryCheck);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryCheckMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryCheckDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the InventoryCheck in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateInventoryCheckWithPatch() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the inventoryCheck using partial update
        InventoryCheck partialUpdatedInventoryCheck = new InventoryCheck();
        partialUpdatedInventoryCheck.setId(inventoryCheck.getId());

        partialUpdatedInventoryCheck.result(UPDATED_RESULT).note(UPDATED_NOTE);

        restInventoryCheckMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedInventoryCheck.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedInventoryCheck))
            )
            .andExpect(status().isOk());

        // Validate the InventoryCheck in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertInventoryCheckUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedInventoryCheck, inventoryCheck),
            getPersistedInventoryCheck(inventoryCheck)
        );
    }

    @Test
    @Transactional
    void fullUpdateInventoryCheckWithPatch() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the inventoryCheck using partial update
        InventoryCheck partialUpdatedInventoryCheck = new InventoryCheck();
        partialUpdatedInventoryCheck.setId(inventoryCheck.getId());

        partialUpdatedInventoryCheck.checkDate(UPDATED_CHECK_DATE).result(UPDATED_RESULT).note(UPDATED_NOTE);

        restInventoryCheckMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedInventoryCheck.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedInventoryCheck))
            )
            .andExpect(status().isOk());

        // Validate the InventoryCheck in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertInventoryCheckUpdatableFieldsEquals(partialUpdatedInventoryCheck, getPersistedInventoryCheck(partialUpdatedInventoryCheck));
    }

    @Test
    @Transactional
    void patchNonExistingInventoryCheck() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryCheck.setId(longCount.incrementAndGet());

        // Create the InventoryCheck
        InventoryCheckDTO inventoryCheckDTO = inventoryCheckMapper.toDto(inventoryCheck);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restInventoryCheckMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, inventoryCheckDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(inventoryCheckDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the InventoryCheck in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchInventoryCheck() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryCheck.setId(longCount.incrementAndGet());

        // Create the InventoryCheck
        InventoryCheckDTO inventoryCheckDTO = inventoryCheckMapper.toDto(inventoryCheck);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryCheckMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(inventoryCheckDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the InventoryCheck in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamInventoryCheck() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryCheck.setId(longCount.incrementAndGet());

        // Create the InventoryCheck
        InventoryCheckDTO inventoryCheckDTO = inventoryCheckMapper.toDto(inventoryCheck);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryCheckMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(inventoryCheckDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the InventoryCheck in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteInventoryCheck() throws Exception {
        // Initialize the database
        insertedInventoryCheck = inventoryCheckRepository.saveAndFlush(inventoryCheck);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the inventoryCheck
        restInventoryCheckMockMvc
            .perform(delete(ENTITY_API_URL_ID, inventoryCheck.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return inventoryCheckRepository.count();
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

    protected InventoryCheck getPersistedInventoryCheck(InventoryCheck inventoryCheck) {
        return inventoryCheckRepository.findById(inventoryCheck.getId()).orElseThrow();
    }

    protected void assertPersistedInventoryCheckToMatchAllProperties(InventoryCheck expectedInventoryCheck) {
        assertInventoryCheckAllPropertiesEquals(expectedInventoryCheck, getPersistedInventoryCheck(expectedInventoryCheck));
    }

    protected void assertPersistedInventoryCheckToMatchUpdatableProperties(InventoryCheck expectedInventoryCheck) {
        assertInventoryCheckAllUpdatablePropertiesEquals(expectedInventoryCheck, getPersistedInventoryCheck(expectedInventoryCheck));
    }
}
