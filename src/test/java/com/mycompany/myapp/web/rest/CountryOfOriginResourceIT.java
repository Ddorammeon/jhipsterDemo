package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.CountryOfOriginAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.CountryOfOrigin;
import com.mycompany.myapp.repository.CountryOfOriginRepository;
import com.mycompany.myapp.service.dto.CountryOfOriginDTO;
import com.mycompany.myapp.service.mapper.CountryOfOriginMapper;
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
 * Integration tests for the {@link CountryOfOriginResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class CountryOfOriginResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/country-of-origins";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CountryOfOriginRepository countryOfOriginRepository;

    @Autowired
    private CountryOfOriginMapper countryOfOriginMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCountryOfOriginMockMvc;

    private CountryOfOrigin countryOfOrigin;

    private CountryOfOrigin insertedCountryOfOrigin;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CountryOfOrigin createEntity() {
        return new CountryOfOrigin().code(DEFAULT_CODE).name(DEFAULT_NAME);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CountryOfOrigin createUpdatedEntity() {
        return new CountryOfOrigin().code(UPDATED_CODE).name(UPDATED_NAME);
    }

    @BeforeEach
    void initTest() {
        countryOfOrigin = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedCountryOfOrigin != null) {
            countryOfOriginRepository.delete(insertedCountryOfOrigin);
            insertedCountryOfOrigin = null;
        }
    }

    @Test
    @Transactional
    void createCountryOfOrigin() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the CountryOfOrigin
        CountryOfOriginDTO countryOfOriginDTO = countryOfOriginMapper.toDto(countryOfOrigin);
        var returnedCountryOfOriginDTO = om.readValue(
            restCountryOfOriginMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(countryOfOriginDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CountryOfOriginDTO.class
        );

        // Validate the CountryOfOrigin in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCountryOfOrigin = countryOfOriginMapper.toEntity(returnedCountryOfOriginDTO);
        assertCountryOfOriginUpdatableFieldsEquals(returnedCountryOfOrigin, getPersistedCountryOfOrigin(returnedCountryOfOrigin));

        insertedCountryOfOrigin = returnedCountryOfOrigin;
    }

    @Test
    @Transactional
    void createCountryOfOriginWithExistingId() throws Exception {
        // Create the CountryOfOrigin with an existing ID
        countryOfOrigin.setId(1L);
        CountryOfOriginDTO countryOfOriginDTO = countryOfOriginMapper.toDto(countryOfOrigin);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restCountryOfOriginMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(countryOfOriginDTO)))
            .andExpect(status().isBadRequest());

        // Validate the CountryOfOrigin in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        countryOfOrigin.setCode(null);

        // Create the CountryOfOrigin, which fails.
        CountryOfOriginDTO countryOfOriginDTO = countryOfOriginMapper.toDto(countryOfOrigin);

        restCountryOfOriginMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(countryOfOriginDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        countryOfOrigin.setName(null);

        // Create the CountryOfOrigin, which fails.
        CountryOfOriginDTO countryOfOriginDTO = countryOfOriginMapper.toDto(countryOfOrigin);

        restCountryOfOriginMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(countryOfOriginDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllCountryOfOrigins() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        // Get all the countryOfOriginList
        restCountryOfOriginMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(countryOfOrigin.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));
    }

    @Test
    @Transactional
    void getCountryOfOrigin() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        // Get the countryOfOrigin
        restCountryOfOriginMockMvc
            .perform(get(ENTITY_API_URL_ID, countryOfOrigin.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(countryOfOrigin.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME));
    }

    @Test
    @Transactional
    void getCountryOfOriginsByIdFiltering() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        Long id = countryOfOrigin.getId();

        defaultCountryOfOriginFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultCountryOfOriginFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultCountryOfOriginFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllCountryOfOriginsByCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        // Get all the countryOfOriginList where code equals to
        defaultCountryOfOriginFiltering("code.equals=" + DEFAULT_CODE, "code.equals=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllCountryOfOriginsByCodeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        // Get all the countryOfOriginList where code in
        defaultCountryOfOriginFiltering("code.in=" + DEFAULT_CODE + "," + UPDATED_CODE, "code.in=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllCountryOfOriginsByCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        // Get all the countryOfOriginList where code is not null
        defaultCountryOfOriginFiltering("code.specified=true", "code.specified=false");
    }

    @Test
    @Transactional
    void getAllCountryOfOriginsByCodeContainsSomething() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        // Get all the countryOfOriginList where code contains
        defaultCountryOfOriginFiltering("code.contains=" + DEFAULT_CODE, "code.contains=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllCountryOfOriginsByCodeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        // Get all the countryOfOriginList where code does not contain
        defaultCountryOfOriginFiltering("code.doesNotContain=" + UPDATED_CODE, "code.doesNotContain=" + DEFAULT_CODE);
    }

    @Test
    @Transactional
    void getAllCountryOfOriginsByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        // Get all the countryOfOriginList where name equals to
        defaultCountryOfOriginFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllCountryOfOriginsByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        // Get all the countryOfOriginList where name in
        defaultCountryOfOriginFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllCountryOfOriginsByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        // Get all the countryOfOriginList where name is not null
        defaultCountryOfOriginFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllCountryOfOriginsByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        // Get all the countryOfOriginList where name contains
        defaultCountryOfOriginFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllCountryOfOriginsByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        // Get all the countryOfOriginList where name does not contain
        defaultCountryOfOriginFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    private void defaultCountryOfOriginFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultCountryOfOriginShouldBeFound(shouldBeFound);
        defaultCountryOfOriginShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultCountryOfOriginShouldBeFound(String filter) throws Exception {
        restCountryOfOriginMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(countryOfOrigin.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));

        // Check, that the count call also returns 1
        restCountryOfOriginMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultCountryOfOriginShouldNotBeFound(String filter) throws Exception {
        restCountryOfOriginMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restCountryOfOriginMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingCountryOfOrigin() throws Exception {
        // Get the countryOfOrigin
        restCountryOfOriginMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCountryOfOrigin() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the countryOfOrigin
        CountryOfOrigin updatedCountryOfOrigin = countryOfOriginRepository.findById(countryOfOrigin.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedCountryOfOrigin are not directly saved in db
        em.detach(updatedCountryOfOrigin);
        updatedCountryOfOrigin.code(UPDATED_CODE).name(UPDATED_NAME);
        CountryOfOriginDTO countryOfOriginDTO = countryOfOriginMapper.toDto(updatedCountryOfOrigin);

        restCountryOfOriginMockMvc
            .perform(
                put(ENTITY_API_URL_ID, countryOfOriginDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(countryOfOriginDTO))
            )
            .andExpect(status().isOk());

        // Validate the CountryOfOrigin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCountryOfOriginToMatchAllProperties(updatedCountryOfOrigin);
    }

    @Test
    @Transactional
    void putNonExistingCountryOfOrigin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        countryOfOrigin.setId(longCount.incrementAndGet());

        // Create the CountryOfOrigin
        CountryOfOriginDTO countryOfOriginDTO = countryOfOriginMapper.toDto(countryOfOrigin);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCountryOfOriginMockMvc
            .perform(
                put(ENTITY_API_URL_ID, countryOfOriginDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(countryOfOriginDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CountryOfOrigin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchCountryOfOrigin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        countryOfOrigin.setId(longCount.incrementAndGet());

        // Create the CountryOfOrigin
        CountryOfOriginDTO countryOfOriginDTO = countryOfOriginMapper.toDto(countryOfOrigin);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCountryOfOriginMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(countryOfOriginDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CountryOfOrigin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCountryOfOrigin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        countryOfOrigin.setId(longCount.incrementAndGet());

        // Create the CountryOfOrigin
        CountryOfOriginDTO countryOfOriginDTO = countryOfOriginMapper.toDto(countryOfOrigin);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCountryOfOriginMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(countryOfOriginDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CountryOfOrigin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateCountryOfOriginWithPatch() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the countryOfOrigin using partial update
        CountryOfOrigin partialUpdatedCountryOfOrigin = new CountryOfOrigin();
        partialUpdatedCountryOfOrigin.setId(countryOfOrigin.getId());

        partialUpdatedCountryOfOrigin.code(UPDATED_CODE).name(UPDATED_NAME);

        restCountryOfOriginMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCountryOfOrigin.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCountryOfOrigin))
            )
            .andExpect(status().isOk());

        // Validate the CountryOfOrigin in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCountryOfOriginUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedCountryOfOrigin, countryOfOrigin),
            getPersistedCountryOfOrigin(countryOfOrigin)
        );
    }

    @Test
    @Transactional
    void fullUpdateCountryOfOriginWithPatch() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the countryOfOrigin using partial update
        CountryOfOrigin partialUpdatedCountryOfOrigin = new CountryOfOrigin();
        partialUpdatedCountryOfOrigin.setId(countryOfOrigin.getId());

        partialUpdatedCountryOfOrigin.code(UPDATED_CODE).name(UPDATED_NAME);

        restCountryOfOriginMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCountryOfOrigin.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCountryOfOrigin))
            )
            .andExpect(status().isOk());

        // Validate the CountryOfOrigin in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCountryOfOriginUpdatableFieldsEquals(
            partialUpdatedCountryOfOrigin,
            getPersistedCountryOfOrigin(partialUpdatedCountryOfOrigin)
        );
    }

    @Test
    @Transactional
    void patchNonExistingCountryOfOrigin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        countryOfOrigin.setId(longCount.incrementAndGet());

        // Create the CountryOfOrigin
        CountryOfOriginDTO countryOfOriginDTO = countryOfOriginMapper.toDto(countryOfOrigin);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCountryOfOriginMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, countryOfOriginDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(countryOfOriginDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CountryOfOrigin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCountryOfOrigin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        countryOfOrigin.setId(longCount.incrementAndGet());

        // Create the CountryOfOrigin
        CountryOfOriginDTO countryOfOriginDTO = countryOfOriginMapper.toDto(countryOfOrigin);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCountryOfOriginMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(countryOfOriginDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CountryOfOrigin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCountryOfOrigin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        countryOfOrigin.setId(longCount.incrementAndGet());

        // Create the CountryOfOrigin
        CountryOfOriginDTO countryOfOriginDTO = countryOfOriginMapper.toDto(countryOfOrigin);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCountryOfOriginMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(countryOfOriginDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CountryOfOrigin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteCountryOfOrigin() throws Exception {
        // Initialize the database
        insertedCountryOfOrigin = countryOfOriginRepository.saveAndFlush(countryOfOrigin);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the countryOfOrigin
        restCountryOfOriginMockMvc
            .perform(delete(ENTITY_API_URL_ID, countryOfOrigin.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return countryOfOriginRepository.count();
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

    protected CountryOfOrigin getPersistedCountryOfOrigin(CountryOfOrigin countryOfOrigin) {
        return countryOfOriginRepository.findById(countryOfOrigin.getId()).orElseThrow();
    }

    protected void assertPersistedCountryOfOriginToMatchAllProperties(CountryOfOrigin expectedCountryOfOrigin) {
        assertCountryOfOriginAllPropertiesEquals(expectedCountryOfOrigin, getPersistedCountryOfOrigin(expectedCountryOfOrigin));
    }

    protected void assertPersistedCountryOfOriginToMatchUpdatableProperties(CountryOfOrigin expectedCountryOfOrigin) {
        assertCountryOfOriginAllUpdatablePropertiesEquals(expectedCountryOfOrigin, getPersistedCountryOfOrigin(expectedCountryOfOrigin));
    }
}
