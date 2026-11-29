package dev.taariqghansar.rmqmessagegenerator.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqClientConfig {

    @Bean
    public Queue recordingEventsQueue(RabbitMqProperties properties) {
        return new Queue(properties.getRecordingEvents(), true);
    }

    @Bean
    public Queue locationPingsQueue(RabbitMqProperties properties) {
        return new Queue(properties.getLocationPings(), true);
    }
}
