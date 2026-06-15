package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.AssetCategoryTestSamples.*;
import static com.mycompany.myapp.domain.AssetTestSamples.*;
import static com.mycompany.myapp.domain.CountryOfOriginTestSamples.*;
import static com.mycompany.myapp.domain.DepartmentTestSamples.*;
import static com.mycompany.myapp.domain.LocationTestSamples.*;
import static com.mycompany.myapp.domain.ManufacturerTestSamples.*;
import static com.mycompany.myapp.domain.SupplierTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AssetTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Asset.class);
        Asset asset1 = getAssetSample1();
        Asset asset2 = new Asset();
        assertThat(asset1).isNotEqualTo(asset2);

        asset2.setId(asset1.getId());
        assertThat(asset1).isEqualTo(asset2);

        asset2 = getAssetSample2();
        assertThat(asset1).isNotEqualTo(asset2);
    }

    @Test
    void categoryTest() {
        Asset asset = getAssetRandomSampleGenerator();
        AssetCategory assetCategoryBack = getAssetCategoryRandomSampleGenerator();

        asset.setCategory(assetCategoryBack);
        assertThat(asset.getCategory()).isEqualTo(assetCategoryBack);

        asset.category(null);
        assertThat(asset.getCategory()).isNull();
    }

    @Test
    void departmentTest() {
        Asset asset = getAssetRandomSampleGenerator();
        Department departmentBack = getDepartmentRandomSampleGenerator();

        asset.setDepartment(departmentBack);
        assertThat(asset.getDepartment()).isEqualTo(departmentBack);

        asset.department(null);
        assertThat(asset.getDepartment()).isNull();
    }

    @Test
    void locationTest() {
        Asset asset = getAssetRandomSampleGenerator();
        Location locationBack = getLocationRandomSampleGenerator();

        asset.setLocation(locationBack);
        assertThat(asset.getLocation()).isEqualTo(locationBack);

        asset.location(null);
        assertThat(asset.getLocation()).isNull();
    }

    @Test
    void supplierTest() {
        Asset asset = getAssetRandomSampleGenerator();
        Supplier supplierBack = getSupplierRandomSampleGenerator();

        asset.setSupplier(supplierBack);
        assertThat(asset.getSupplier()).isEqualTo(supplierBack);

        asset.supplier(null);
        assertThat(asset.getSupplier()).isNull();
    }

    @Test
    void manufacturerTest() {
        Asset asset = getAssetRandomSampleGenerator();
        Manufacturer manufacturerBack = getManufacturerRandomSampleGenerator();

        asset.setManufacturer(manufacturerBack);
        assertThat(asset.getManufacturer()).isEqualTo(manufacturerBack);

        asset.manufacturer(null);
        assertThat(asset.getManufacturer()).isNull();
    }

    @Test
    void countryOfOriginTest() {
        Asset asset = getAssetRandomSampleGenerator();
        CountryOfOrigin countryOfOriginBack = getCountryOfOriginRandomSampleGenerator();

        asset.setCountryOfOrigin(countryOfOriginBack);
        assertThat(asset.getCountryOfOrigin()).isEqualTo(countryOfOriginBack);

        asset.countryOfOrigin(null);
        assertThat(asset.getCountryOfOrigin()).isNull();
    }
}
