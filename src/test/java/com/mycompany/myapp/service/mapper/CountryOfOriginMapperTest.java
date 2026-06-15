package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.CountryOfOriginAsserts.*;
import static com.mycompany.myapp.domain.CountryOfOriginTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CountryOfOriginMapperTest {

    private CountryOfOriginMapper countryOfOriginMapper;

    @BeforeEach
    void setUp() {
        countryOfOriginMapper = new CountryOfOriginMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getCountryOfOriginSample1();
        var actual = countryOfOriginMapper.toEntity(countryOfOriginMapper.toDto(expected));
        assertCountryOfOriginAllPropertiesEquals(expected, actual);
    }
}
