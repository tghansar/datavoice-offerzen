package dev.taariqghansar.recordingmanagementservice.dto;

import java.time.OffsetDateTime;

public record RecordingSessionDto(
        Long id,
        String eventType,
        String deviceId,
        Boolean isSessionActive,
        String callId,
        OffsetDateTime startTime,
        OffsetDateTime endTime
) {
}
