package dev.taariqghansar.rmqmessagegenerator.service;

import dev.taariqghansar.rmqmessagegenerator.dto.DeviceLocationDto;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

@Service
@RequiredArgsConstructor
public class LocationGenerator {

    private static final Logger LOGGER = Logger.getLogger(LocationGenerator.class.getName());
    private static final int MAX_DEVICE_ID = 20;
    private static final long MIN_SESSION_SECONDS = 30;
    private static final long MAX_SESSION_SECONDS = 120;
    private static final double EARTH_METERS_PER_DEGREE = 111_320;
    private static final double MAX_STEP_METERS = 30;

    private final LocationPingService locationPingService;

    private String currentDeviceId;
    private long sessionEndsAt;
    private double latitude;
    private double longitude;

    @Scheduled(fixedDelay = 10000)
    public void generateRandomPing() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        long now = System.currentTimeMillis();

        if (currentDeviceId == null || now >= sessionEndsAt) {
            startNewSession(random, now);
        } else {
            moveLocation(random);
        }

        DeviceLocationDto ping = new DeviceLocationDto(latitude, longitude, currentDeviceId, OffsetDateTime.now());
        DeviceLocationDto publishedPing = locationPingService.publishLocation(ping);
        LOGGER.info(() -> "Generated location ping: " + publishedPing);
    }

    private void startNewSession(ThreadLocalRandom random, long now) {
        String previousDeviceId = currentDeviceId;
        do {
            currentDeviceId = "device-id-" + random.nextInt(1, MAX_DEVICE_ID + 1);
        } while (currentDeviceId.equals(previousDeviceId));
        long sessionSeconds = random.nextLong(MIN_SESSION_SECONDS, MAX_SESSION_SECONDS + 1);
        sessionEndsAt = now + sessionSeconds * 1000;
        latitude = random.nextDouble(-80, 80);
        longitude = random.nextDouble(-180, 180);
    }

    private void moveLocation(ThreadLocalRandom random) {
        double bearing = random.nextDouble(0, 2 * Math.PI);
        double distance = random.nextDouble(1, MAX_STEP_METERS);
        latitude += distance * Math.cos(bearing) / EARTH_METERS_PER_DEGREE;
        double longitudeScale = EARTH_METERS_PER_DEGREE * Math.cos(Math.toRadians(latitude));
        longitude += distance * Math.sin(bearing) / longitudeScale;
        longitude = ((longitude + 180) % 360 + 360) % 360 - 180;
    }
}
