package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AssetTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Asset getAssetSample1() {
        return new Asset().id(1L).code("code1").name("name1").serialNumber("serialNumber1").model("model1");
    }

    public static Asset getAssetSample2() {
        return new Asset().id(2L).code("code2").name("name2").serialNumber("serialNumber2").model("model2");
    }

    public static Asset getAssetRandomSampleGenerator() {
        return new Asset()
            .id(longCount.incrementAndGet())
            .code(UUID.randomUUID().toString())
            .name(UUID.randomUUID().toString())
            .serialNumber(UUID.randomUUID().toString())
            .model(UUID.randomUUID().toString());
    }
}
