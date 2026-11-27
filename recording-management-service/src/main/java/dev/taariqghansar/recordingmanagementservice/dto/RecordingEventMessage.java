package dev.taariqghansar.recordingmanagementservice.dto;

import java.time.OffsetDateTime;

public record RecordingEventMessage(
        String eventType,
        String eventId,
        String deviceId,
        OffsetDateTime timestamp
) {
}
