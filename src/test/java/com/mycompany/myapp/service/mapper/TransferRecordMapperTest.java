package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.TransferRecordAsserts.*;
import static com.mycompany.myapp.domain.TransferRecordTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TransferRecordMapperTest {

    private TransferRecordMapper transferRecordMapper;

    @BeforeEach
    void setUp() {
        transferRecordMapper = new TransferRecordMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getTransferRecordSample1();
        var actual = transferRecordMapper.toEntity(transferRecordMapper.toDto(expected));
        assertTransferRecordAllPropertiesEquals(expected, actual);
    }
}
