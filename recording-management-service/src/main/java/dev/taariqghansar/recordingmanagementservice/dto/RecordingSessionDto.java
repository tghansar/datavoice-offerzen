package dev.taariqghansar.recordingmanagementservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.OffsetDateTime;

public record RecordingSessionDto(
        Long id,
        String eventType,
        String deviceId,
        Boolean isSessionActive,
        String callId,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        OffsetDateTime startTime,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        OffsetDateTime endTime,
        String speechContent
) {}
