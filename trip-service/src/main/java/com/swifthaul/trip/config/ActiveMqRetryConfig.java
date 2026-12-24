package com.swifthaul.trip.config;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.activemq.autoconfigure.ActiveMQConnectionFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ActiveMqRetryConfig {

    @Bean
    public ActiveMQConnectionFactoryCustomizer retryCustomizer(){
        return (ActiveMQConnectionFactory factory) -> {
            var policy = factory.getRedeliveryPolicy();

            policy.setMaximumRedeliveries(3);
            policy.setInitialRedeliveryDelay(1000);
            policy.setUseExponentialBackOff(false);
        };
    }
}
