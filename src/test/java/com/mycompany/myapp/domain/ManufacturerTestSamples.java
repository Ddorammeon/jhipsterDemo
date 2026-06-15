package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ManufacturerTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Manufacturer getManufacturerSample1() {
        return new Manufacturer()
            .id(1L)
            .code("code1")
            .name("name1")
            .phone("phone1")
            .email("email1")
            .address("address1")
            .website("website1");
    }

    public static Manufacturer getManufacturerSample2() {
        return new Manufacturer()
            .id(2L)
            .code("code2")
            .name("name2")
            .phone("phone2")
            .email("email2")
            .address("address2")
            .website("website2");
    }

    public static Manufacturer getManufacturerRandomSampleGenerator() {
        return new Manufacturer()
            .id(longCount.incrementAndGet())
            .code(UUID.randomUUID().toString())
            .name(UUID.randomUUID().toString())
            .phone(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString())
            .address(UUID.randomUUID().toString())
            .website(UUID.randomUUID().toString());
    }
}
