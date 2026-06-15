package com.mycompany.myapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AssetServiceRecordDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(AssetServiceRecordDTO.class);
        AssetServiceRecordDTO assetServiceRecordDTO1 = new AssetServiceRecordDTO();
        assetServiceRecordDTO1.setId(1L);
        AssetServiceRecordDTO assetServiceRecordDTO2 = new AssetServiceRecordDTO();
        assertThat(assetServiceRecordDTO1).isNotEqualTo(assetServiceRecordDTO2);
        assetServiceRecordDTO2.setId(assetServiceRecordDTO1.getId());
        assertThat(assetServiceRecordDTO1).isEqualTo(assetServiceRecordDTO2);
        assetServiceRecordDTO2.setId(2L);
        assertThat(assetServiceRecordDTO1).isNotEqualTo(assetServiceRecordDTO2);
        assetServiceRecordDTO1.setId(null);
        assertThat(assetServiceRecordDTO1).isNotEqualTo(assetServiceRecordDTO2);
    }
}
