package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AssetCategoryTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static AssetCategory getAssetCategorySample1() {
        return new AssetCategory().id(1L).code("code1").name("name1");
    }

    public static AssetCategory getAssetCategorySample2() {
        return new AssetCategory().id(2L).code("code2").name("name2");
    }

    public static AssetCategory getAssetCategoryRandomSampleGenerator() {
        return new AssetCategory().id(longCount.incrementAndGet()).code(UUID.randomUUID().toString()).name(UUID.randomUUID().toString());
    }
}
