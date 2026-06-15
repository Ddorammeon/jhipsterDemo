package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.AssetCategoryAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.AssetCategory;
import com.mycompany.myapp.repository.AssetCategoryRepository;
import com.mycompany.myapp.service.dto.AssetCategoryDTO;
import com.mycompany.myapp.service.mapper.AssetCategoryMapper;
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
 * Integration tests for the {@link AssetCategoryResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class AssetCategoryResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/asset-categories";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AssetCategoryRepository assetCategoryRepository;

    @Autowired
    private AssetCategoryMapper assetCategoryMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAssetCategoryMockMvc;

    private AssetCategory assetCategory;

    private AssetCategory insertedAssetCategory;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AssetCategory createEntity() {
        return new AssetCategory().code(DEFAULT_CODE).name(DEFAULT_NAME).description(DEFAULT_DESCRIPTION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AssetCategory createUpdatedEntity() {
        return new AssetCategory().code(UPDATED_CODE).name(UPDATED_NAME).description(UPDATED_DESCRIPTION);
    }

    @BeforeEach
    void initTest() {
        assetCategory = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAssetCategory != null) {
            assetCategoryRepository.delete(insertedAssetCategory);
            insertedAssetCategory = null;
        }
    }

    @Test
    @Transactional
    void createAssetCategory() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the AssetCategory
        AssetCategoryDTO assetCategoryDTO = assetCategoryMapper.toDto(assetCategory);
        var returnedAssetCategoryDTO = om.readValue(
            restAssetCategoryMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetCategoryDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AssetCategoryDTO.class
        );

        // Validate the AssetCategory in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAssetCategory = assetCategoryMapper.toEntity(returnedAssetCategoryDTO);
        assertAssetCategoryUpdatableFieldsEquals(returnedAssetCategory, getPersistedAssetCategory(returnedAssetCategory));

        insertedAssetCategory = returnedAssetCategory;
    }

    @Test
    @Transactional
    void createAssetCategoryWithExistingId() throws Exception {
        // Create the AssetCategory with an existing ID
        assetCategory.setId(1L);
        AssetCategoryDTO assetCategoryDTO = assetCategoryMapper.toDto(assetCategory);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAssetCategoryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetCategoryDTO)))
            .andExpect(status().isBadRequest());

        // Validate the AssetCategory in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        assetCategory.setCode(null);

        // Create the AssetCategory, which fails.
        AssetCategoryDTO assetCategoryDTO = assetCategoryMapper.toDto(assetCategory);

        restAssetCategoryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetCategoryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        assetCategory.setName(null);

        // Create the AssetCategory, which fails.
        AssetCategoryDTO assetCategoryDTO = assetCategoryMapper.toDto(assetCategory);

        restAssetCategoryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetCategoryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAssetCategories() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        // Get all the assetCategoryList
        restAssetCategoryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(assetCategory.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)));
    }

    @Test
    @Transactional
    void getAssetCategory() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        // Get the assetCategory
        restAssetCategoryMockMvc
            .perform(get(ENTITY_API_URL_ID, assetCategory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(assetCategory.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION));
    }

    @Test
    @Transactional
    void getAssetCategoriesByIdFiltering() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        Long id = assetCategory.getId();

        defaultAssetCategoryFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAssetCategoryFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAssetCategoryFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAssetCategoriesByCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        // Get all the assetCategoryList where code equals to
        defaultAssetCategoryFiltering("code.equals=" + DEFAULT_CODE, "code.equals=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAssetCategoriesByCodeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        // Get all the assetCategoryList where code in
        defaultAssetCategoryFiltering("code.in=" + DEFAULT_CODE + "," + UPDATED_CODE, "code.in=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAssetCategoriesByCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        // Get all the assetCategoryList where code is not null
        defaultAssetCategoryFiltering("code.specified=true", "code.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetCategoriesByCodeContainsSomething() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        // Get all the assetCategoryList where code contains
        defaultAssetCategoryFiltering("code.contains=" + DEFAULT_CODE, "code.contains=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAssetCategoriesByCodeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        // Get all the assetCategoryList where code does not contain
        defaultAssetCategoryFiltering("code.doesNotContain=" + UPDATED_CODE, "code.doesNotContain=" + DEFAULT_CODE);
    }

    @Test
    @Transactional
    void getAllAssetCategoriesByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        // Get all the assetCategoryList where name equals to
        defaultAssetCategoryFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAssetCategoriesByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        // Get all the assetCategoryList where name in
        defaultAssetCategoryFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAssetCategoriesByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        // Get all the assetCategoryList where name is not null
        defaultAssetCategoryFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllAssetCategoriesByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        // Get all the assetCategoryList where name contains
        defaultAssetCategoryFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAssetCategoriesByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        // Get all the assetCategoryList where name does not contain
        defaultAssetCategoryFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    private void defaultAssetCategoryFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAssetCategoryShouldBeFound(shouldBeFound);
        defaultAssetCategoryShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAssetCategoryShouldBeFound(String filter) throws Exception {
        restAssetCategoryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(assetCategory.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)));

        // Check, that the count call also returns 1
        restAssetCategoryMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAssetCategoryShouldNotBeFound(String filter) throws Exception {
        restAssetCategoryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAssetCategoryMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAssetCategory() throws Exception {
        // Get the assetCategory
        restAssetCategoryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAssetCategory() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the assetCategory
        AssetCategory updatedAssetCategory = assetCategoryRepository.findById(assetCategory.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAssetCategory are not directly saved in db
        em.detach(updatedAssetCategory);
        updatedAssetCategory.code(UPDATED_CODE).name(UPDATED_NAME).description(UPDATED_DESCRIPTION);
        AssetCategoryDTO assetCategoryDTO = assetCategoryMapper.toDto(updatedAssetCategory);

        restAssetCategoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, assetCategoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(assetCategoryDTO))
            )
            .andExpect(status().isOk());

        // Validate the AssetCategory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAssetCategoryToMatchAllProperties(updatedAssetCategory);
    }

    @Test
    @Transactional
    void putNonExistingAssetCategory() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        assetCategory.setId(longCount.incrementAndGet());

        // Create the AssetCategory
        AssetCategoryDTO assetCategoryDTO = assetCategoryMapper.toDto(assetCategory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAssetCategoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, assetCategoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(assetCategoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AssetCategory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAssetCategory() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        assetCategory.setId(longCount.incrementAndGet());

        // Create the AssetCategory
        AssetCategoryDTO assetCategoryDTO = assetCategoryMapper.toDto(assetCategory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAssetCategoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(assetCategoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AssetCategory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAssetCategory() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        assetCategory.setId(longCount.incrementAndGet());

        // Create the AssetCategory
        AssetCategoryDTO assetCategoryDTO = assetCategoryMapper.toDto(assetCategory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAssetCategoryMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(assetCategoryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AssetCategory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAssetCategoryWithPatch() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the assetCategory using partial update
        AssetCategory partialUpdatedAssetCategory = new AssetCategory();
        partialUpdatedAssetCategory.setId(assetCategory.getId());

        partialUpdatedAssetCategory.name(UPDATED_NAME).description(UPDATED_DESCRIPTION);

        restAssetCategoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAssetCategory.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAssetCategory))
            )
            .andExpect(status().isOk());

        // Validate the AssetCategory in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAssetCategoryUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedAssetCategory, assetCategory),
            getPersistedAssetCategory(assetCategory)
        );
    }

    @Test
    @Transactional
    void fullUpdateAssetCategoryWithPatch() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the assetCategory using partial update
        AssetCategory partialUpdatedAssetCategory = new AssetCategory();
        partialUpdatedAssetCategory.setId(assetCategory.getId());

        partialUpdatedAssetCategory.code(UPDATED_CODE).name(UPDATED_NAME).description(UPDATED_DESCRIPTION);

        restAssetCategoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAssetCategory.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAssetCategory))
            )
            .andExpect(status().isOk());

        // Validate the AssetCategory in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAssetCategoryUpdatableFieldsEquals(partialUpdatedAssetCategory, getPersistedAssetCategory(partialUpdatedAssetCategory));
    }

    @Test
    @Transactional
    void patchNonExistingAssetCategory() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        assetCategory.setId(longCount.incrementAndGet());

        // Create the AssetCategory
        AssetCategoryDTO assetCategoryDTO = assetCategoryMapper.toDto(assetCategory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAssetCategoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, assetCategoryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(assetCategoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AssetCategory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAssetCategory() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        assetCategory.setId(longCount.incrementAndGet());

        // Create the AssetCategory
        AssetCategoryDTO assetCategoryDTO = assetCategoryMapper.toDto(assetCategory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAssetCategoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(assetCategoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AssetCategory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAssetCategory() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        assetCategory.setId(longCount.incrementAndGet());

        // Create the AssetCategory
        AssetCategoryDTO assetCategoryDTO = assetCategoryMapper.toDto(assetCategory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAssetCategoryMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(assetCategoryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AssetCategory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAssetCategory() throws Exception {
        // Initialize the database
        insertedAssetCategory = assetCategoryRepository.saveAndFlush(assetCategory);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the assetCategory
        restAssetCategoryMockMvc
            .perform(delete(ENTITY_API_URL_ID, assetCategory.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return assetCategoryRepository.count();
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

    protected AssetCategory getPersistedAssetCategory(AssetCategory assetCategory) {
        return assetCategoryRepository.findById(assetCategory.getId()).orElseThrow();
    }

    protected void assertPersistedAssetCategoryToMatchAllProperties(AssetCategory expectedAssetCategory) {
        assertAssetCategoryAllPropertiesEquals(expectedAssetCategory, getPersistedAssetCategory(expectedAssetCategory));
    }

    protected void assertPersistedAssetCategoryToMatchUpdatableProperties(AssetCategory expectedAssetCategory) {
        assertAssetCategoryAllUpdatablePropertiesEquals(expectedAssetCategory, getPersistedAssetCategory(expectedAssetCategory));
    }
}
