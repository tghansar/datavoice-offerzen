package dev.taariqghansar.rmqmessagegenerator.producer;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;
import dev.taariqghansar.rmqmessagegenerator.config.RabbitMqProperties;
import dev.taariqghansar.rmqmessagegenerator.dto.RecordingDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class RecordingEventProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final RabbitMqProperties rabbitMqProperties;

    public void send(RecordingDto recordingEvent) {
        try {
            byte[] body = objectMapper.writeValueAsBytes(recordingEvent);
            Message message = MessageBuilder
                    .withBody(body)
                    .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                    .build();
            rabbitTemplate.send(rabbitMqProperties.getRecordingEvents(), message);
        } catch (JacksonException exception) {
            log.error("Could not serialize recording event", exception);
            throw new IllegalStateException("Could not serialize recording event", exception);
        }
    }
}
