package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.*;
import com.mycompany.myapp.service.dto.*;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface RepairTicketMapper extends EntityMapper<RepairTicketDTO, RepairTicket> {
    @Mapping(target = "asset", source = "asset", qualifiedByName = "assetCode")
    @Mapping(target = "usingDepartment", source = "usingDepartment", qualifiedByName = "departmentName")
    @Mapping(target = "managingDepartment", source = "managingDepartment", qualifiedByName = "departmentName")
    @Mapping(target = "reportedBy", source = "reportedBy", qualifiedByName = "employeeFullName")
    @Mapping(target = "handledBy", source = "handledBy", qualifiedByName = "employeeFullName")
    RepairTicketDTO toDto(RepairTicket entity);

    @Named("assetCode")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "code", source = "code")
    @Mapping(target = "name", source = "name")
    AssetDTO toDtoAssetCode(Asset asset);

    @Named("departmentName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "code", source = "code")
    DepartmentDTO toDtoDepartmentName(Department department);

    @Named("employeeFullName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    EmployeeDTO toDtoEmployeeFullName(Employee employee);
}
