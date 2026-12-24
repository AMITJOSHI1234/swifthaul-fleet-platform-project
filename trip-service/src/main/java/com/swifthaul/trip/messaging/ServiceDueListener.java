package com.swifthaul.trip.messaging;

import com.swifthaul.trip.config.ActiveMqRetryConfig;
import com.swifthaul.trip.service.TripService;
import jakarta.jms.IllegalStateException;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ServiceDueListener {

    private static final Logger log = LoggerFactory.getLogger(ServiceDueListener.class);

    private static final String QUEUE_NAME = "fleet.service.due";

    private final JsonMapper objectMapper;
    private final TripService tripService;

    public ServiceDueListener(JsonMapper objectMapper, TripService tripService) {
        this.objectMapper = objectMapper;
        this.tripService = tripService;
    }

    @JmsListener(destination = QUEUE_NAME,concurrency = "1")
    public void receive(Message message) throws JMSException {
        try {
            String requestId = message.getStringProperty("requestId");

            if(requestId != null){
                MDC.put("requestId", requestId);
            }

            String type = message.getStringProperty("_type");

            if(!"ServiceDue".equals(type)){
                throw new IllegalArgumentException(
                        "Invalid message type: " + type
                );
            }

            if(!(message instanceof TextMessage textMessage)){
                throw new IllegalArgumentException(
                        "Expected a JMS TextMessage"
                );
            }

            String json = textMessage.getText();

            ServiceDueMessage event = objectMapper.readValue(json,ServiceDueMessage.class);

            tripService.handleServiceDue(event);
        }catch (Exception ex){
            int deliveryCount = message.getIntProperty("JMSXDeliveryCount");

            if(deliveryCount >= 4){
                log.error(
                        "message.failed: ServiceDue message failed after {} attempts",
                        deliveryCount,
                        ex
                );
            } else {
                log.warn(
                        "ServiceDue message processing failed. Attempt: {}",
                        deliveryCount,
                        ex
                );
            }

            if(ex instanceof JMSException jmsException){
                throw jmsException;
            }

            if (ex instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }

            throw new RuntimeException("Message processing failed", ex);
        }

        finally {
            MDC.remove( "requestId" );
        }
    }
}
