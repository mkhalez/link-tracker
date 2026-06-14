package backend.academy.linktracker.ai.clients.configuration;

import backend.academy.linktracker.ai.properties.SummarizationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class HuggingFaceClientConfiguration {
    @Bean
    public RestClient restClient(RestClient.Builder builder, SummarizationProperties properties) {
        var clientHttpRequestFactory = new HttpComponentsClientHttpRequestFactory();
        clientHttpRequestFactory.setConnectionRequestTimeout(properties.getRestClientConnectionRequestTimeout());

        return builder.baseUrl(properties.getUrl())
            .defaultHeader("Authorization", "Bearer " + properties.getToken())
            .requestFactory(clientHttpRequestFactory)
            .build();
    }
}
