package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.AssetServiceRecordTestSamples.*;
import static com.mycompany.myapp.domain.AssetTestSamples.*;
import static com.mycompany.myapp.domain.EmployeeTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AssetServiceRecordTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AssetServiceRecord.class);
        AssetServiceRecord assetServiceRecord1 = getAssetServiceRecordSample1();
        AssetServiceRecord assetServiceRecord2 = new AssetServiceRecord();
        assertThat(assetServiceRecord1).isNotEqualTo(assetServiceRecord2);

        assetServiceRecord2.setId(assetServiceRecord1.getId());
        assertThat(assetServiceRecord1).isEqualTo(assetServiceRecord2);

        assetServiceRecord2 = getAssetServiceRecordSample2();
        assertThat(assetServiceRecord1).isNotEqualTo(assetServiceRecord2);
    }

    @Test
    void assetTest() {
        AssetServiceRecord assetServiceRecord = getAssetServiceRecordRandomSampleGenerator();
        Asset assetBack = getAssetRandomSampleGenerator();

        assetServiceRecord.setAsset(assetBack);
        assertThat(assetServiceRecord.getAsset()).isEqualTo(assetBack);

        assetServiceRecord.asset(null);
        assertThat(assetServiceRecord.getAsset()).isNull();
    }

    @Test
    void performedByTest() {
        AssetServiceRecord assetServiceRecord = getAssetServiceRecordRandomSampleGenerator();
        Employee employeeBack = getEmployeeRandomSampleGenerator();

        assetServiceRecord.setPerformedBy(employeeBack);
        assertThat(assetServiceRecord.getPerformedBy()).isEqualTo(employeeBack);

        assetServiceRecord.performedBy(null);
        assertThat(assetServiceRecord.getPerformedBy()).isNull();
    }
}
