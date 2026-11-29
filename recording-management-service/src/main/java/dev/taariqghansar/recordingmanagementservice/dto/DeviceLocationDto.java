package dev.taariqghansar.recordingmanagementservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;

import java.time.OffsetDateTime;

@Builder
public record DeviceLocationDto (
        Long id,
        @JsonFormat(shape = JsonFormat.Shape.NUMBER, pattern = "0.0000")
        double lat,
        @JsonFormat(shape = JsonFormat.Shape.NUMBER, pattern = "0.0000")
        double lon,
        String deviceId,
        OffsetDateTime timestamp
) {}
