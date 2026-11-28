package dev.taariqghansar.rmqmessagegenerator.dto;

import lombok.Builder;

import java.time.OffsetDateTime;

@Builder
public record RecordingDto (
        String eventType,
        String eventId,
        String deviceId,
        OffsetDateTime timestamp
) {}
