package dev.taariqghansar.recordingmanagementservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "rabbitmq.queue")
public class RabbitMqProperties {
    private String recordingEvents;
    private String locationPings;
}
