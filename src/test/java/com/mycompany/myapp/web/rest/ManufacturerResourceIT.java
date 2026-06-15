package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.ManufacturerAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Manufacturer;
import com.mycompany.myapp.repository.ManufacturerRepository;
import com.mycompany.myapp.service.dto.ManufacturerDTO;
import com.mycompany.myapp.service.mapper.ManufacturerMapper;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link ManufacturerResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ManufacturerResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_PHONE = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String DEFAULT_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_ADDRESS = "BBBBBBBBBB";

    private static final String DEFAULT_WEBSITE = "AAAAAAAAAA";
    private static final String UPDATED_WEBSITE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/manufacturers";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ManufacturerRepository manufacturerRepository;

    @Autowired
    private ManufacturerMapper manufacturerMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restManufacturerMockMvc;

    private Manufacturer manufacturer;

    private Manufacturer insertedManufacturer;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Manufacturer createEntity() {
        return new Manufacturer()
            .code(DEFAULT_CODE)
            .name(DEFAULT_NAME)
            .phone(DEFAULT_PHONE)
            .email(DEFAULT_EMAIL)
            .address(DEFAULT_ADDRESS)
            .website(DEFAULT_WEBSITE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Manufacturer createUpdatedEntity() {
        return new Manufacturer()
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .phone(UPDATED_PHONE)
            .email(UPDATED_EMAIL)
            .address(UPDATED_ADDRESS)
            .website(UPDATED_WEBSITE);
    }

    @BeforeEach
    void initTest() {
        manufacturer = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedManufacturer != null) {
            manufacturerRepository.delete(insertedManufacturer);
            insertedManufacturer = null;
        }
    }

    @Test
    @Transactional
    void createManufacturer() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Manufacturer
        ManufacturerDTO manufacturerDTO = manufacturerMapper.toDto(manufacturer);
        var returnedManufacturerDTO = om.readValue(
            restManufacturerMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(manufacturerDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ManufacturerDTO.class
        );

        // Validate the Manufacturer in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedManufacturer = manufacturerMapper.toEntity(returnedManufacturerDTO);
        assertManufacturerUpdatableFieldsEquals(returnedManufacturer, getPersistedManufacturer(returnedManufacturer));

        insertedManufacturer = returnedManufacturer;
    }

    @Test
    @Transactional
    void createManufacturerWithExistingId() throws Exception {
        // Create the Manufacturer with an existing ID
        manufacturer.setId(1L);
        ManufacturerDTO manufacturerDTO = manufacturerMapper.toDto(manufacturer);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restManufacturerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(manufacturerDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Manufacturer in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        manufacturer.setCode(null);

        // Create the Manufacturer, which fails.
        ManufacturerDTO manufacturerDTO = manufacturerMapper.toDto(manufacturer);

        restManufacturerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(manufacturerDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        manufacturer.setName(null);

        // Create the Manufacturer, which fails.
        ManufacturerDTO manufacturerDTO = manufacturerMapper.toDto(manufacturer);

        restManufacturerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(manufacturerDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllManufacturers() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList
        restManufacturerMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(manufacturer.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].address").value(hasItem(DEFAULT_ADDRESS)))
            .andExpect(jsonPath("$.[*].website").value(hasItem(DEFAULT_WEBSITE)));
    }

    @Test
    @Transactional
    void getManufacturer() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get the manufacturer
        restManufacturerMockMvc
            .perform(get(ENTITY_API_URL_ID, manufacturer.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(manufacturer.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.phone").value(DEFAULT_PHONE))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL))
            .andExpect(jsonPath("$.address").value(DEFAULT_ADDRESS))
            .andExpect(jsonPath("$.website").value(DEFAULT_WEBSITE));
    }

    @Test
    @Transactional
    void getManufacturersByIdFiltering() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        Long id = manufacturer.getId();

        defaultManufacturerFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultManufacturerFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultManufacturerFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllManufacturersByCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where code equals to
        defaultManufacturerFiltering("code.equals=" + DEFAULT_CODE, "code.equals=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllManufacturersByCodeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where code in
        defaultManufacturerFiltering("code.in=" + DEFAULT_CODE + "," + UPDATED_CODE, "code.in=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllManufacturersByCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where code is not null
        defaultManufacturerFiltering("code.specified=true", "code.specified=false");
    }

    @Test
    @Transactional
    void getAllManufacturersByCodeContainsSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where code contains
        defaultManufacturerFiltering("code.contains=" + DEFAULT_CODE, "code.contains=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllManufacturersByCodeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where code does not contain
        defaultManufacturerFiltering("code.doesNotContain=" + UPDATED_CODE, "code.doesNotContain=" + DEFAULT_CODE);
    }

    @Test
    @Transactional
    void getAllManufacturersByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where name equals to
        defaultManufacturerFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllManufacturersByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where name in
        defaultManufacturerFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllManufacturersByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where name is not null
        defaultManufacturerFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllManufacturersByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where name contains
        defaultManufacturerFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllManufacturersByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where name does not contain
        defaultManufacturerFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    @Test
    @Transactional
    void getAllManufacturersByPhoneIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where phone equals to
        defaultManufacturerFiltering("phone.equals=" + DEFAULT_PHONE, "phone.equals=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllManufacturersByPhoneIsInShouldWork() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where phone in
        defaultManufacturerFiltering("phone.in=" + DEFAULT_PHONE + "," + UPDATED_PHONE, "phone.in=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllManufacturersByPhoneIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where phone is not null
        defaultManufacturerFiltering("phone.specified=true", "phone.specified=false");
    }

    @Test
    @Transactional
    void getAllManufacturersByPhoneContainsSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where phone contains
        defaultManufacturerFiltering("phone.contains=" + DEFAULT_PHONE, "phone.contains=" + UPDATED_PHONE);
    }

    @Test
    @Transactional
    void getAllManufacturersByPhoneNotContainsSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where phone does not contain
        defaultManufacturerFiltering("phone.doesNotContain=" + UPDATED_PHONE, "phone.doesNotContain=" + DEFAULT_PHONE);
    }

    @Test
    @Transactional
    void getAllManufacturersByEmailIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where email equals to
        defaultManufacturerFiltering("email.equals=" + DEFAULT_EMAIL, "email.equals=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllManufacturersByEmailIsInShouldWork() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where email in
        defaultManufacturerFiltering("email.in=" + DEFAULT_EMAIL + "," + UPDATED_EMAIL, "email.in=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllManufacturersByEmailIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where email is not null
        defaultManufacturerFiltering("email.specified=true", "email.specified=false");
    }

    @Test
    @Transactional
    void getAllManufacturersByEmailContainsSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where email contains
        defaultManufacturerFiltering("email.contains=" + DEFAULT_EMAIL, "email.contains=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllManufacturersByEmailNotContainsSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where email does not contain
        defaultManufacturerFiltering("email.doesNotContain=" + UPDATED_EMAIL, "email.doesNotContain=" + DEFAULT_EMAIL);
    }

    @Test
    @Transactional
    void getAllManufacturersByAddressIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where address equals to
        defaultManufacturerFiltering("address.equals=" + DEFAULT_ADDRESS, "address.equals=" + UPDATED_ADDRESS);
    }

    @Test
    @Transactional
    void getAllManufacturersByAddressIsInShouldWork() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where address in
        defaultManufacturerFiltering("address.in=" + DEFAULT_ADDRESS + "," + UPDATED_ADDRESS, "address.in=" + UPDATED_ADDRESS);
    }

    @Test
    @Transactional
    void getAllManufacturersByAddressIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where address is not null
        defaultManufacturerFiltering("address.specified=true", "address.specified=false");
    }

    @Test
    @Transactional
    void getAllManufacturersByAddressContainsSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where address contains
        defaultManufacturerFiltering("address.contains=" + DEFAULT_ADDRESS, "address.contains=" + UPDATED_ADDRESS);
    }

    @Test
    @Transactional
    void getAllManufacturersByAddressNotContainsSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where address does not contain
        defaultManufacturerFiltering("address.doesNotContain=" + UPDATED_ADDRESS, "address.doesNotContain=" + DEFAULT_ADDRESS);
    }

    @Test
    @Transactional
    void getAllManufacturersByWebsiteIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where website equals to
        defaultManufacturerFiltering("website.equals=" + DEFAULT_WEBSITE, "website.equals=" + UPDATED_WEBSITE);
    }

    @Test
    @Transactional
    void getAllManufacturersByWebsiteIsInShouldWork() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where website in
        defaultManufacturerFiltering("website.in=" + DEFAULT_WEBSITE + "," + UPDATED_WEBSITE, "website.in=" + UPDATED_WEBSITE);
    }

    @Test
    @Transactional
    void getAllManufacturersByWebsiteIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where website is not null
        defaultManufacturerFiltering("website.specified=true", "website.specified=false");
    }

    @Test
    @Transactional
    void getAllManufacturersByWebsiteContainsSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where website contains
        defaultManufacturerFiltering("website.contains=" + DEFAULT_WEBSITE, "website.contains=" + UPDATED_WEBSITE);
    }

    @Test
    @Transactional
    void getAllManufacturersByWebsiteNotContainsSomething() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        // Get all the manufacturerList where website does not contain
        defaultManufacturerFiltering("website.doesNotContain=" + UPDATED_WEBSITE, "website.doesNotContain=" + DEFAULT_WEBSITE);
    }

    private void defaultManufacturerFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultManufacturerShouldBeFound(shouldBeFound);
        defaultManufacturerShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultManufacturerShouldBeFound(String filter) throws Exception {
        restManufacturerMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(manufacturer.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].phone").value(hasItem(DEFAULT_PHONE)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].address").value(hasItem(DEFAULT_ADDRESS)))
            .andExpect(jsonPath("$.[*].website").value(hasItem(DEFAULT_WEBSITE)));

        // Check, that the count call also returns 1
        restManufacturerMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultManufacturerShouldNotBeFound(String filter) throws Exception {
        restManufacturerMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restManufacturerMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingManufacturer() throws Exception {
        // Get the manufacturer
        restManufacturerMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingManufacturer() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the manufacturer
        Manufacturer updatedManufacturer = manufacturerRepository.findById(manufacturer.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedManufacturer are not directly saved in db
        em.detach(updatedManufacturer);
        updatedManufacturer
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .phone(UPDATED_PHONE)
            .email(UPDATED_EMAIL)
            .address(UPDATED_ADDRESS)
            .website(UPDATED_WEBSITE);
        ManufacturerDTO manufacturerDTO = manufacturerMapper.toDto(updatedManufacturer);

        restManufacturerMockMvc
            .perform(
                put(ENTITY_API_URL_ID, manufacturerDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(manufacturerDTO))
            )
            .andExpect(status().isOk());

        // Validate the Manufacturer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedManufacturerToMatchAllProperties(updatedManufacturer);
    }

    @Test
    @Transactional
    void putNonExistingManufacturer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        manufacturer.setId(longCount.incrementAndGet());

        // Create the Manufacturer
        ManufacturerDTO manufacturerDTO = manufacturerMapper.toDto(manufacturer);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restManufacturerMockMvc
            .perform(
                put(ENTITY_API_URL_ID, manufacturerDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(manufacturerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Manufacturer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchManufacturer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        manufacturer.setId(longCount.incrementAndGet());

        // Create the Manufacturer
        ManufacturerDTO manufacturerDTO = manufacturerMapper.toDto(manufacturer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restManufacturerMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(manufacturerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Manufacturer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamManufacturer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        manufacturer.setId(longCount.incrementAndGet());

        // Create the Manufacturer
        ManufacturerDTO manufacturerDTO = manufacturerMapper.toDto(manufacturer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restManufacturerMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(manufacturerDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Manufacturer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateManufacturerWithPatch() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the manufacturer using partial update
        Manufacturer partialUpdatedManufacturer = new Manufacturer();
        partialUpdatedManufacturer.setId(manufacturer.getId());

        partialUpdatedManufacturer.name(UPDATED_NAME).email(UPDATED_EMAIL).website(UPDATED_WEBSITE);

        restManufacturerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedManufacturer.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedManufacturer))
            )
            .andExpect(status().isOk());

        // Validate the Manufacturer in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertManufacturerUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedManufacturer, manufacturer),
            getPersistedManufacturer(manufacturer)
        );
    }

    @Test
    @Transactional
    void fullUpdateManufacturerWithPatch() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the manufacturer using partial update
        Manufacturer partialUpdatedManufacturer = new Manufacturer();
        partialUpdatedManufacturer.setId(manufacturer.getId());

        partialUpdatedManufacturer
            .code(UPDATED_CODE)
            .name(UPDATED_NAME)
            .phone(UPDATED_PHONE)
            .email(UPDATED_EMAIL)
            .address(UPDATED_ADDRESS)
            .website(UPDATED_WEBSITE);

        restManufacturerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedManufacturer.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedManufacturer))
            )
            .andExpect(status().isOk());

        // Validate the Manufacturer in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertManufacturerUpdatableFieldsEquals(partialUpdatedManufacturer, getPersistedManufacturer(partialUpdatedManufacturer));
    }

    @Test
    @Transactional
    void patchNonExistingManufacturer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        manufacturer.setId(longCount.incrementAndGet());

        // Create the Manufacturer
        ManufacturerDTO manufacturerDTO = manufacturerMapper.toDto(manufacturer);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restManufacturerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, manufacturerDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(manufacturerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Manufacturer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchManufacturer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        manufacturer.setId(longCount.incrementAndGet());

        // Create the Manufacturer
        ManufacturerDTO manufacturerDTO = manufacturerMapper.toDto(manufacturer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restManufacturerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(manufacturerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Manufacturer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamManufacturer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        manufacturer.setId(longCount.incrementAndGet());

        // Create the Manufacturer
        ManufacturerDTO manufacturerDTO = manufacturerMapper.toDto(manufacturer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restManufacturerMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(manufacturerDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Manufacturer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteManufacturer() throws Exception {
        // Initialize the database
        insertedManufacturer = manufacturerRepository.saveAndFlush(manufacturer);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the manufacturer
        restManufacturerMockMvc
            .perform(delete(ENTITY_API_URL_ID, manufacturer.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return manufacturerRepository.count();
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

    protected Manufacturer getPersistedManufacturer(Manufacturer manufacturer) {
        return manufacturerRepository.findById(manufacturer.getId()).orElseThrow();
    }

    protected void assertPersistedManufacturerToMatchAllProperties(Manufacturer expectedManufacturer) {
        assertManufacturerAllPropertiesEquals(expectedManufacturer, getPersistedManufacturer(expectedManufacturer));
    }

    protected void assertPersistedManufacturerToMatchUpdatableProperties(Manufacturer expectedManufacturer) {
        assertManufacturerAllUpdatablePropertiesEquals(expectedManufacturer, getPersistedManufacturer(expectedManufacturer));
    }
}
