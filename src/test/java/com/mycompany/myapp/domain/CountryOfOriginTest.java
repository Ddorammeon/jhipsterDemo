package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.CountryOfOriginTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CountryOfOriginTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(CountryOfOrigin.class);
        CountryOfOrigin countryOfOrigin1 = getCountryOfOriginSample1();
        CountryOfOrigin countryOfOrigin2 = new CountryOfOrigin();
        assertThat(countryOfOrigin1).isNotEqualTo(countryOfOrigin2);

        countryOfOrigin2.setId(countryOfOrigin1.getId());
        assertThat(countryOfOrigin1).isEqualTo(countryOfOrigin2);

        countryOfOrigin2 = getCountryOfOriginSample2();
        assertThat(countryOfOrigin1).isNotEqualTo(countryOfOrigin2);
    }
}
