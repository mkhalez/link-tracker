package backend.academy.linktracker.bot;

import com.redis.testcontainers.RedisContainer;
import glide.api.GlideClient;
import glide.api.models.configuration.GlideClientConfiguration;
import glide.api.models.configuration.NodeAddress;
import io.github.ss_bhatt.testcontainers.valkey.ValkeyContainer;
import io.valkey.springframework.data.valkey.connection.ValkeyConnectionFactory;
import io.valkey.springframework.data.valkey.connection.ValkeyStandaloneConfiguration;
import io.valkey.springframework.data.valkey.connection.valkeyglide.ValkeyGlideClientConfiguration;
import io.valkey.springframework.data.valkey.connection.valkeyglide.ValkeyGlideConnectionFactory;
import io.valkey.springframework.data.valkey.core.StringValkeyTemplate;
import io.valkey.springframework.data.valkey.serializer.StringValkeySerializer;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    @Bean
    ValkeyContainer valkeyContainer() {
        return new ValkeyContainer(DockerImageName.parse("valkey/valkey:trixie")
                        .asCompatibleSubstituteFor("docker.io/valkey/valkey"))
                .withExposedPorts(6379);
    }

    @Bean
    @Primary
    public ValkeyConnectionFactory valkeyConnectionFactory(ValkeyContainer container) {
        ValkeyStandaloneConfiguration standaloneConfiguration =
                new ValkeyStandaloneConfiguration(container.getHost(), container.getMappedPort(6379));

        ValkeyGlideConnectionFactory factory = new ValkeyGlideConnectionFactory(
                standaloneConfiguration, ValkeyGlideClientConfiguration.defaultConfiguration());
        factory.afterPropertiesSet();

        return factory;
    }

    @Bean
    public StringValkeyTemplate stringValkeyTemplate(ValkeyConnectionFactory factory) {
        StringValkeyTemplate template = new StringValkeyTemplate();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringValkeySerializer());
        template.setValueSerializer(new StringValkeySerializer());
        return template;
    }

    @Bean
    public GlideClient glideClusterClient(ValkeyContainer container) {
        GlideClientConfiguration config = GlideClientConfiguration.builder()
                .address(NodeAddress.builder()
                        .host(container.getHost())
                        .port(container.getMappedPort(6379))
                        .build())
                .build();

        try {
            return GlideClient.createClient(config).get();
        } catch (ExecutionException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("failed to create GlideClient", e);
        } catch (InterruptedException e) {
            throw new IllegalStateException("interrupted while creating GlideClient", e);
        }
    }

    // Uncomment to start PostgreSQLContainer
    // @Bean
    // @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:18-alpine"));
    }

    // Uncomment to start RedisContainer
    // @Bean
    // @ServiceConnection
    RedisContainer redisContainer() {
        return new RedisContainer(DockerImageName.parse("redis:8.2-alpine"));
    }

    static final KafkaContainer KAFKA_CONTAINER =
            new KafkaContainer(DockerImageName.parse("apache/kafka-native:4.1.1"));

    static {
        KAFKA_CONTAINER.start();
    }

    @Bean
    @ServiceConnection
    KafkaContainer kafkaContainer() {
        return KAFKA_CONTAINER;
    }
}
