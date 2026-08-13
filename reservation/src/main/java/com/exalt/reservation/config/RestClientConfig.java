package com.exalt.reservation.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * configures the RestClient used to call the Catalog service synchronously
 * @author Mohammad Rimawi
 */
@Configuration
public class RestClientConfig {

    @Value("${catalog.service.url}")
    private String catalogServiceUrl;

    @Bean
    public RestClient catalogRestClient() {
        HttpClientSettings settings = HttpClientSettings.defaults()
                .withConnectTimeout(Duration.ofSeconds(3))
                .withReadTimeout(Duration.ofSeconds(5));

        ClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.detect().build(settings);

        return RestClient.builder()
                .baseUrl(catalogServiceUrl)
                .requestFactory(factory)
                .build();
    }
}