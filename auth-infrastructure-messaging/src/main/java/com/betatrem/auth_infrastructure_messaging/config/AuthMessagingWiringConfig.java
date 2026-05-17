package com.betatrem.auth_infrastructure_messaging.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.betatrem.auth_infrastructure_messaging.UserRegisteredIntegrationEventHandler;
import com.betatrem.identity_contract.v1.events.payloads.UserRegisteredPayload;
import com.betatrem.shared_kernel_application.common.interfaces.bus.ICommandBus;
import com.betatrem.shared_kernel_application.common.interfaces.event.IIntegrationEventHandler;

@Configuration
public class AuthMessagingWiringConfig {

    @Bean
    public IIntegrationEventHandler<UserRegisteredPayload> userRegisteredIntegrationEventHandler(
            ICommandBus commandBus) {
        return new UserRegisteredIntegrationEventHandler(commandBus);
    }
}
