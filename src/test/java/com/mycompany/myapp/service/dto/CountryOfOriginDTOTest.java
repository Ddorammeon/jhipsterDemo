package com.mycompany.myapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CountryOfOriginDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(CountryOfOriginDTO.class);
        CountryOfOriginDTO countryOfOriginDTO1 = new CountryOfOriginDTO();
        countryOfOriginDTO1.setId(1L);
        CountryOfOriginDTO countryOfOriginDTO2 = new CountryOfOriginDTO();
        assertThat(countryOfOriginDTO1).isNotEqualTo(countryOfOriginDTO2);
        countryOfOriginDTO2.setId(countryOfOriginDTO1.getId());
        assertThat(countryOfOriginDTO1).isEqualTo(countryOfOriginDTO2);
        countryOfOriginDTO2.setId(2L);
        assertThat(countryOfOriginDTO1).isNotEqualTo(countryOfOriginDTO2);
        countryOfOriginDTO1.setId(null);
        assertThat(countryOfOriginDTO1).isNotEqualTo(countryOfOriginDTO2);
    }
}
