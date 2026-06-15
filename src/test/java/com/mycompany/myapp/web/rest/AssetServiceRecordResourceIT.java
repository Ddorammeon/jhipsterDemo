package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.AssetServiceRecordAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycompany.myapp.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Asset;
import com.mycompany.myapp.domain.AssetServiceRecord;
import com.mycompany.myapp.domain.Employee;
import com.mycompany.myapp.domain.enumeration.ServiceRecordType;
import com.mycompany.myapp.repository.AssetServiceRecordRepository;
import com.mycompany.myapp.service.AssetServiceRecordService;
import com.mycompany.myapp.service.dto.AssetServiceRecordDTO;
import com.mycompany.myapp.service.mapper.AssetServiceRecordMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link AssetServiceRecordResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class AssetServiceRecordResourceIT {

    private static final LocalDate DEFAULT_SERVICE_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_SERVICE_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_SERVICE_DATE = LocalDate.ofEpochDay(-1L);

    private static final ServiceRecordType DEFAULT_TYPE = ServiceRecordType.MAINTENANCE;
    private static final ServiceRecordType UPDATED_TYPE = ServiceRecordType.REPAIR;

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_COST = new BigDecimal(1);
    private static final BigDecimal UPDATED_COST = new BigDecimal(2);
    private static final BigDecimal SMALLER_COST = new BigDecimal(1 - 1);

    private static final LocalDate DEFAULT_NEXT_SERVICE_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_NEXT_SERVICE_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_NEXT_SERVICE_DATE = LocalDate.ofEpochDay(-1L);

    private static final Boolean DEFAULT_WARRANTY_CLAIM = false;
    private static final Boolean UPDATED_WARRANTY_CLAIM = true;

    private static final String ENTITY_API_URL = "/api/asset-service-records";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AssetServiceRecordRepository assetServiceRecordRepository;

    @Mock
    private AssetServiceRecordRepository assetServiceRecordRepositoryMock;

    @Autowired
    private AssetServiceRecordMapper assetServiceRecordMapper;

    @Mock
    private AssetServiceRecordService assetServiceRecordServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAssetServiceRecordMockMvc;

    private AssetServiceRecord assetServiceRecord;

    private AssetServiceRecord insertedAssetServiceRecord;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AssetServiceRecord createEntity(EntityManager em) {
        AssetServiceRecord assetServiceRecord = new AssetServiceRecord()
            .serviceDate(DEFAULT_SERVICE_DATE)
            .type(DEFAULT_TYPE)
            .description(DEFAULT_DESCRIPTION)
            .cost(DEFAULT_COST)
            .nextServiceDate(DEFAULT_NEXT_SERVICE_DATE)
            .warrantyClaim(DEFAULT_WARRANTY_CLAIM);
        // Add required entity
        Asset asset;
        if (TestUtil.findAll(em, Asset.class).isEmpty()) {
            asset = AssetResourceIT.createEntity(em);
            em.persist(asset);
            em.flush();
        } else {
            asset = TestUtil.findAll(em, Asset.class).get(0);
        }
        assetServiceRecord.setAsset(asset);
        // Add required entity
        Employee employee;
        if (TestUtil.findAll(em, Employee.class).isEmpty()) {
            employee = EmployeeResourceIT.createEntity(em);
            em.persist(employee);
            em.flush();
        } else {
            employee = TestUtil.findAll(em, Employee.class).get(0);
        }
        assetServiceRecord.setPerformedBy(employee);
        return assetServiceRecord;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AssetServiceRecord createUpdatedEntity(EntityManager em) {
        AssetServiceRecord updatedAssetServiceRecord = new AssetServiceRecord()
            .serviceDate(UPDATED_SERVICE_DATE)
            .type(UPDATED_TYPE)
            .description(UPDATED_DESCRIPTION)
            .cost(UPDATED_COST)
            .nextServiceDate(UPDATED_NEXT_SERVICE_DATE)
            .warrantyClaim(UPDATED_WARRANTY_CLAIM);
        // Add required entity
        Asset asset;
        if (TestUtil.findAll(em, Asset.class).isEmpty()) {
            asset = AssetResourceIT.createUpdatedEntity(em);
            em.persist(asset);
            em.flush();
        } else {
            asset = TestUtil.findAll(em, Asset.class).get(0);
        }
        updatedAssetServiceRecord.setAsset(asset);
        // Add required entity
        Employee employee;
        if (TestUtil.findAll(em, Employee.class).isEmpty()) {
            employee = EmployeeResourceIT.createUpdatedEntity(em);
            em.persist(employee);
            em.flush();
        } else {
            employee = TestUtil.findAll(em, Employee.class).get(0);
        }
        updatedAssetServiceRecord.setPerformedBy(employee);
        return updatedAssetServiceRecord;
    }

    @BeforeEach
    void initTest() {
        assetServiceRecord = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedAssetServiceRecord != null) {
            assetServiceRecordRepository.delete(insertedAssetServiceRecord);
            insertedAssetServiceRecord = null;
        }
    }

    @Test
    @Transactional
    void createAssetServiceRecord() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the AssetServiceRecord
        AssetServiceRecordDTO assetServiceRecordDTO = assetServiceRecordMapper.toDto(assetServiceRecord);
        var returnedAssetServiceRecordDTO = om.readValue(
            restAssetServiceRecordMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetServiceRecordDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AssetServiceRecordDTO.class
        );

        // Validate the AssetServiceRecord in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAssetServiceRecord = assetServiceRecordMapper.toEntity(returnedAssetServiceRecordDTO);
        assertAssetServiceRecordUpdatableFieldsEquals(
            returnedAssetServiceRecord,
            getPersistedAssetServiceRecord(returnedAssetServiceRecord)
        );

        insertedAssetServiceRecord = returnedAssetServiceRecord;
    }

    @Test
    @Transactional
    void createAssetServiceRecordWithExistingId() throws Exception {
        // Create the AssetServiceRecord with an existing ID
        assetServiceRecord.setId(1L);
        AssetServiceRecordDTO assetServiceRecordDTO = assetServiceRecordMapper.toDto(assetServiceRecord);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAssetServiceRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetServiceRecordDTO)))
            .andExpect(status().isBadRequest());

        // Validate the AssetServiceRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkServiceDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        assetServiceRecord.setServiceDate(null);

        // Create the AssetServiceRecord, which fails.
        AssetServiceRecordDTO assetServiceRecordDTO = assetServiceRecordMapper.toDto(assetServiceRecord);

        restAssetServiceRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetServiceRecordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        assetServiceRecord.setType(null);

        // Create the AssetServiceRecord, which fails.
        AssetServiceRecordDTO assetServiceRecordDTO = assetServiceRecordMapper.toDto(assetServiceRecord);

        restAssetServiceRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetServiceRecordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAssetServiceRecords() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList
        restAssetServiceRecordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(assetServiceRecord.getId().intValue())))
            .andExpect(jsonPath("$.[*].serviceDate").value(hasItem(DEFAULT_SERVICE_DATE.toString())))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].cost").value(hasItem(sameNumber(DEFAULT_COST))))
            .andExpect(jsonPath("$.[*].nextServiceDate").value(hasItem(DEFAULT_NEXT_SERVICE_DATE.toString())))
            .andExpect(jsonPath("$.[*].warrantyClaim").value(hasItem(DEFAULT_WARRANTY_CLAIM)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAssetServiceRecordsWithEagerRelationshipsIsEnabled() throws Exception {
        when(assetServiceRecordServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restAssetServiceRecordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(assetServiceRecordServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAssetServiceRecordsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(assetServiceRecordServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restAssetServiceRecordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(assetServiceRecordRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getAssetServiceRecord() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get the assetServiceRecord
        restAssetServiceRecordMockMvc
            .perform(get(ENTITY_API_URL_ID, assetServiceRecord.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(assetServiceRecord.getId().intValue()))
            .andExpect(jsonPath("$.serviceDate").value(DEFAULT_SERVICE_DATE.toString()))
            .andExpect(jsonPath("$.type").value(DEFAULT_TYPE.toString()))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.cost").value(sameNumber(DEFAULT_COST)))
            .andExpect(jsonPath("$.nextServiceDate").value(DEFAULT_NEXT_SERVICE_DATE.toString()))
            .andExpect(jsonPath("$.warrantyClaim").value(DEFAULT_WARRANTY_CLAIM));
    }

    @Test
    @Transactional
    void getAssetServiceRecordsByIdFiltering() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        Long id = assetServiceRecord.getId();

        defaultAssetServiceRecordFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAssetServiceRecordFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAssetServiceRecordFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByServiceDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where serviceDate equals to
        defaultAssetServiceRecordFiltering("serviceDate.equals=" + DEFAULT_SERVICE_DATE, "serviceDate.equals=" + UPDATED_SERVICE_DATE);
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByServiceDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where serviceDate in
        defaultAssetServiceRecordFiltering(
            "serviceDate.in=" + DEFAULT_SERVICE_DATE + "," + UPDATED_SERVICE_DATE,
            "serviceDate.in=" + UPDATED_SERVICE_DATE
        );
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByServiceDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where serviceDate is not null
        defaultAssetServiceRecordFiltering("serviceDate.specified=true", "serviceDate.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByServiceDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where serviceDate is greater than or equal to
        defaultAssetServiceRecordFiltering(
            "serviceDate.greaterThanOrEqual=" + DEFAULT_SERVICE_DATE,
            "serviceDate.greaterThanOrEqual=" + UPDATED_SERVICE_DATE
        );
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByServiceDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where serviceDate is less than or equal to
        defaultAssetServiceRecordFiltering(
            "serviceDate.lessThanOrEqual=" + DEFAULT_SERVICE_DATE,
            "serviceDate.lessThanOrEqual=" + SMALLER_SERVICE_DATE
        );
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByServiceDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where serviceDate is less than
        defaultAssetServiceRecordFiltering("serviceDate.lessThan=" + UPDATED_SERVICE_DATE, "serviceDate.lessThan=" + DEFAULT_SERVICE_DATE);
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByServiceDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where serviceDate is greater than
        defaultAssetServiceRecordFiltering(
            "serviceDate.greaterThan=" + SMALLER_SERVICE_DATE,
            "serviceDate.greaterThan=" + DEFAULT_SERVICE_DATE
        );
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where type equals to
        defaultAssetServiceRecordFiltering("type.equals=" + DEFAULT_TYPE, "type.equals=" + UPDATED_TYPE);
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByTypeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where type in
        defaultAssetServiceRecordFiltering("type.in=" + DEFAULT_TYPE + "," + UPDATED_TYPE, "type.in=" + UPDATED_TYPE);
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where type is not null
        defaultAssetServiceRecordFiltering("type.specified=true", "type.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByCostIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where cost equals to
        defaultAssetServiceRecordFiltering("cost.equals=" + DEFAULT_COST, "cost.equals=" + UPDATED_COST);
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByCostIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where cost in
        defaultAssetServiceRecordFiltering("cost.in=" + DEFAULT_COST + "," + UPDATED_COST, "cost.in=" + UPDATED_COST);
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByCostIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where cost is not null
        defaultAssetServiceRecordFiltering("cost.specified=true", "cost.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByCostIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where cost is greater than or equal to
        defaultAssetServiceRecordFiltering("cost.greaterThanOrEqual=" + DEFAULT_COST, "cost.greaterThanOrEqual=" + UPDATED_COST);
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByCostIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where cost is less than or equal to
        defaultAssetServiceRecordFiltering("cost.lessThanOrEqual=" + DEFAULT_COST, "cost.lessThanOrEqual=" + SMALLER_COST);
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByCostIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where cost is less than
        defaultAssetServiceRecordFiltering("cost.lessThan=" + UPDATED_COST, "cost.lessThan=" + DEFAULT_COST);
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByCostIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where cost is greater than
        defaultAssetServiceRecordFiltering("cost.greaterThan=" + SMALLER_COST, "cost.greaterThan=" + DEFAULT_COST);
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByNextServiceDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where nextServiceDate equals to
        defaultAssetServiceRecordFiltering(
            "nextServiceDate.equals=" + DEFAULT_NEXT_SERVICE_DATE,
            "nextServiceDate.equals=" + UPDATED_NEXT_SERVICE_DATE
        );
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByNextServiceDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where nextServiceDate in
        defaultAssetServiceRecordFiltering(
            "nextServiceDate.in=" + DEFAULT_NEXT_SERVICE_DATE + "," + UPDATED_NEXT_SERVICE_DATE,
            "nextServiceDate.in=" + UPDATED_NEXT_SERVICE_DATE
        );
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByNextServiceDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where nextServiceDate is not null
        defaultAssetServiceRecordFiltering("nextServiceDate.specified=true", "nextServiceDate.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByNextServiceDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where nextServiceDate is greater than or equal to
        defaultAssetServiceRecordFiltering(
            "nextServiceDate.greaterThanOrEqual=" + DEFAULT_NEXT_SERVICE_DATE,
            "nextServiceDate.greaterThanOrEqual=" + UPDATED_NEXT_SERVICE_DATE
        );
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByNextServiceDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where nextServiceDate is less than or equal to
        defaultAssetServiceRecordFiltering(
            "nextServiceDate.lessThanOrEqual=" + DEFAULT_NEXT_SERVICE_DATE,
            "nextServiceDate.lessThanOrEqual=" + SMALLER_NEXT_SERVICE_DATE
        );
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByNextServiceDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where nextServiceDate is less than
        defaultAssetServiceRecordFiltering(
            "nextServiceDate.lessThan=" + UPDATED_NEXT_SERVICE_DATE,
            "nextServiceDate.lessThan=" + DEFAULT_NEXT_SERVICE_DATE
        );
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByNextServiceDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where nextServiceDate is greater than
        defaultAssetServiceRecordFiltering(
            "nextServiceDate.greaterThan=" + SMALLER_NEXT_SERVICE_DATE,
            "nextServiceDate.greaterThan=" + DEFAULT_NEXT_SERVICE_DATE
        );
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByWarrantyClaimIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where warrantyClaim equals to
        defaultAssetServiceRecordFiltering(
            "warrantyClaim.equals=" + DEFAULT_WARRANTY_CLAIM,
            "warrantyClaim.equals=" + UPDATED_WARRANTY_CLAIM
        );
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByWarrantyClaimIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where warrantyClaim in
        defaultAssetServiceRecordFiltering(
            "warrantyClaim.in=" + DEFAULT_WARRANTY_CLAIM + "," + UPDATED_WARRANTY_CLAIM,
            "warrantyClaim.in=" + UPDATED_WARRANTY_CLAIM
        );
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByWarrantyClaimIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        // Get all the assetServiceRecordList where warrantyClaim is not null
        defaultAssetServiceRecordFiltering("warrantyClaim.specified=true", "warrantyClaim.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByAssetIsEqualToSomething() throws Exception {
        Asset asset;
        if (TestUtil.findAll(em, Asset.class).isEmpty()) {
            assetServiceRecordRepository.saveAndFlush(assetServiceRecord);
            asset = AssetResourceIT.createEntity(em);
        } else {
            asset = TestUtil.findAll(em, Asset.class).get(0);
        }
        em.persist(asset);
        em.flush();
        assetServiceRecord.setAsset(asset);
        assetServiceRecordRepository.saveAndFlush(assetServiceRecord);
        Long assetId = asset.getId();
        // Get all the assetServiceRecordList where asset equals to assetId
        defaultAssetServiceRecordShouldBeFound("assetId.equals=" + assetId);

        // Get all the assetServiceRecordList where asset equals to (assetId + 1)
        defaultAssetServiceRecordShouldNotBeFound("assetId.equals=" + (assetId + 1));
    }

    @Test
    @Transactional
    void getAllAssetServiceRecordsByPerformedByIsEqualToSomething() throws Exception {
        Employee performedBy;
        if (TestUtil.findAll(em, Employee.class).isEmpty()) {
            assetServiceRecordRepository.saveAndFlush(assetServiceRecord);
            performedBy = EmployeeResourceIT.createEntity(em);
        } else {
            performedBy = TestUtil.findAll(em, Employee.class).get(0);
        }
        em.persist(performedBy);
        em.flush();
        assetServiceRecord.setPerformedBy(performedBy);
        assetServiceRecordRepository.saveAndFlush(assetServiceRecord);
        Long performedById = performedBy.getId();
        // Get all the assetServiceRecordList where performedBy equals to performedById
        defaultAssetServiceRecordShouldBeFound("performedById.equals=" + performedById);

        // Get all the assetServiceRecordList where performedBy equals to (performedById + 1)
        defaultAssetServiceRecordShouldNotBeFound("performedById.equals=" + (performedById + 1));
    }

    private void defaultAssetServiceRecordFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAssetServiceRecordShouldBeFound(shouldBeFound);
        defaultAssetServiceRecordShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAssetServiceRecordShouldBeFound(String filter) throws Exception {
        restAssetServiceRecordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(assetServiceRecord.getId().intValue())))
            .andExpect(jsonPath("$.[*].serviceDate").value(hasItem(DEFAULT_SERVICE_DATE.toString())))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].cost").value(hasItem(sameNumber(DEFAULT_COST))))
            .andExpect(jsonPath("$.[*].nextServiceDate").value(hasItem(DEFAULT_NEXT_SERVICE_DATE.toString())))
            .andExpect(jsonPath("$.[*].warrantyClaim").value(hasItem(DEFAULT_WARRANTY_CLAIM)));

        // Check, that the count call also returns 1
        restAssetServiceRecordMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAssetServiceRecordShouldNotBeFound(String filter) throws Exception {
        restAssetServiceRecordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAssetServiceRecordMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAssetServiceRecord() throws Exception {
        // Get the assetServiceRecord
        restAssetServiceRecordMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAssetServiceRecord() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the assetServiceRecord
        AssetServiceRecord updatedAssetServiceRecord = assetServiceRecordRepository.findById(assetServiceRecord.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAssetServiceRecord are not directly saved in db
        em.detach(updatedAssetServiceRecord);
        updatedAssetServiceRecord
            .serviceDate(UPDATED_SERVICE_DATE)
            .type(UPDATED_TYPE)
            .description(UPDATED_DESCRIPTION)
            .cost(UPDATED_COST)
            .nextServiceDate(UPDATED_NEXT_SERVICE_DATE)
            .warrantyClaim(UPDATED_WARRANTY_CLAIM);
        AssetServiceRecordDTO assetServiceRecordDTO = assetServiceRecordMapper.toDto(updatedAssetServiceRecord);

        restAssetServiceRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, assetServiceRecordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(assetServiceRecordDTO))
            )
            .andExpect(status().isOk());

        // Validate the AssetServiceRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAssetServiceRecordToMatchAllProperties(updatedAssetServiceRecord);
    }

    @Test
    @Transactional
    void putNonExistingAssetServiceRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        assetServiceRecord.setId(longCount.incrementAndGet());

        // Create the AssetServiceRecord
        AssetServiceRecordDTO assetServiceRecordDTO = assetServiceRecordMapper.toDto(assetServiceRecord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAssetServiceRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, assetServiceRecordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(assetServiceRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AssetServiceRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAssetServiceRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        assetServiceRecord.setId(longCount.incrementAndGet());

        // Create the AssetServiceRecord
        AssetServiceRecordDTO assetServiceRecordDTO = assetServiceRecordMapper.toDto(assetServiceRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAssetServiceRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(assetServiceRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AssetServiceRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAssetServiceRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        assetServiceRecord.setId(longCount.incrementAndGet());

        // Create the AssetServiceRecord
        AssetServiceRecordDTO assetServiceRecordDTO = assetServiceRecordMapper.toDto(assetServiceRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAssetServiceRecordMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetServiceRecordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AssetServiceRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAssetServiceRecordWithPatch() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the assetServiceRecord using partial update
        AssetServiceRecord partialUpdatedAssetServiceRecord = new AssetServiceRecord();
        partialUpdatedAssetServiceRecord.setId(assetServiceRecord.getId());

        partialUpdatedAssetServiceRecord
            .serviceDate(UPDATED_SERVICE_DATE)
            .type(UPDATED_TYPE)
            .description(UPDATED_DESCRIPTION)
            .warrantyClaim(UPDATED_WARRANTY_CLAIM);

        restAssetServiceRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAssetServiceRecord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAssetServiceRecord))
            )
            .andExpect(status().isOk());

        // Validate the AssetServiceRecord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAssetServiceRecordUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedAssetServiceRecord, assetServiceRecord),
            getPersistedAssetServiceRecord(assetServiceRecord)
        );
    }

    @Test
    @Transactional
    void fullUpdateAssetServiceRecordWithPatch() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the assetServiceRecord using partial update
        AssetServiceRecord partialUpdatedAssetServiceRecord = new AssetServiceRecord();
        partialUpdatedAssetServiceRecord.setId(assetServiceRecord.getId());

        partialUpdatedAssetServiceRecord
            .serviceDate(UPDATED_SERVICE_DATE)
            .type(UPDATED_TYPE)
            .description(UPDATED_DESCRIPTION)
            .cost(UPDATED_COST)
            .nextServiceDate(UPDATED_NEXT_SERVICE_DATE)
            .warrantyClaim(UPDATED_WARRANTY_CLAIM);

        restAssetServiceRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAssetServiceRecord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAssetServiceRecord))
            )
            .andExpect(status().isOk());

        // Validate the AssetServiceRecord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAssetServiceRecordUpdatableFieldsEquals(
            partialUpdatedAssetServiceRecord,
            getPersistedAssetServiceRecord(partialUpdatedAssetServiceRecord)
        );
    }

    @Test
    @Transactional
    void patchNonExistingAssetServiceRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        assetServiceRecord.setId(longCount.incrementAndGet());

        // Create the AssetServiceRecord
        AssetServiceRecordDTO assetServiceRecordDTO = assetServiceRecordMapper.toDto(assetServiceRecord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAssetServiceRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, assetServiceRecordDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(assetServiceRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AssetServiceRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAssetServiceRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        assetServiceRecord.setId(longCount.incrementAndGet());

        // Create the AssetServiceRecord
        AssetServiceRecordDTO assetServiceRecordDTO = assetServiceRecordMapper.toDto(assetServiceRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAssetServiceRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(assetServiceRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AssetServiceRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAssetServiceRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        assetServiceRecord.setId(longCount.incrementAndGet());

        // Create the AssetServiceRecord
        AssetServiceRecordDTO assetServiceRecordDTO = assetServiceRecordMapper.toDto(assetServiceRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAssetServiceRecordMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(assetServiceRecordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AssetServiceRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAssetServiceRecord() throws Exception {
        // Initialize the database
        insertedAssetServiceRecord = assetServiceRecordRepository.saveAndFlush(assetServiceRecord);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the assetServiceRecord
        restAssetServiceRecordMockMvc
            .perform(delete(ENTITY_API_URL_ID, assetServiceRecord.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return assetServiceRecordRepository.count();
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

    protected AssetServiceRecord getPersistedAssetServiceRecord(AssetServiceRecord assetServiceRecord) {
        return assetServiceRecordRepository.findById(assetServiceRecord.getId()).orElseThrow();
    }

    protected void assertPersistedAssetServiceRecordToMatchAllProperties(AssetServiceRecord expectedAssetServiceRecord) {
        assertAssetServiceRecordAllPropertiesEquals(expectedAssetServiceRecord, getPersistedAssetServiceRecord(expectedAssetServiceRecord));
    }

    protected void assertPersistedAssetServiceRecordToMatchUpdatableProperties(AssetServiceRecord expectedAssetServiceRecord) {
        assertAssetServiceRecordAllUpdatablePropertiesEquals(
            expectedAssetServiceRecord,
            getPersistedAssetServiceRecord(expectedAssetServiceRecord)
        );
    }
}
