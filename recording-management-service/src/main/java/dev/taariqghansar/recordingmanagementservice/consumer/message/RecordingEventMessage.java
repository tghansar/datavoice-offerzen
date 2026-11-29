package dev.taariqghansar.recordingmanagementservice.consumer.message;

import java.time.OffsetDateTime;

public record RecordingEventMessage(
        String eventType,
        String eventId,
        String deviceId,
        OffsetDateTime timestamp
) {}
