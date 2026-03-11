package backend.academy.linktracker.scrapper.infrastructure.configuration;

import backend.academy.linktracker.scrapper.clients.GitHubClient;
import backend.academy.linktracker.scrapper.clients.BotClient;
import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.properties.BotProperties;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import java.util.Map;

@Configuration
public class ClientConfig {
    @Bean
    public GitHubClient gitHubClient(RestClient.Builder builder, GithubProperties properties) {
        RestClient restClient = builder
            .baseUrl(properties.getBaseUrl())
            .defaultHeader(properties.getAcceptName(), properties.getAcceptValue())
            .defaultHeader(properties.getAuthorizationName(), properties.getAuthorizationValue())
            .defaultHeader(properties.getGithubApiName(), properties.getGithubApiValue())
            .build();

        RestClientAdapter adapter = RestClientAdapter.create(restClient);

        HttpServiceProxyFactory httpServiceProxyFactory = HttpServiceProxyFactory
            .builderFor(adapter)
            .build();

        return httpServiceProxyFactory.createClient(GitHubClient.class);
    }

    @Bean
    public BotClient telegramClient(RestClient.Builder builder, BotProperties properties) {
        RestClient restClient = builder
            .baseUrl(properties.getUrl())
            .build();

        RestClientAdapter adapter = RestClientAdapter.create(restClient);
        HttpServiceProxyFactory httpServiceProxyFactory = HttpServiceProxyFactory
            .builderFor(adapter)
            .build();

        return httpServiceProxyFactory.createClient(BotClient.class);
    }

    @Bean
    public StackOverflowClient stackOverflowClient(RestClient.Builder builder, StackoverflowProperties properties) {
        RestClient restClient = builder
            .baseUrl(properties.getUrl())
            .defaultUriVariables(Map.of(
                properties.getNameKeyParameter(), properties.getKey(),
                properties.getNameSiteParameter(), properties.getSite()
            ))
            .build();

        RestClientAdapter adapter = RestClientAdapter.create(restClient);
        HttpServiceProxyFactory httpServiceProxyFactory = HttpServiceProxyFactory
            .builderFor(adapter)
            .build();

        return httpServiceProxyFactory.createClient(StackOverflowClient.class);
    }
}
