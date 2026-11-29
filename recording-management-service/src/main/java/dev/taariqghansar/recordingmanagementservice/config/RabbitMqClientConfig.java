package dev.taariqghansar.recordingmanagementservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqClientConfig {

    @Bean
    public Queue deviceLocationQueue(RabbitMqProperties rabbitMqProperties) {
        return new Queue(rabbitMqProperties.getLocationPings(), true);
    }

    @Bean
    public Queue recordingEventsQueue(RabbitMqProperties rabbitMqProperties) {
        return new Queue(rabbitMqProperties.getRecordingEvents(), true);
    }
}
