package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class LocationTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Location getLocationSample1() {
        return new Location().id(1L).code("code1").name("name1").building("building1").floor("floor1").room("room1");
    }

    public static Location getLocationSample2() {
        return new Location().id(2L).code("code2").name("name2").building("building2").floor("floor2").room("room2");
    }

    public static Location getLocationRandomSampleGenerator() {
        return new Location()
            .id(longCount.incrementAndGet())
            .code(UUID.randomUUID().toString())
            .name(UUID.randomUUID().toString())
            .building(UUID.randomUUID().toString())
            .floor(UUID.randomUUID().toString())
            .room(UUID.randomUUID().toString());
    }
}
