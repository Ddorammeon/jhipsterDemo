package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class TransferRecordTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static TransferRecord getTransferRecordSample1() {
        return new TransferRecord().id(1L);
    }

    public static TransferRecord getTransferRecordSample2() {
        return new TransferRecord().id(2L);
    }

    public static TransferRecord getTransferRecordRandomSampleGenerator() {
        return new TransferRecord().id(longCount.incrementAndGet());
    }
}
