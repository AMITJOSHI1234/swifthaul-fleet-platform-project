package com.swifthaul.trip.messaging;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import jakarta.jms.Session;
import jakarta.jms.TextMessage;

import org.slf4j.MDC;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class TripEventPublisher {

    private static final String QUEUE_NAME =
            "fleet.trip.completed";

    private final JmsTemplate jmsTemplate;
    private final JsonMapper objectMapper;

    public TripEventPublisher(
            JmsTemplate jmsTemplate,
            JsonMapper objectMapper) {

        this.jmsTemplate = jmsTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishTripCompleted(
            TripCompletedMessage event) {

        try {
            String json =
                    objectMapper.writeValueAsString(event);

            jmsTemplate.send(QUEUE_NAME, (Session session) -> {

                TextMessage message =
                        session.createTextMessage(json);

                message.setStringProperty(
                        "_type",
                        "TripCompleted");

                String requestId = MDC.get("requestId");

                if (requestId != null) {
                    message.setStringProperty(
                            "requestId", requestId);
                }

                return message;
            });

        } catch (JacksonException  ex) {
            throw new IllegalStateException(
                    "Failed to publish trip completed event", ex);
        }
    }
}