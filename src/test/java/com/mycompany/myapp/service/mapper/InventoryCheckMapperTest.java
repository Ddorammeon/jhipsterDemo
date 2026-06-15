package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.InventoryCheckAsserts.*;
import static com.mycompany.myapp.domain.InventoryCheckTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InventoryCheckMapperTest {

    private InventoryCheckMapper inventoryCheckMapper;

    @BeforeEach
    void setUp() {
        inventoryCheckMapper = new InventoryCheckMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getInventoryCheckSample1();
        var actual = inventoryCheckMapper.toEntity(inventoryCheckMapper.toDto(expected));
        assertInventoryCheckAllPropertiesEquals(expected, actual);
    }
}
