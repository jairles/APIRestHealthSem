package com.health.healthsem.discharge.fhir;

import java.net.http.HttpClient;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Cliente HTTP usado para enviar los Bundles al servidor FHIR. Solo se
 * registra con el perfil {@code fhir}.
 */
@Configuration
@Profile("fhir")
@EnableConfigurationProperties(FhirServerProperties.class)
public class FhirClientConfig {

    @Bean
    RestClient fhirRestClient(FhirServerProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(properties.connectTimeout())
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.readTimeout());

        return RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }
}
