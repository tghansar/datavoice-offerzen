package dev.taariqghansar.recordingmanagementservice.dto;

import lombok.Builder;

import java.time.OffsetDateTime;

@Builder
public record DeviceLocationDto (
        Long id,
        double lat,
        double lon,
        String deviceId,
        OffsetDateTime timestamp
) {}
