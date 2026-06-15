package com.mycompany.myapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TransferRecordDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(TransferRecordDTO.class);
        TransferRecordDTO transferRecordDTO1 = new TransferRecordDTO();
        transferRecordDTO1.setId(1L);
        TransferRecordDTO transferRecordDTO2 = new TransferRecordDTO();
        assertThat(transferRecordDTO1).isNotEqualTo(transferRecordDTO2);
        transferRecordDTO2.setId(transferRecordDTO1.getId());
        assertThat(transferRecordDTO1).isEqualTo(transferRecordDTO2);
        transferRecordDTO2.setId(2L);
        assertThat(transferRecordDTO1).isNotEqualTo(transferRecordDTO2);
        transferRecordDTO1.setId(null);
        assertThat(transferRecordDTO1).isNotEqualTo(transferRecordDTO2);
    }
}
