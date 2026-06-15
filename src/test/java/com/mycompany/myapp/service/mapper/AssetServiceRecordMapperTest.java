package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.AssetServiceRecordAsserts.*;
import static com.mycompany.myapp.domain.AssetServiceRecordTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AssetServiceRecordMapperTest {

    private AssetServiceRecordMapper assetServiceRecordMapper;

    @BeforeEach
    void setUp() {
        assetServiceRecordMapper = new AssetServiceRecordMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getAssetServiceRecordSample1();
        var actual = assetServiceRecordMapper.toEntity(assetServiceRecordMapper.toDto(expected));
        assertAssetServiceRecordAllPropertiesEquals(expected, actual);
    }
}
