package com.captionstudio.backend.config;

import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Configures the RestClient used for Google Gemini API requests.
 */
@Configuration
public class GeminiClientConfig {

    @Bean
    RestClient geminiRestClient(RestClient.Builder builder, GeminiProperties geminiProperties) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(geminiProperties.timeoutSeconds()));

        return builder
                .baseUrl(geminiProperties.baseUrl())
                .requestFactory(requestFactory)
                .build();
    }
}
