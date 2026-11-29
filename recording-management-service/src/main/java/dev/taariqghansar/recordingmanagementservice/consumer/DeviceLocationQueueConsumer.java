package dev.taariqghansar.recordingmanagementservice.consumer;

import dev.taariqghansar.recordingmanagementservice.consumer.message.DeviceLocationMessage;
import dev.taariqghansar.recordingmanagementservice.service.DeviceLocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@RequiredArgsConstructor
@Component
public class DeviceLocationQueueConsumer {

    private final ObjectMapper objectMapper;
    private final DeviceLocationService deviceLocationService;

    @RabbitListener(queues = "${rabbitmq.queue.location-pings}")
    public void consume(Message message) {
        DeviceLocationMessage location;
        try {
            location = objectMapper.readValue(message.getBody(), DeviceLocationMessage.class);
        } catch (JacksonException exception) {
            log.error("Could not deserialize device location message", exception);
            throw new IllegalArgumentException("Invalid device location message", exception);
        }

        if (location.deviceId() == null || location.deviceId().isBlank()
                || location.timestamp() == null
                || !Double.isFinite(location.lat()) || location.lat() < -90 || location.lat() > 90
                || !Double.isFinite(location.lon()) || location.lon() < -180 || location.lon() > 180) {
            throw new IllegalArgumentException(
                    "Device location must include deviceId and timestamp with valid coordinates"
            );
        }

        var savedLocation = deviceLocationService.save(location);
        log.debug("Saved location ping {} for device {} at ({}, {}) at {}",
                savedLocation.id(), savedLocation.deviceId(), savedLocation.lat(),
                savedLocation.lon(), savedLocation.timestamp());
    }
}
