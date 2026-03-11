package backend.academy.linktracker.bot.infrastructure.configuration;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.properties.ScrapperProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class ScrapperClientConfig {
    @Bean
    public ScrapperClient scrapperClient(RestClient.Builder builder, ScrapperProperties scrapperProperties) {
        RestClient restClient = builder
            .baseUrl(scrapperProperties.url())
            .build();

        RestClientAdapter adapter = RestClientAdapter.create(restClient);

        HttpServiceProxyFactory httpServiceProxyFactory = HttpServiceProxyFactory
            .builderFor(adapter)
            .build();

        return httpServiceProxyFactory.createClient(ScrapperClient.class);
    }

}
