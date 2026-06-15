package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.AssetAsserts.*;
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
import com.mycompany.myapp.domain.AssetCategory;
import com.mycompany.myapp.domain.CountryOfOrigin;
import com.mycompany.myapp.domain.Department;
import com.mycompany.myapp.domain.Location;
import com.mycompany.myapp.domain.Manufacturer;
import com.mycompany.myapp.domain.Supplier;
import com.mycompany.myapp.domain.enumeration.AssetStatus;
import com.mycompany.myapp.repository.AssetRepository;
import com.mycompany.myapp.service.AssetService;
import com.mycompany.myapp.service.dto.AssetDTO;
import com.mycompany.myapp.service.mapper.AssetMapper;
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
 * Integration tests for the {@link AssetResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class AssetResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_SERIAL_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_SERIAL_NUMBER = "BBBBBBBBBB";

    private static final String DEFAULT_MODEL = "AAAAAAAAAA";
    private static final String UPDATED_MODEL = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_PURCHASE_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_PURCHASE_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_PURCHASE_DATE = LocalDate.ofEpochDay(-1L);

    private static final LocalDate DEFAULT_WARRANTY_UNTIL = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_WARRANTY_UNTIL = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_WARRANTY_UNTIL = LocalDate.ofEpochDay(-1L);

    private static final BigDecimal DEFAULT_ORIGINAL_COST = new BigDecimal(1);
    private static final BigDecimal UPDATED_ORIGINAL_COST = new BigDecimal(2);
    private static final BigDecimal SMALLER_ORIGINAL_COST = new BigDecimal(1 - 1);

    private static final BigDecimal DEFAULT_CURRENT_VALUE = new BigDecimal(1);
    private static final BigDecimal UPDATED_CURRENT_VALUE = new BigDecimal(2);
    private static final BigDecimal SMALLER_CURRENT_VALUE = new BigDecimal(1 - 1);

    private static final AssetStatus DEFAULT_STATUS = AssetStatus.AVAILABLE;
    private static final AssetStatus UPDATED_STATUS = AssetStatus.IN_USE;

    private static final String DEFAULT_NOTE = "AAAAAAAAAA";
    private static final String UPDATED_NOTE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/assets";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AssetRepository assetRepository;

    @Mock
    private AssetRepository assetRepositoryMock;

    @Autowired
    private AssetMapper assetMapper;

    @Mock
    private AssetService assetServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAssetMockMvc;

    private Asset asset;

    private Asset insertedAsset;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Asset createEntity(EntityManager em) {
        Asset asset = new Asset()
            .code(DEFAULT_CODE)
            .name(DEFAULT_NAME)
            .serialNumber(DEFAULT_SERIAL_NUMBER)
            .model(DEFAULT_MODEL)
            .purchaseDate(DEFAULT_PURCHASE_DATE)
            .warrantyUntil(DEFAULT_WARRANTY_UNTIL)
            .originalCost(DEFAULT_ORIGINAL_COST)
            .currentValue(DEFAULT_CURRENT_VALUE)
            .status(DEFAULT_STATUS)
            .note(DEFAULT_NOTE);
        // Add required entity
        AssetCategory assetCategory;
        if (TestUtil.findAll(em, AssetCategory.class).isEmpty()) {
            assetCategory = AssetCategoryResourceIT.createEntity();
            em.persist(assetCategory);
            em.flush();
        } else {
            assetCategory = TestUtil.findAll(em, AssetCategory.class).get(0);
        }
        asset.setCategory(assetCategory);
        // Add required entity
        Department department;
        if (TestUtil.findAll(em, Department.class).isEmpty()) {
            department = DepartmentResourceIT.createEntity();
            em.persist(department);
            em.flush();
        } else {
            department = TestUtil.findAll(em, Department.class).get(0);
        }
        asset.setDepartment(department);
        return asset;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Asset createUpdatedEntity(EntityManager em) {
        Asset updatedAsset = new Asset()
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .serialNumber(UPDATED_SERIAL_NUMBER)
            .model(UPDATED_MODEL)
            .purchaseDate(UPDATED_PURCHASE_DATE)
            .warrantyUntil(UPDATED_WARRANTY_UNTIL)
            .originalCost(UPDATED_ORIGINAL_COST)
            .currentValue(UPDATED_CURRENT_VALUE)
            .status(UPDATED_STATUS)
            .note(UPDATED_NOTE);
        // Add required entity
        AssetCategory assetCategory;
        if (TestUtil.findAll(em, AssetCategory.class).isEmpty()) {
            assetCategory = AssetCategoryResourceIT.createUpdatedEntity();
            em.persist(assetCategory);
            em.flush();
        } else {
            assetCategory = TestUtil.findAll(em, AssetCategory.class).get(0);
        }
        updatedAsset.setCategory(assetCategory);
        // Add required entity
        Department department;
        if (TestUtil.findAll(em, Department.class).isEmpty()) {
            department = DepartmentResourceIT.createUpdatedEntity();
            em.persist(department);
            em.flush();
        } else {
            department = TestUtil.findAll(em, Department.class).get(0);
        }
        updatedAsset.setDepartment(department);
        return updatedAsset;
    }

    @BeforeEach
    void initTest() {
        asset = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedAsset != null) {
            assetRepository.delete(insertedAsset);
            insertedAsset = null;
        }
    }

    @Test
    @Transactional
    void createAsset() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Asset
        AssetDTO assetDTO = assetMapper.toDto(asset);
        var returnedAssetDTO = om.readValue(
            restAssetMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AssetDTO.class
        );

        // Validate the Asset in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAsset = assetMapper.toEntity(returnedAssetDTO);
        assertAssetUpdatableFieldsEquals(returnedAsset, getPersistedAsset(returnedAsset));

        insertedAsset = returnedAsset;
    }

    @Test
    @Transactional
    void createAssetWithExistingId() throws Exception {
        // Create the Asset with an existing ID
        asset.setId(1L);
        AssetDTO assetDTO = assetMapper.toDto(asset);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAssetMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Asset in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        asset.setCode(null);

        // Create the Asset, which fails.
        AssetDTO assetDTO = assetMapper.toDto(asset);

        restAssetMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        asset.setName(null);

        // Create the Asset, which fails.
        AssetDTO assetDTO = assetMapper.toDto(asset);

        restAssetMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkOriginalCostIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        asset.setOriginalCost(null);

        // Create the Asset, which fails.
        AssetDTO assetDTO = assetMapper.toDto(asset);

        restAssetMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        asset.setStatus(null);

        // Create the Asset, which fails.
        AssetDTO assetDTO = assetMapper.toDto(asset);

        restAssetMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAssets() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList
        restAssetMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(asset.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].serialNumber").value(hasItem(DEFAULT_SERIAL_NUMBER)))
            .andExpect(jsonPath("$.[*].model").value(hasItem(DEFAULT_MODEL)))
            .andExpect(jsonPath("$.[*].purchaseDate").value(hasItem(DEFAULT_PURCHASE_DATE.toString())))
            .andExpect(jsonPath("$.[*].warrantyUntil").value(hasItem(DEFAULT_WARRANTY_UNTIL.toString())))
            .andExpect(jsonPath("$.[*].originalCost").value(hasItem(sameNumber(DEFAULT_ORIGINAL_COST))))
            .andExpect(jsonPath("$.[*].currentValue").value(hasItem(sameNumber(DEFAULT_CURRENT_VALUE))))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].note").value(hasItem(DEFAULT_NOTE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAssetsWithEagerRelationshipsIsEnabled() throws Exception {
        when(assetServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restAssetMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(assetServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAssetsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(assetServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restAssetMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(assetRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getAsset() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get the asset
        restAssetMockMvc
            .perform(get(ENTITY_API_URL_ID, asset.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(asset.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.serialNumber").value(DEFAULT_SERIAL_NUMBER))
            .andExpect(jsonPath("$.model").value(DEFAULT_MODEL))
            .andExpect(jsonPath("$.purchaseDate").value(DEFAULT_PURCHASE_DATE.toString()))
            .andExpect(jsonPath("$.warrantyUntil").value(DEFAULT_WARRANTY_UNTIL.toString()))
            .andExpect(jsonPath("$.originalCost").value(sameNumber(DEFAULT_ORIGINAL_COST)))
            .andExpect(jsonPath("$.currentValue").value(sameNumber(DEFAULT_CURRENT_VALUE)))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.note").value(DEFAULT_NOTE));
    }

    @Test
    @Transactional
    void getAssetsByIdFiltering() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        Long id = asset.getId();

        defaultAssetFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAssetFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAssetFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAssetsByCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where code equals to
        defaultAssetFiltering("code.equals=" + DEFAULT_CODE, "code.equals=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAssetsByCodeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where code in
        defaultAssetFiltering("code.in=" + DEFAULT_CODE + "," + UPDATED_CODE, "code.in=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAssetsByCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where code is not null
        defaultAssetFiltering("code.specified=true", "code.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetsByCodeContainsSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where code contains
        defaultAssetFiltering("code.contains=" + DEFAULT_CODE, "code.contains=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAssetsByCodeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where code does not contain
        defaultAssetFiltering("code.doesNotContain=" + UPDATED_CODE, "code.doesNotContain=" + DEFAULT_CODE);
    }

    @Test
    @Transactional
    void getAllAssetsByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where name equals to
        defaultAssetFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAssetsByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where name in
        defaultAssetFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAssetsByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where name is not null
        defaultAssetFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetsByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where name contains
        defaultAssetFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAssetsByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where name does not contain
        defaultAssetFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    @Test
    @Transactional
    void getAllAssetsBySerialNumberIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where serialNumber equals to
        defaultAssetFiltering("serialNumber.equals=" + DEFAULT_SERIAL_NUMBER, "serialNumber.equals=" + UPDATED_SERIAL_NUMBER);
    }

    @Test
    @Transactional
    void getAllAssetsBySerialNumberIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where serialNumber in
        defaultAssetFiltering(
            "serialNumber.in=" + DEFAULT_SERIAL_NUMBER + "," + UPDATED_SERIAL_NUMBER,
            "serialNumber.in=" + UPDATED_SERIAL_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllAssetsBySerialNumberIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where serialNumber is not null
        defaultAssetFiltering("serialNumber.specified=true", "serialNumber.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetsBySerialNumberContainsSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where serialNumber contains
        defaultAssetFiltering("serialNumber.contains=" + DEFAULT_SERIAL_NUMBER, "serialNumber.contains=" + UPDATED_SERIAL_NUMBER);
    }

    @Test
    @Transactional
    void getAllAssetsBySerialNumberNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where serialNumber does not contain
        defaultAssetFiltering(
            "serialNumber.doesNotContain=" + UPDATED_SERIAL_NUMBER,
            "serialNumber.doesNotContain=" + DEFAULT_SERIAL_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllAssetsByModelIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where model equals to
        defaultAssetFiltering("model.equals=" + DEFAULT_MODEL, "model.equals=" + UPDATED_MODEL);
    }

    @Test
    @Transactional
    void getAllAssetsByModelIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where model in
        defaultAssetFiltering("model.in=" + DEFAULT_MODEL + "," + UPDATED_MODEL, "model.in=" + UPDATED_MODEL);
    }

    @Test
    @Transactional
    void getAllAssetsByModelIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where model is not null
        defaultAssetFiltering("model.specified=true", "model.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetsByModelContainsSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where model contains
        defaultAssetFiltering("model.contains=" + DEFAULT_MODEL, "model.contains=" + UPDATED_MODEL);
    }

    @Test
    @Transactional
    void getAllAssetsByModelNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where model does not contain
        defaultAssetFiltering("model.doesNotContain=" + UPDATED_MODEL, "model.doesNotContain=" + DEFAULT_MODEL);
    }

    @Test
    @Transactional
    void getAllAssetsByPurchaseDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where purchaseDate equals to
        defaultAssetFiltering("purchaseDate.equals=" + DEFAULT_PURCHASE_DATE, "purchaseDate.equals=" + UPDATED_PURCHASE_DATE);
    }

    @Test
    @Transactional
    void getAllAssetsByPurchaseDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where purchaseDate in
        defaultAssetFiltering(
            "purchaseDate.in=" + DEFAULT_PURCHASE_DATE + "," + UPDATED_PURCHASE_DATE,
            "purchaseDate.in=" + UPDATED_PURCHASE_DATE
        );
    }

    @Test
    @Transactional
    void getAllAssetsByPurchaseDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where purchaseDate is not null
        defaultAssetFiltering("purchaseDate.specified=true", "purchaseDate.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetsByPurchaseDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where purchaseDate is greater than or equal to
        defaultAssetFiltering(
            "purchaseDate.greaterThanOrEqual=" + DEFAULT_PURCHASE_DATE,
            "purchaseDate.greaterThanOrEqual=" + UPDATED_PURCHASE_DATE
        );
    }

    @Test
    @Transactional
    void getAllAssetsByPurchaseDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where purchaseDate is less than or equal to
        defaultAssetFiltering(
            "purchaseDate.lessThanOrEqual=" + DEFAULT_PURCHASE_DATE,
            "purchaseDate.lessThanOrEqual=" + SMALLER_PURCHASE_DATE
        );
    }

    @Test
    @Transactional
    void getAllAssetsByPurchaseDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where purchaseDate is less than
        defaultAssetFiltering("purchaseDate.lessThan=" + UPDATED_PURCHASE_DATE, "purchaseDate.lessThan=" + DEFAULT_PURCHASE_DATE);
    }

    @Test
    @Transactional
    void getAllAssetsByPurchaseDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where purchaseDate is greater than
        defaultAssetFiltering("purchaseDate.greaterThan=" + SMALLER_PURCHASE_DATE, "purchaseDate.greaterThan=" + DEFAULT_PURCHASE_DATE);
    }

    @Test
    @Transactional
    void getAllAssetsByWarrantyUntilIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where warrantyUntil equals to
        defaultAssetFiltering("warrantyUntil.equals=" + DEFAULT_WARRANTY_UNTIL, "warrantyUntil.equals=" + UPDATED_WARRANTY_UNTIL);
    }

    @Test
    @Transactional
    void getAllAssetsByWarrantyUntilIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where warrantyUntil in
        defaultAssetFiltering(
            "warrantyUntil.in=" + DEFAULT_WARRANTY_UNTIL + "," + UPDATED_WARRANTY_UNTIL,
            "warrantyUntil.in=" + UPDATED_WARRANTY_UNTIL
        );
    }

    @Test
    @Transactional
    void getAllAssetsByWarrantyUntilIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where warrantyUntil is not null
        defaultAssetFiltering("warrantyUntil.specified=true", "warrantyUntil.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetsByWarrantyUntilIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where warrantyUntil is greater than or equal to
        defaultAssetFiltering(
            "warrantyUntil.greaterThanOrEqual=" + DEFAULT_WARRANTY_UNTIL,
            "warrantyUntil.greaterThanOrEqual=" + UPDATED_WARRANTY_UNTIL
        );
    }

    @Test
    @Transactional
    void getAllAssetsByWarrantyUntilIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where warrantyUntil is less than or equal to
        defaultAssetFiltering(
            "warrantyUntil.lessThanOrEqual=" + DEFAULT_WARRANTY_UNTIL,
            "warrantyUntil.lessThanOrEqual=" + SMALLER_WARRANTY_UNTIL
        );
    }

    @Test
    @Transactional
    void getAllAssetsByWarrantyUntilIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where warrantyUntil is less than
        defaultAssetFiltering("warrantyUntil.lessThan=" + UPDATED_WARRANTY_UNTIL, "warrantyUntil.lessThan=" + DEFAULT_WARRANTY_UNTIL);
    }

    @Test
    @Transactional
    void getAllAssetsByWarrantyUntilIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where warrantyUntil is greater than
        defaultAssetFiltering("warrantyUntil.greaterThan=" + SMALLER_WARRANTY_UNTIL, "warrantyUntil.greaterThan=" + DEFAULT_WARRANTY_UNTIL);
    }

    @Test
    @Transactional
    void getAllAssetsByOriginalCostIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where originalCost equals to
        defaultAssetFiltering("originalCost.equals=" + DEFAULT_ORIGINAL_COST, "originalCost.equals=" + UPDATED_ORIGINAL_COST);
    }

    @Test
    @Transactional
    void getAllAssetsByOriginalCostIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where originalCost in
        defaultAssetFiltering(
            "originalCost.in=" + DEFAULT_ORIGINAL_COST + "," + UPDATED_ORIGINAL_COST,
            "originalCost.in=" + UPDATED_ORIGINAL_COST
        );
    }

    @Test
    @Transactional
    void getAllAssetsByOriginalCostIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where originalCost is not null
        defaultAssetFiltering("originalCost.specified=true", "originalCost.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetsByOriginalCostIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where originalCost is greater than or equal to
        defaultAssetFiltering(
            "originalCost.greaterThanOrEqual=" + DEFAULT_ORIGINAL_COST,
            "originalCost.greaterThanOrEqual=" + UPDATED_ORIGINAL_COST
        );
    }

    @Test
    @Transactional
    void getAllAssetsByOriginalCostIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where originalCost is less than or equal to
        defaultAssetFiltering(
            "originalCost.lessThanOrEqual=" + DEFAULT_ORIGINAL_COST,
            "originalCost.lessThanOrEqual=" + SMALLER_ORIGINAL_COST
        );
    }

    @Test
    @Transactional
    void getAllAssetsByOriginalCostIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where originalCost is less than
        defaultAssetFiltering("originalCost.lessThan=" + UPDATED_ORIGINAL_COST, "originalCost.lessThan=" + DEFAULT_ORIGINAL_COST);
    }

    @Test
    @Transactional
    void getAllAssetsByOriginalCostIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where originalCost is greater than
        defaultAssetFiltering("originalCost.greaterThan=" + SMALLER_ORIGINAL_COST, "originalCost.greaterThan=" + DEFAULT_ORIGINAL_COST);
    }

    @Test
    @Transactional
    void getAllAssetsByCurrentValueIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where currentValue equals to
        defaultAssetFiltering("currentValue.equals=" + DEFAULT_CURRENT_VALUE, "currentValue.equals=" + UPDATED_CURRENT_VALUE);
    }

    @Test
    @Transactional
    void getAllAssetsByCurrentValueIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where currentValue in
        defaultAssetFiltering(
            "currentValue.in=" + DEFAULT_CURRENT_VALUE + "," + UPDATED_CURRENT_VALUE,
            "currentValue.in=" + UPDATED_CURRENT_VALUE
        );
    }

    @Test
    @Transactional
    void getAllAssetsByCurrentValueIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where currentValue is not null
        defaultAssetFiltering("currentValue.specified=true", "currentValue.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetsByCurrentValueIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where currentValue is greater than or equal to
        defaultAssetFiltering(
            "currentValue.greaterThanOrEqual=" + DEFAULT_CURRENT_VALUE,
            "currentValue.greaterThanOrEqual=" + UPDATED_CURRENT_VALUE
        );
    }

    @Test
    @Transactional
    void getAllAssetsByCurrentValueIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where currentValue is less than or equal to
        defaultAssetFiltering(
            "currentValue.lessThanOrEqual=" + DEFAULT_CURRENT_VALUE,
            "currentValue.lessThanOrEqual=" + SMALLER_CURRENT_VALUE
        );
    }

    @Test
    @Transactional
    void getAllAssetsByCurrentValueIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where currentValue is less than
        defaultAssetFiltering("currentValue.lessThan=" + UPDATED_CURRENT_VALUE, "currentValue.lessThan=" + DEFAULT_CURRENT_VALUE);
    }

    @Test
    @Transactional
    void getAllAssetsByCurrentValueIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where currentValue is greater than
        defaultAssetFiltering("currentValue.greaterThan=" + SMALLER_CURRENT_VALUE, "currentValue.greaterThan=" + DEFAULT_CURRENT_VALUE);
    }

    @Test
    @Transactional
    void getAllAssetsByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where status equals to
        defaultAssetFiltering("status.equals=" + DEFAULT_STATUS, "status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllAssetsByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where status in
        defaultAssetFiltering("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS, "status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllAssetsByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        // Get all the assetList where status is not null
        defaultAssetFiltering("status.specified=true", "status.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetsByCategoryIsEqualToSomething() throws Exception {
        AssetCategory category;
        if (TestUtil.findAll(em, AssetCategory.class).isEmpty()) {
            assetRepository.saveAndFlush(asset);
            category = AssetCategoryResourceIT.createEntity();
        } else {
            category = TestUtil.findAll(em, AssetCategory.class).get(0);
        }
        em.persist(category);
        em.flush();
        asset.setCategory(category);
        assetRepository.saveAndFlush(asset);
        Long categoryId = category.getId();
        // Get all the assetList where category equals to categoryId
        defaultAssetShouldBeFound("categoryId.equals=" + categoryId);

        // Get all the assetList where category equals to (categoryId + 1)
        defaultAssetShouldNotBeFound("categoryId.equals=" + (categoryId + 1));
    }

    @Test
    @Transactional
    void getAllAssetsByDepartmentIsEqualToSomething() throws Exception {
        Department department;
        if (TestUtil.findAll(em, Department.class).isEmpty()) {
            assetRepository.saveAndFlush(asset);
            department = DepartmentResourceIT.createEntity();
        } else {
            department = TestUtil.findAll(em, Department.class).get(0);
        }
        em.persist(department);
        em.flush();
        asset.setDepartment(department);
        assetRepository.saveAndFlush(asset);
        Long departmentId = department.getId();
        // Get all the assetList where department equals to departmentId
        defaultAssetShouldBeFound("departmentId.equals=" + departmentId);

        // Get all the assetList where department equals to (departmentId + 1)
        defaultAssetShouldNotBeFound("departmentId.equals=" + (departmentId + 1));
    }

    @Test
    @Transactional
    void getAllAssetsByLocationIsEqualToSomething() throws Exception {
        Location location;
        if (TestUtil.findAll(em, Location.class).isEmpty()) {
            assetRepository.saveAndFlush(asset);
            location = LocationResourceIT.createEntity();
        } else {
            location = TestUtil.findAll(em, Location.class).get(0);
        }
        em.persist(location);
        em.flush();
        asset.setLocation(location);
        assetRepository.saveAndFlush(asset);
        Long locationId = location.getId();
        // Get all the assetList where location equals to locationId
        defaultAssetShouldBeFound("locationId.equals=" + locationId);

        // Get all the assetList where location equals to (locationId + 1)
        defaultAssetShouldNotBeFound("locationId.equals=" + (locationId + 1));
    }

    @Test
    @Transactional
    void getAllAssetsBySupplierIsEqualToSomething() throws Exception {
        Supplier supplier;
        if (TestUtil.findAll(em, Supplier.class).isEmpty()) {
            assetRepository.saveAndFlush(asset);
            supplier = SupplierResourceIT.createEntity();
        } else {
            supplier = TestUtil.findAll(em, Supplier.class).get(0);
        }
        em.persist(supplier);
        em.flush();
        asset.setSupplier(supplier);
        assetRepository.saveAndFlush(asset);
        Long supplierId = supplier.getId();
        // Get all the assetList where supplier equals to supplierId
        defaultAssetShouldBeFound("supplierId.equals=" + supplierId);

        // Get all the assetList where supplier equals to (supplierId + 1)
        defaultAssetShouldNotBeFound("supplierId.equals=" + (supplierId + 1));
    }

    @Test
    @Transactional
    void getAllAssetsByManufacturerIsEqualToSomething() throws Exception {
        Manufacturer manufacturer;
        if (TestUtil.findAll(em, Manufacturer.class).isEmpty()) {
            assetRepository.saveAndFlush(asset);
            manufacturer = ManufacturerResourceIT.createEntity();
        } else {
            manufacturer = TestUtil.findAll(em, Manufacturer.class).get(0);
        }
        em.persist(manufacturer);
        em.flush();
        asset.setManufacturer(manufacturer);
        assetRepository.saveAndFlush(asset);
        Long manufacturerId = manufacturer.getId();
        // Get all the assetList where manufacturer equals to manufacturerId
        defaultAssetShouldBeFound("manufacturerId.equals=" + manufacturerId);

        // Get all the assetList where manufacturer equals to (manufacturerId + 1)
        defaultAssetShouldNotBeFound("manufacturerId.equals=" + (manufacturerId + 1));
    }

    @Test
    @Transactional
    void getAllAssetsByCountryOfOriginIsEqualToSomething() throws Exception {
        CountryOfOrigin countryOfOrigin;
        if (TestUtil.findAll(em, CountryOfOrigin.class).isEmpty()) {
            assetRepository.saveAndFlush(asset);
            countryOfOrigin = CountryOfOriginResourceIT.createEntity();
        } else {
            countryOfOrigin = TestUtil.findAll(em, CountryOfOrigin.class).get(0);
        }
        em.persist(countryOfOrigin);
        em.flush();
        asset.setCountryOfOrigin(countryOfOrigin);
        assetRepository.saveAndFlush(asset);
        Long countryOfOriginId = countryOfOrigin.getId();
        // Get all the assetList where countryOfOrigin equals to countryOfOriginId
        defaultAssetShouldBeFound("countryOfOriginId.equals=" + countryOfOriginId);

        // Get all the assetList where countryOfOrigin equals to (countryOfOriginId + 1)
        defaultAssetShouldNotBeFound("countryOfOriginId.equals=" + (countryOfOriginId + 1));
    }

    private void defaultAssetFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAssetShouldBeFound(shouldBeFound);
        defaultAssetShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAssetShouldBeFound(String filter) throws Exception {
        restAssetMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(asset.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].serialNumber").value(hasItem(DEFAULT_SERIAL_NUMBER)))
            .andExpect(jsonPath("$.[*].model").value(hasItem(DEFAULT_MODEL)))
            .andExpect(jsonPath("$.[*].purchaseDate").value(hasItem(DEFAULT_PURCHASE_DATE.toString())))
            .andExpect(jsonPath("$.[*].warrantyUntil").value(hasItem(DEFAULT_WARRANTY_UNTIL.toString())))
            .andExpect(jsonPath("$.[*].originalCost").value(hasItem(sameNumber(DEFAULT_ORIGINAL_COST))))
            .andExpect(jsonPath("$.[*].currentValue").value(hasItem(sameNumber(DEFAULT_CURRENT_VALUE))))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].note").value(hasItem(DEFAULT_NOTE)));

        // Check, that the count call also returns 1
        restAssetMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAssetShouldNotBeFound(String filter) throws Exception {
        restAssetMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAssetMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAsset() throws Exception {
        // Get the asset
        restAssetMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAsset() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the asset
        Asset updatedAsset = assetRepository.findById(asset.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAsset are not directly saved in db
        em.detach(updatedAsset);
        updatedAsset
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .serialNumber(UPDATED_SERIAL_NUMBER)
            .model(UPDATED_MODEL)
            .purchaseDate(UPDATED_PURCHASE_DATE)
            .warrantyUntil(UPDATED_WARRANTY_UNTIL)
            .originalCost(UPDATED_ORIGINAL_COST)
            .currentValue(UPDATED_CURRENT_VALUE)
            .status(UPDATED_STATUS)
            .note(UPDATED_NOTE);
        AssetDTO assetDTO = assetMapper.toDto(updatedAsset);

        restAssetMockMvc
            .perform(
                put(ENTITY_API_URL_ID, assetDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetDTO))
            )
            .andExpect(status().isOk());

        // Validate the Asset in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAssetToMatchAllProperties(updatedAsset);
    }

    @Test
    @Transactional
    void putNonExistingAsset() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        asset.setId(longCount.incrementAndGet());

        // Create the Asset
        AssetDTO assetDTO = assetMapper.toDto(asset);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAssetMockMvc
            .perform(
                put(ENTITY_API_URL_ID, assetDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Asset in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAsset() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        asset.setId(longCount.incrementAndGet());

        // Create the Asset
        AssetDTO assetDTO = assetMapper.toDto(asset);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAssetMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(assetDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Asset in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAsset() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        asset.setId(longCount.incrementAndGet());

        // Create the Asset
        AssetDTO assetDTO = assetMapper.toDto(asset);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAssetMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Asset in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAssetWithPatch() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the asset using partial update
        Asset partialUpdatedAsset = new Asset();
        partialUpdatedAsset.setId(asset.getId());

        partialUpdatedAsset
            .code(UPDATED_CODE)
            .serialNumber(UPDATED_SERIAL_NUMBER)
            .warrantyUntil(UPDATED_WARRANTY_UNTIL)
            .status(UPDATED_STATUS)
            .note(UPDATED_NOTE);

        restAssetMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAsset.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAsset))
            )
            .andExpect(status().isOk());

        // Validate the Asset in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAssetUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedAsset, asset), getPersistedAsset(asset));
    }

    @Test
    @Transactional
    void fullUpdateAssetWithPatch() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the asset using partial update
        Asset partialUpdatedAsset = new Asset();
        partialUpdatedAsset.setId(asset.getId());

        partialUpdatedAsset
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .serialNumber(UPDATED_SERIAL_NUMBER)
            .model(UPDATED_MODEL)
            .purchaseDate(UPDATED_PURCHASE_DATE)
            .warrantyUntil(UPDATED_WARRANTY_UNTIL)
            .originalCost(UPDATED_ORIGINAL_COST)
            .currentValue(UPDATED_CURRENT_VALUE)
            .status(UPDATED_STATUS)
            .note(UPDATED_NOTE);

        restAssetMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAsset.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAsset))
            )
            .andExpect(status().isOk());

        // Validate the Asset in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAssetUpdatableFieldsEquals(partialUpdatedAsset, getPersistedAsset(partialUpdatedAsset));
    }

    @Test
    @Transactional
    void patchNonExistingAsset() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        asset.setId(longCount.incrementAndGet());

        // Create the Asset
        AssetDTO assetDTO = assetMapper.toDto(asset);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAssetMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, assetDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(assetDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Asset in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAsset() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        asset.setId(longCount.incrementAndGet());

        // Create the Asset
        AssetDTO assetDTO = assetMapper.toDto(asset);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAssetMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(assetDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Asset in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAsset() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        asset.setId(longCount.incrementAndGet());

        // Create the Asset
        AssetDTO assetDTO = assetMapper.toDto(asset);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAssetMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(assetDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Asset in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAsset() throws Exception {
        // Initialize the database
        insertedAsset = assetRepository.saveAndFlush(asset);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the asset
        restAssetMockMvc
            .perform(delete(ENTITY_API_URL_ID, asset.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return assetRepository.count();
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

    protected Asset getPersistedAsset(Asset asset) {
        return assetRepository.findById(asset.getId()).orElseThrow();
    }

    protected void assertPersistedAssetToMatchAllProperties(Asset expectedAsset) {
        assertAssetAllPropertiesEquals(expectedAsset, getPersistedAsset(expectedAsset));
    }

    protected void assertPersistedAssetToMatchUpdatableProperties(Asset expectedAsset) {
        assertAssetAllUpdatablePropertiesEquals(expectedAsset, getPersistedAsset(expectedAsset));
    }
}
