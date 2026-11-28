package dev.taariqghansar.rmqmessagegenerator.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecordingGenerator {

    private final RecordingEventService recordingEventService;

    private static final int MAX_DEVICE_ID = 20;
    private static final double DUPLICATE_EVENT_CHANCE = 0.15;

    private final Set<String> activeDeviceIds = new HashSet<>();

    @Scheduled(fixedDelay = 5000)
    public synchronized void generateRandomEvent() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        String deviceId = "device-id-" + random.nextInt(1, MAX_DEVICE_ID + 1);
        boolean isActive = activeDeviceIds.contains(deviceId);
        boolean generateDuplicate = random.nextDouble() < DUPLICATE_EVENT_CHANCE;

        if (isActive && !generateDuplicate) {
            activeDeviceIds.remove(deviceId);
            log.info("Generated stop event: {}", recordingEventService.stopRecordingEvent(deviceId));
        } else if (isActive) {
            log.info("Generated duplicate start event: {}", recordingEventService.startRecordingEvent(deviceId));
        } else if (generateDuplicate) {
            log.info("Generated duplicate stop event: {}", recordingEventService.stopRecordingEvent(deviceId));
        } else {
            activeDeviceIds.add(deviceId);
            log.info("Generated start event: {}", recordingEventService.startRecordingEvent(deviceId));
        }
    }
}
