package dev.taariqghansar.rmqmessagegenerator.dto;

import lombok.Builder;

import java.time.OffsetDateTime;

@Builder
public record DeviceLocationDto (
        double lat,
        double lon,
        String deviceId,
        OffsetDateTime timestamp
) {}
