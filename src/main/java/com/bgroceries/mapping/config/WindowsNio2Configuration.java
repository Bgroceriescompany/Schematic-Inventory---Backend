package com.bgroceries.mapping.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Optional Windows startup mode when the JVM selector's Unix-domain wakeup pipe is unavailable. */
@Configuration
@ConditionalOnProperty(name = "app.server.nio2", havingValue = "true")
public class WindowsNio2Configuration {
    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> nio2Connector() {
        return factory -> factory.setProtocol("org.apache.coyote.http11.Http11Nio2Protocol");
    }
}
