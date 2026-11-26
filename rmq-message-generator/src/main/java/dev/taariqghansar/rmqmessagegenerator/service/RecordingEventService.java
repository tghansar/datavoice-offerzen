package dev.taariqghansar.rmqmessagegenerator.service;

import dev.taariqghansar.rmqmessagegenerator.dto.RecordingDto;
import dev.taariqghansar.rmqmessagegenerator.producer.RecordingEventProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecordingEventService {

    private final RecordingEventProducer recordingEventProducer;

    public RecordingDto startRecordingEvent(String deviceId) {
        return publishEvent(deviceId, "StartRecording");
    }

    public RecordingDto stopRecordingEvent(String deviceId) {
        return publishEvent(deviceId, "StopRecording");
    }

    private RecordingDto publishEvent(String deviceId, String eventType) {
        var event = RecordingDto.builder()
                .eventType(eventType)
                .eventId(UUID.randomUUID().toString())
                .deviceId(deviceId)
                .timestamp(OffsetDateTime.now())
                .build();
        recordingEventProducer.send(event);
        return event;
    }
}
