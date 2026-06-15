package com.mycompany.myapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class InventoryCheckDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(InventoryCheckDTO.class);
        InventoryCheckDTO inventoryCheckDTO1 = new InventoryCheckDTO();
        inventoryCheckDTO1.setId(1L);
        InventoryCheckDTO inventoryCheckDTO2 = new InventoryCheckDTO();
        assertThat(inventoryCheckDTO1).isNotEqualTo(inventoryCheckDTO2);
        inventoryCheckDTO2.setId(inventoryCheckDTO1.getId());
        assertThat(inventoryCheckDTO1).isEqualTo(inventoryCheckDTO2);
        inventoryCheckDTO2.setId(2L);
        assertThat(inventoryCheckDTO1).isNotEqualTo(inventoryCheckDTO2);
        inventoryCheckDTO1.setId(null);
        assertThat(inventoryCheckDTO1).isNotEqualTo(inventoryCheckDTO2);
    }
}
