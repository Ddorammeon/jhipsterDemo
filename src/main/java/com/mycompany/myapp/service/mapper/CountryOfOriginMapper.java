package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.CountryOfOrigin;
import com.mycompany.myapp.service.dto.CountryOfOriginDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link CountryOfOrigin} and its DTO {@link CountryOfOriginDTO}.
 */
@Mapper(componentModel = "spring")
public interface CountryOfOriginMapper extends EntityMapper<CountryOfOriginDTO, CountryOfOrigin> {}
