package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.DepartmentTestSamples.*;
import static com.mycompany.myapp.domain.EmployeeTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DepartmentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Department.class);
        Department department1 = getDepartmentSample1();
        Department department2 = new Department();
        assertThat(department1).isNotEqualTo(department2);

        department2.setId(department1.getId());
        assertThat(department1).isEqualTo(department2);

        department2 = getDepartmentSample2();
        assertThat(department1).isNotEqualTo(department2);
    }

    @Test
    void accessibleByEmployeesTest() {
        Department department = getDepartmentRandomSampleGenerator();
        Employee employeeBack = getEmployeeRandomSampleGenerator();

        department.addAccessibleByEmployees(employeeBack);
        assertThat(department.getAccessibleByEmployees()).containsOnly(employeeBack);
        assertThat(employeeBack.getAccessibleDepartments()).containsOnly(department);

        department.removeAccessibleByEmployees(employeeBack);
        assertThat(department.getAccessibleByEmployees()).doesNotContain(employeeBack);
        assertThat(employeeBack.getAccessibleDepartments()).doesNotContain(department);

        department.accessibleByEmployees(new HashSet<>(Set.of(employeeBack)));
        assertThat(department.getAccessibleByEmployees()).containsOnly(employeeBack);
        assertThat(employeeBack.getAccessibleDepartments()).containsOnly(department);

        department.setAccessibleByEmployees(new HashSet<>());
        assertThat(department.getAccessibleByEmployees()).doesNotContain(employeeBack);
        assertThat(employeeBack.getAccessibleDepartments()).doesNotContain(department);
    }
}
