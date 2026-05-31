package backend.academy.linktracker.bot.ratelimiter.configuration;

import backend.academy.linktracker.bot.properties.RateLimiterAndCaffeineCacheProperties;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
public class CacheCaffeineConfiguration {
    @Bean
    public LoadingCache<Long, Bucket> cache(RateLimiterAndCaffeineCacheProperties properties) {
        return Caffeine.newBuilder()
            .maximumSize(properties.getMaxCacheSize())
            .expireAfterAccess(properties.getCacheTtlAfterAccessSS(), TimeUnit.SECONDS)
            .build(k -> createNewBucket(properties));
    }

    private Bucket createNewBucket(RateLimiterAndCaffeineCacheProperties properties) {
        var limit =  Bandwidth.builder()
            .capacity(properties.getMaxTimeToRequest())
            .refillIntervally(properties.getMaxTimeToRequest(), Duration.ofSeconds(properties.getRefillTimeSS()))
            .build();

        return Bucket.builder()
            .addLimit(limit)
            .build();
    }
}
