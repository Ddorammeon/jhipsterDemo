package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.AssetTestSamples.*;
import static com.mycompany.myapp.domain.DepartmentTestSamples.*;
import static com.mycompany.myapp.domain.EmployeeTestSamples.*;
import static com.mycompany.myapp.domain.InventoryCheckTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class InventoryCheckTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(InventoryCheck.class);
        InventoryCheck inventoryCheck1 = getInventoryCheckSample1();
        InventoryCheck inventoryCheck2 = new InventoryCheck();
        assertThat(inventoryCheck1).isNotEqualTo(inventoryCheck2);

        inventoryCheck2.setId(inventoryCheck1.getId());
        assertThat(inventoryCheck1).isEqualTo(inventoryCheck2);

        inventoryCheck2 = getInventoryCheckSample2();
        assertThat(inventoryCheck1).isNotEqualTo(inventoryCheck2);
    }

    @Test
    void assetTest() {
        InventoryCheck inventoryCheck = getInventoryCheckRandomSampleGenerator();
        Asset assetBack = getAssetRandomSampleGenerator();

        inventoryCheck.setAsset(assetBack);
        assertThat(inventoryCheck.getAsset()).isEqualTo(assetBack);

        inventoryCheck.asset(null);
        assertThat(inventoryCheck.getAsset()).isNull();
    }

    @Test
    void departmentTest() {
        InventoryCheck inventoryCheck = getInventoryCheckRandomSampleGenerator();
        Department departmentBack = getDepartmentRandomSampleGenerator();

        inventoryCheck.setDepartment(departmentBack);
        assertThat(inventoryCheck.getDepartment()).isEqualTo(departmentBack);

        inventoryCheck.department(null);
        assertThat(inventoryCheck.getDepartment()).isNull();
    }

    @Test
    void checkedByTest() {
        InventoryCheck inventoryCheck = getInventoryCheckRandomSampleGenerator();
        Employee employeeBack = getEmployeeRandomSampleGenerator();

        inventoryCheck.setCheckedBy(employeeBack);
        assertThat(inventoryCheck.getCheckedBy()).isEqualTo(employeeBack);

        inventoryCheck.checkedBy(null);
        assertThat(inventoryCheck.getCheckedBy()).isNull();
    }
}
