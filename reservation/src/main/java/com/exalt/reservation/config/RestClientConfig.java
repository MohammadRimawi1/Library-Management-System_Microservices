package com.exalt.reservation.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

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
        return RestClient.builder()
                .baseUrl(catalogServiceUrl)
                .build();
    }
}