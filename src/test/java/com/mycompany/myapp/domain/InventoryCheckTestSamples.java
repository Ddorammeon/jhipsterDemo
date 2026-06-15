package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class InventoryCheckTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static InventoryCheck getInventoryCheckSample1() {
        return new InventoryCheck().id(1L);
    }

    public static InventoryCheck getInventoryCheckSample2() {
        return new InventoryCheck().id(2L);
    }

    public static InventoryCheck getInventoryCheckRandomSampleGenerator() {
        return new InventoryCheck().id(longCount.incrementAndGet());
    }
}
