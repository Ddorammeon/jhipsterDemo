package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.Department;
import com.mycompany.myapp.domain.Employee;
import com.mycompany.myapp.domain.Position;
import com.mycompany.myapp.domain.User;
import com.mycompany.myapp.service.dto.DepartmentDTO;
import com.mycompany.myapp.service.dto.EmployeeDTO;
import com.mycompany.myapp.service.dto.PositionDTO;
import com.mycompany.myapp.service.dto.UserDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Employee} and its DTO {@link EmployeeDTO}.
 */
@Mapper(componentModel = "spring")
public interface EmployeeMapper extends EntityMapper<EmployeeDTO, Employee> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "department", source = "department", qualifiedByName = "departmentName")
    @Mapping(target = "position", source = "position", qualifiedByName = "positionName")
    @Mapping(target = "accessibleDepartments", source = "accessibleDepartments", qualifiedByName = "departmentNameSet")
    EmployeeDTO toDto(Employee s);

    @Mapping(target = "removeAccessibleDepartments", ignore = true)
    Employee toEntity(EmployeeDTO employeeDTO);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("departmentName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    DepartmentDTO toDtoDepartmentName(Department department);

    @Named("departmentNameSet")
    default Set<DepartmentDTO> toDtoDepartmentNameSet(Set<Department> department) {
        return department.stream().map(this::toDtoDepartmentName).collect(Collectors.toSet());
    }

    @Named("positionName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    PositionDTO toDtoPositionName(Position position);
}
