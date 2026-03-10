package backend.academy.linktracker.scrapper.infrastructure.configuration;

import backend.academy.linktracker.scrapper.clients.GitHubClient;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class GitHubClientConfig {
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
}
