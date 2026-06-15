package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.Asset;
import com.mycompany.myapp.domain.Department;
import com.mycompany.myapp.domain.Employee;
import com.mycompany.myapp.domain.TransferRecord;
import com.mycompany.myapp.service.dto.AssetDTO;
import com.mycompany.myapp.service.dto.DepartmentDTO;
import com.mycompany.myapp.service.dto.EmployeeDTO;
import com.mycompany.myapp.service.dto.TransferRecordDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TransferRecord} and its DTO {@link TransferRecordDTO}.
 */
@Mapper(componentModel = "spring")
public interface TransferRecordMapper extends EntityMapper<TransferRecordDTO, TransferRecord> {
    @Mapping(target = "asset", source = "asset", qualifiedByName = "assetCode")
    @Mapping(target = "fromDepartment", source = "fromDepartment", qualifiedByName = "departmentName")
    @Mapping(target = "toDepartment", source = "toDepartment", qualifiedByName = "departmentName")
    @Mapping(target = "handledBy", source = "handledBy", qualifiedByName = "employeeFullName")
    TransferRecordDTO toDto(TransferRecord s);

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
