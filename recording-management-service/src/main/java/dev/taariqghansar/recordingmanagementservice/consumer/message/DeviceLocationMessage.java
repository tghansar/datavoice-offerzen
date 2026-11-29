package dev.taariqghansar.recordingmanagementservice.consumer.message;

import java.time.OffsetDateTime;

public record DeviceLocationMessage(
        double lat,
        double lon,
        String deviceId,
        OffsetDateTime timestamp
) {}
