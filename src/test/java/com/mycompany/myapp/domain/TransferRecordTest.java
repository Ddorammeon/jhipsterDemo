package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.AssetTestSamples.*;
import static com.mycompany.myapp.domain.DepartmentTestSamples.*;
import static com.mycompany.myapp.domain.EmployeeTestSamples.*;
import static com.mycompany.myapp.domain.TransferRecordTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TransferRecordTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(TransferRecord.class);
        TransferRecord transferRecord1 = getTransferRecordSample1();
        TransferRecord transferRecord2 = new TransferRecord();
        assertThat(transferRecord1).isNotEqualTo(transferRecord2);

        transferRecord2.setId(transferRecord1.getId());
        assertThat(transferRecord1).isEqualTo(transferRecord2);

        transferRecord2 = getTransferRecordSample2();
        assertThat(transferRecord1).isNotEqualTo(transferRecord2);
    }

    @Test
    void assetTest() {
        TransferRecord transferRecord = getTransferRecordRandomSampleGenerator();
        Asset assetBack = getAssetRandomSampleGenerator();

        transferRecord.setAsset(assetBack);
        assertThat(transferRecord.getAsset()).isEqualTo(assetBack);

        transferRecord.asset(null);
        assertThat(transferRecord.getAsset()).isNull();
    }

    @Test
    void fromDepartmentTest() {
        TransferRecord transferRecord = getTransferRecordRandomSampleGenerator();
        Department departmentBack = getDepartmentRandomSampleGenerator();

        transferRecord.setFromDepartment(departmentBack);
        assertThat(transferRecord.getFromDepartment()).isEqualTo(departmentBack);

        transferRecord.fromDepartment(null);
        assertThat(transferRecord.getFromDepartment()).isNull();
    }

    @Test
    void toDepartmentTest() {
        TransferRecord transferRecord = getTransferRecordRandomSampleGenerator();
        Department departmentBack = getDepartmentRandomSampleGenerator();

        transferRecord.setToDepartment(departmentBack);
        assertThat(transferRecord.getToDepartment()).isEqualTo(departmentBack);

        transferRecord.toDepartment(null);
        assertThat(transferRecord.getToDepartment()).isNull();
    }

    @Test
    void handledByTest() {
        TransferRecord transferRecord = getTransferRecordRandomSampleGenerator();
        Employee employeeBack = getEmployeeRandomSampleGenerator();

        transferRecord.setHandledBy(employeeBack);
        assertThat(transferRecord.getHandledBy()).isEqualTo(employeeBack);

        transferRecord.handledBy(null);
        assertThat(transferRecord.getHandledBy()).isNull();
    }
}
