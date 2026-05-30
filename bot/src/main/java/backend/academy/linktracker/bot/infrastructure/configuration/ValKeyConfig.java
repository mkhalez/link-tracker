package backend.academy.linktracker.bot.infrastructure.configuration;

import backend.academy.linktracker.bot.properties.ValKeyProperty;
import io.valkey.springframework.data.valkey.cache.ValkeyCacheConfiguration;
import io.valkey.springframework.data.valkey.cache.ValkeyCacheManager;
import io.valkey.springframework.data.valkey.connection.ValkeyClusterConfiguration;
import io.valkey.springframework.data.valkey.connection.ValkeyConnectionFactory;
import io.valkey.springframework.data.valkey.connection.ValkeyNode;
import io.valkey.springframework.data.valkey.connection.valkeyglide.ValkeyGlideClientConfiguration;
import io.valkey.springframework.data.valkey.connection.valkeyglide.ValkeyGlideConnectionFactory;
import io.valkey.springframework.data.valkey.serializer.GenericJackson2JsonValkeySerializer;
import io.valkey.springframework.data.valkey.serializer.ValkeySerializationContext;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ValKeyConfig {

    @Bean
    @ConditionalOnMissingBean(ValkeyConnectionFactory.class)
    public ValkeyConnectionFactory valkeyConnectionFactory(ValKeyProperty valKeyProperty) {
        ValkeyClusterConfiguration clusterConfiguration = new ValkeyClusterConfiguration();

        List<ValkeyNode> nodes = new ArrayList<>();
        for (var port : valKeyProperty.getPorts()) {
            nodes.add(new ValkeyNode(valKeyProperty.getHostName(), port));
        }
        clusterConfiguration.setClusterNodes(nodes);
        var valkeyGlideClientConfiguration = ValkeyGlideClientConfiguration.builder()
                .commandTimeout(Duration.ofMillis(valKeyProperty.getCommandTimeout()))
                .connectionTimeout(Duration.ofMillis(valKeyProperty.getConnectionTimeout()))
                .build();

        ValkeyGlideConnectionFactory factory =
                new ValkeyGlideConnectionFactory(clusterConfiguration, valkeyGlideClientConfiguration);
        factory.afterPropertiesSet();

        return factory;
    }

    @Bean
    public ValkeyCacheManager cacheManager(ValkeyConnectionFactory factory, ValKeyProperty valKeyProperty) {
        ValkeyCacheConfiguration configuration = ValkeyCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(valKeyProperty.getTtl()))
                .disableCachingNullValues()
                .serializeValuesWith(ValkeySerializationContext.SerializationPair.fromSerializer(
                        new GenericJackson2JsonValkeySerializer()));

        return ValkeyCacheManager.builder(factory).cacheDefaults(configuration).build();
    }
}
