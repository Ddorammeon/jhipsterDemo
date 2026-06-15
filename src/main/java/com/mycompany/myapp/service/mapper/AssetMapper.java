package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.Asset;
import com.mycompany.myapp.domain.AssetCategory;
import com.mycompany.myapp.domain.CountryOfOrigin;
import com.mycompany.myapp.domain.Department;
import com.mycompany.myapp.domain.Location;
import com.mycompany.myapp.domain.Manufacturer;
import com.mycompany.myapp.domain.Supplier;
import com.mycompany.myapp.service.dto.AssetCategoryDTO;
import com.mycompany.myapp.service.dto.AssetDTO;
import com.mycompany.myapp.service.dto.CountryOfOriginDTO;
import com.mycompany.myapp.service.dto.DepartmentDTO;
import com.mycompany.myapp.service.dto.LocationDTO;
import com.mycompany.myapp.service.dto.ManufacturerDTO;
import com.mycompany.myapp.service.dto.SupplierDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Asset} and its DTO {@link AssetDTO}.
 */
@Mapper(componentModel = "spring")
public interface AssetMapper extends EntityMapper<AssetDTO, Asset> {
    @Mapping(target = "category", source = "category", qualifiedByName = "assetCategoryName")
    @Mapping(target = "department", source = "department", qualifiedByName = "departmentName")
    @Mapping(target = "managingDepartment", source = "managingDepartment", qualifiedByName = "departmentName")
    @Mapping(target = "location", source = "location", qualifiedByName = "locationName")
    @Mapping(target = "supplier", source = "supplier", qualifiedByName = "supplierName")
    @Mapping(target = "manufacturer", source = "manufacturer", qualifiedByName = "manufacturerName")
    @Mapping(target = "countryOfOrigin", source = "countryOfOrigin", qualifiedByName = "countryOfOriginName")
    AssetDTO toDto(Asset s);

    @Named("assetCategoryName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    AssetCategoryDTO toDtoAssetCategoryName(AssetCategory assetCategory);

    @Named("departmentName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    DepartmentDTO toDtoDepartmentName(Department department);

    @Named("locationName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    LocationDTO toDtoLocationName(Location location);

    @Named("supplierName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    SupplierDTO toDtoSupplierName(Supplier supplier);

    @Named("manufacturerName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ManufacturerDTO toDtoManufacturerName(Manufacturer manufacturer);

    @Named("countryOfOriginName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    CountryOfOriginDTO toDtoCountryOfOriginName(CountryOfOrigin countryOfOrigin);
}
