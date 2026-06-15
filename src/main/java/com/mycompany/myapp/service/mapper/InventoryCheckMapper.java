package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.Asset;
import com.mycompany.myapp.domain.Department;
import com.mycompany.myapp.domain.Employee;
import com.mycompany.myapp.domain.InventoryCheck;
import com.mycompany.myapp.service.dto.AssetDTO;
import com.mycompany.myapp.service.dto.DepartmentDTO;
import com.mycompany.myapp.service.dto.EmployeeDTO;
import com.mycompany.myapp.service.dto.InventoryCheckDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link InventoryCheck} and its DTO {@link InventoryCheckDTO}.
 */
@Mapper(componentModel = "spring")
public interface InventoryCheckMapper extends EntityMapper<InventoryCheckDTO, InventoryCheck> {
    @Mapping(target = "asset", source = "asset", qualifiedByName = "assetCode")
    @Mapping(target = "department", source = "department", qualifiedByName = "departmentName")
    @Mapping(target = "checkedBy", source = "checkedBy", qualifiedByName = "employeeFullName")
    InventoryCheckDTO toDto(InventoryCheck s);

    @Named("assetCode")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "code", source = "code")
    AssetDTO toDtoAssetCode(Asset asset);

    @Named("departmentName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    DepartmentDTO toDtoDepartmentName(Department department);

    @Named("employeeFullName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    EmployeeDTO toDtoEmployeeFullName(Employee employee);
}
