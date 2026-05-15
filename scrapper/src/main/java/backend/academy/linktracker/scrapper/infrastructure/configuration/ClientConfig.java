package backend.academy.linktracker.scrapper.infrastructure.configuration;

import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.scrapper.clients.GitHubClient;
import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class ClientConfig {
    @Bean
    public GitHubClient gitHubClient(RestClient.Builder builder, GithubProperties properties) {
        RestClient restClient = builder.baseUrl(properties.getBaseUrl())
                .defaultHeader(properties.getAcceptName(), properties.getAcceptValue())
                .defaultHeader(properties.getAuthorizationName(), properties.getAuthorizationValue())
                .defaultHeader(properties.getGithubApiName(), properties.getGithubApiValue())
                .defaultUriVariables(Map.of(
                        properties.getPerPageName(), properties.getPerPage(),
                        properties.getSortName(), properties.getSort(),
                        properties.getDirectionName(), properties.getDirection()))
                .build();

        RestClientAdapter adapter = RestClientAdapter.create(restClient);

        HttpServiceProxyFactory httpServiceProxyFactory =
                HttpServiceProxyFactory.builderFor(adapter).build();

        return httpServiceProxyFactory.createClient(GitHubClient.class);
    }

    @Bean
    public BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub(GrpcChannelFactory factory) {
        return BotServiceGrpc.newBlockingStub(factory.createChannel("scrapper-client"));
    }

    @Bean
    public StackOverflowClient stackOverflowClient(RestClient.Builder builder, StackoverflowProperties properties) {
        RestClient restClient = builder.baseUrl(properties.getUrl())
                .defaultUriVariables(Map.of(
                        properties.getNameKeyParameter(), properties.getKey(),
                        properties.getNameSiteParameter(), properties.getSite(),
                        properties.getPageSizeName(), properties.getPageSize(),
                        properties.getOrderName(), properties.getOrder(),
                        properties.getSortName(), properties.getSort(),
                        properties.getCommentFilterName(), properties.getCommentFilter(),
                        properties.getAnswerFilterName(), properties.getAnswerFilter(),
                        properties.getTitleFilterName(), properties.getTitleFilter()))
                .build();

        RestClientAdapter adapter = RestClientAdapter.create(restClient);
        HttpServiceProxyFactory httpServiceProxyFactory =
                HttpServiceProxyFactory.builderFor(adapter).build();

        return httpServiceProxyFactory.createClient(StackOverflowClient.class);
    }
}
