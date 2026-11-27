package dev.taariqghansar.recordingmanagementservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RecordingEventsQueueConfiguration {

    @Bean
    public Queue recordingEventsQueue(
            @Value("${rabbitmq.queue.recording-events}") String queueName) {
        return new Queue(queueName, true);
    }
}
