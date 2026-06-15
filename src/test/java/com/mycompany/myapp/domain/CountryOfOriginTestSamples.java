package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class CountryOfOriginTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static CountryOfOrigin getCountryOfOriginSample1() {
        return new CountryOfOrigin().id(1L).code("code1").name("name1");
    }

    public static CountryOfOrigin getCountryOfOriginSample2() {
        return new CountryOfOrigin().id(2L).code("code2").name("name2");
    }

    public static CountryOfOrigin getCountryOfOriginRandomSampleGenerator() {
        return new CountryOfOrigin().id(longCount.incrementAndGet()).code(UUID.randomUUID().toString()).name(UUID.randomUUID().toString());
    }
}
