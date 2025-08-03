package co.com.leronarenwino.config;

import co.com.bancolombia.secretsmanager.api.GenericManagerAsync;
import co.com.bancolombia.secretsmanager.config.AWSSecretsManagerConfig;
import co.com.bancolombia.secretsmanager.connector.AWSSecretManagerConnectorAsync;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.regions.Region;

@Configuration
public class SecretsConfig {

    @Value("${aws.secrets.config.cacheSeconds:0}")
    private int cacheSeconds;

    @Value("${aws.secrets.config.cacheSize:0}")
    private int cacheSize;

    @Value("${aws.secrets.config.endpoint:http://localhost:4566}")
    private String endpoint;

    @Value("${aws.secrets.config.region:us-east-1}")
    private String region;

    @Bean
    @Profile("!local")
    public GenericManagerAsync secretManager() {
        return new AWSSecretManagerConnectorAsync(
                AWSSecretsManagerConfig.builder()
                        .region(Region.of(region))
                        .cacheSize(cacheSize)
                        .cacheSeconds(cacheSeconds)
                        .build()
        );
    }

    @Bean
    @Profile("local")
    public GenericManagerAsync localSecretManager() {
        return new AWSSecretManagerConnectorAsync(
                AWSSecretsManagerConfig.builder()
                        .endpoint(endpoint)
                        .region(Region.of(region))
                        .cacheSize(cacheSize)
                        .cacheSeconds(cacheSeconds)
                        .build()
        );
    }

}
