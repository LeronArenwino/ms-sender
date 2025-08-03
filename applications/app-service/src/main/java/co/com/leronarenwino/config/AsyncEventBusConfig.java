package co.com.leronarenwino.config;

import co.com.bancolombia.secretsmanager.api.GenericManagerAsync;
import co.com.bancolombia.secretsmanager.api.exceptions.SecretException;
import co.com.leronarenwino.model.connection.ConnectionProperties;
import org.reactivecommons.async.rabbit.config.RabbitProperties;
import org.reactivecommons.async.rabbit.config.props.AsyncPropsDomain;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;


@Configuration
public class AsyncEventBusConfig {

    private static final Logger log = LoggerFactory.getLogger(AsyncEventBusConfig.class);

    @Value("${aws.secrets.connectionProperties}")
    private String connectionPropertiesSecret;

    private final GenericManagerAsync secretManager;

    public AsyncEventBusConfig(GenericManagerAsync secretManager) {
        this.secretManager = secretManager;
    }

    @Bean
    public AsyncPropsDomain.RabbitSecretFiller rabbitSecretFiller() {
        return (domain, props) -> {
            if (connectionPropertiesSecret != null) {
                log.info("Loading RabbitMQ connection properties from secret: {}", connectionPropertiesSecret);
                try {
                    getFromSecret(connectionPropertiesSecret)
                            .doOnNext(rabbitProperties -> {
                                props.setConnectionProperties(rabbitProperties);
                                log.info("RabbitMQ connection properties loaded successfully with host: '{}'",
                                        rabbitProperties.getHost());
                            })
                            .block();
                } catch (SecretException e) {
                    throw new RuntimeException(e);
                }
            }
        };
    }

    private Mono<RabbitProperties> getFromSecret(String secretName) throws SecretException {
        return secretManager.getSecret(secretName, ConnectionProperties.class)
                .map(connectionProperties -> {
                    connectionProperties.validateRequiredFields();
                    RabbitProperties rabbitProperties = new RabbitProperties();
                    rabbitProperties.setHost(connectionProperties.hostname());
                    rabbitProperties.setUsername(connectionProperties.username());
                    rabbitProperties.setPassword(connectionProperties.password());
                    rabbitProperties.setPort(connectionProperties.port());
                    rabbitProperties.setVirtualHost(connectionProperties.virtualhost());
                    rabbitProperties.getSsl().setEnabled(connectionProperties.ssl());
                    return rabbitProperties;
                })
                .doOnError(e -> log.error("Error loading secret '{}': {}", secretName, e.getMessage()));
    }

}
