package dev.taariqghansar.recordingmanagementservice.consumer;

import dev.taariqghansar.recordingmanagementservice.service.RecordingSessionService;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import dev.taariqghansar.recordingmanagementservice.consumer.message.RecordingEventMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class RecordingSessionQueueConsumer {

    private final ObjectMapper objectMapper;
    private final RecordingSessionService recordingSessionService;

    @RabbitListener(queues = "${rabbitmq.queue.recording-events}")
    public void consume(Message message) {
        RecordingEventMessage event;
        try {
            event = objectMapper.readValue(message.getBody(), RecordingEventMessage.class);
        } catch (JacksonException exception) {
            log.error("Could not deserialize recording event message", exception);
            throw new IllegalArgumentException("Invalid recording event message", exception);
        }

        if (event.eventType() == null || event.eventType().isBlank()
                || event.deviceId() == null || event.deviceId().isBlank()
                || event.timestamp() == null) {
            throw new IllegalArgumentException(
                    "Recording event must include eventType, deviceId, and timestamp"
            );
        }

        switch (event.eventType()) {
            case "StartRecording" ->
                    recordingSessionService.startSession(event.deviceId(), event.timestamp());
            case "StopRecording" ->
                    recordingSessionService.stopSession(event.deviceId(), event.timestamp());
            default -> throw new IllegalArgumentException(
                    "Unsupported recording event type: " + event.eventType()
            );
        }
        log.debug("Processed {} event for device {}", event.eventType(), event.deviceId());
    }
}
