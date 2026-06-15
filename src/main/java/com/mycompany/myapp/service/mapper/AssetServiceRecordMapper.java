package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.Asset;
import com.mycompany.myapp.domain.AssetServiceRecord;
import com.mycompany.myapp.domain.Employee;
import com.mycompany.myapp.service.dto.AssetDTO;
import com.mycompany.myapp.service.dto.AssetServiceRecordDTO;
import com.mycompany.myapp.service.dto.EmployeeDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link AssetServiceRecord} and its DTO {@link AssetServiceRecordDTO}.
 */
@Mapper(componentModel = "spring")
public interface AssetServiceRecordMapper extends EntityMapper<AssetServiceRecordDTO, AssetServiceRecord> {
    @Mapping(target = "asset", source = "asset", qualifiedByName = "assetCode")
    @Mapping(target = "performedBy", source = "performedBy", qualifiedByName = "employeeFullName")
    AssetServiceRecordDTO toDto(AssetServiceRecord s);

    @Named("assetCode")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "code", source = "code")
    AssetDTO toDtoAssetCode(Asset asset);

    @Named("employeeFullName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    EmployeeDTO toDtoEmployeeFullName(Employee employee);
}
