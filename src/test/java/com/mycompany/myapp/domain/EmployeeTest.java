package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.DepartmentTestSamples.*;
import static com.mycompany.myapp.domain.EmployeeTestSamples.*;
import static com.mycompany.myapp.domain.PositionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EmployeeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Employee.class);
        Employee employee1 = getEmployeeSample1();
        Employee employee2 = new Employee();
        assertThat(employee1).isNotEqualTo(employee2);

        employee2.setId(employee1.getId());
        assertThat(employee1).isEqualTo(employee2);

        employee2 = getEmployeeSample2();
        assertThat(employee1).isNotEqualTo(employee2);
    }

    @Test
    void departmentTest() {
        Employee employee = getEmployeeRandomSampleGenerator();
        Department departmentBack = getDepartmentRandomSampleGenerator();

        employee.setDepartment(departmentBack);
        assertThat(employee.getDepartment()).isEqualTo(departmentBack);

        employee.department(null);
        assertThat(employee.getDepartment()).isNull();
    }

    @Test
    void positionTest() {
        Employee employee = getEmployeeRandomSampleGenerator();
        Position positionBack = getPositionRandomSampleGenerator();

        employee.setPosition(positionBack);
        assertThat(employee.getPosition()).isEqualTo(positionBack);

        employee.position(null);
        assertThat(employee.getPosition()).isNull();
    }

    @Test
    void accessibleDepartmentsTest() {
        Employee employee = getEmployeeRandomSampleGenerator();
        Department departmentBack = getDepartmentRandomSampleGenerator();

        employee.addAccessibleDepartments(departmentBack);
        assertThat(employee.getAccessibleDepartments()).containsOnly(departmentBack);

        employee.removeAccessibleDepartments(departmentBack);
        assertThat(employee.getAccessibleDepartments()).doesNotContain(departmentBack);

        employee.accessibleDepartments(new HashSet<>(Set.of(departmentBack)));
        assertThat(employee.getAccessibleDepartments()).containsOnly(departmentBack);

        employee.setAccessibleDepartments(new HashSet<>());
        assertThat(employee.getAccessibleDepartments()).doesNotContain(departmentBack);
    }
}
