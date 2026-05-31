package backend.academy.linktracker.bot.service.handlers.implementation.sender.configuration;

import backend.academy.linktracker.bot.properties.ValKeyProperty;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.LinksClientService;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.TagsClientService;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.client.side.caching.LinksServiceClientCaching;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.client.side.caching.TagsServiceClientCaching;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.core.LinksSenderCore;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.core.TagsSenderCore;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.without.client.side.caching.LinksServiceWithoutClientCaching;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.without.client.side.caching.TagsServiceWithoutClientCaching;
import com.fasterxml.jackson.databind.ObjectMapper;
import glide.api.GlideClusterClient;
import glide.api.models.configuration.ClientSideCache;
import glide.api.models.configuration.EvictionPolicy;
import glide.api.models.configuration.GlideClusterClientConfiguration;
import glide.api.models.configuration.NodeAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SenderConfig {
    @Bean
    @ConditionalOnProperty(prefix = "valkey.client-side-caching", name = "enable", havingValue = "true")
    public GlideClusterClient glideClusterClient(
            ClientSideCachingProperties clientSideCachingConfig, ValKeyProperty valKeyProperty) {
        ClientSideCache cache = ClientSideCache.builder()
                .maxCacheKb(clientSideCachingConfig.getMaxCacheKb())
                .entryTtlMs(clientSideCachingConfig.getEntryTtlMs())
                .evictionPolicy(EvictionPolicy.LRU)
                .build();

        List<NodeAddress> nodeAddresses = new ArrayList<>();
        for (var port : valKeyProperty.getPorts()) {
            nodeAddresses.add(NodeAddress.builder()
                    .port(port)
                    .host(valKeyProperty.getHostName())
                    .build());
        }

        GlideClusterClientConfiguration glideClusterClientConfiguration = GlideClusterClientConfiguration.builder()
                .addresses(nodeAddresses)
                .clientSideCache(cache)
                .build();
        try {
            return GlideClusterClient.createClient(glideClusterClientConfiguration)
                    .get();
        } catch (ExecutionException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("failed to create GlideClusterClient", e);
        } catch (InterruptedException e) {
            throw new IllegalStateException("interrupted while creating GlideClusterClient", e);
        }
    }

    @Bean
    @ConditionalOnProperty(prefix = "valkey.client-side-caching", name = "enable", havingValue = "true")
    public LinksClientService linksServiceClientCaching(
            GlideClusterClient glideClusterClient,
            ValKeyProperty valKeyProperty,
            LinksSenderCore getLinksSenderCore,
            ObjectMapper mapper) {
        return new LinksServiceClientCaching(glideClusterClient, valKeyProperty, getLinksSenderCore, mapper);
    }

    @Bean
    @ConditionalOnProperty(prefix = "valkey.client-side-caching", name = "enable", havingValue = "false")
    public LinksClientService linksServiceWithoutClientCaching(LinksSenderCore getLinksSenderService) {
        return new LinksServiceWithoutClientCaching(getLinksSenderService);
    }

    @Bean
    @ConditionalOnProperty(prefix = "valkey.client-side-caching", name = "enable", havingValue = "true")
    public TagsClientService tagsServiceClientCaching(
            GlideClusterClient glideClusterClient, ValKeyProperty valKeyProperty, TagsSenderCore tagsSenderCore) {
        return new TagsServiceClientCaching(glideClusterClient, valKeyProperty, tagsSenderCore);
    }

    @Bean
    @ConditionalOnProperty(prefix = "valkey.client-side-caching", name = "enable", havingValue = "false")
    public TagsClientService tagsServiceWithoutClientCaching(TagsSenderCore tagsSenderCore) {
        return new TagsServiceWithoutClientCaching(tagsSenderCore);
    }

    @Bean
    @ConditionalOnMissingBean(ObjectMapper.class)
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
