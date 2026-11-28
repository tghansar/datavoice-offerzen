package dev.taariqghansar.rmqmessagegenerator.producer;


import dev.taariqghansar.rmqmessagegenerator.config.RabbitMqProperties;
import dev.taariqghansar.rmqmessagegenerator.dto.DeviceLocationDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@RequiredArgsConstructor
@Component
public class LocationPingProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final RabbitMqProperties rabbitMqProperties;

    public void send(DeviceLocationDto dto) {
        try {
            byte[] body = objectMapper.writeValueAsBytes(dto);
            Message message = MessageBuilder
                    .withBody(body)
                    .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                    .build();
            rabbitTemplate.send(rabbitMqProperties.getLocationPings(), message);
        } catch (JacksonException exception) {
            log.error("Could not serialize recording event", exception);
            throw new IllegalStateException("Could not serialize recording event", exception);
        }
    }
}
