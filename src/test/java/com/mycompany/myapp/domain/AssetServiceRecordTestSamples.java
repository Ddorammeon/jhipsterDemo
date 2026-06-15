package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class AssetServiceRecordTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static AssetServiceRecord getAssetServiceRecordSample1() {
        return new AssetServiceRecord().id(1L);
    }

    public static AssetServiceRecord getAssetServiceRecordSample2() {
        return new AssetServiceRecord().id(2L);
    }

    public static AssetServiceRecord getAssetServiceRecordRandomSampleGenerator() {
        return new AssetServiceRecord().id(longCount.incrementAndGet());
    }
}
