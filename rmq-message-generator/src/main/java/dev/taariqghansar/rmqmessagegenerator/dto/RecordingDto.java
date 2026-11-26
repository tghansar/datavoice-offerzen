package dev.taariqghansar.rmqmessagegenerator.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
public class RecordingDto {
    private String eventType;
    private String eventId;
    private String deviceId;
    private OffsetDateTime timestamp;
}
