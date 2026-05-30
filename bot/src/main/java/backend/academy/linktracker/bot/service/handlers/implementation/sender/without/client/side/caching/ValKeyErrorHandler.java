package backend.academy.linktracker.bot.service.handlers.implementation.sender.without.client.side.caching;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
@Slf4j
public class ValKeyErrorHandler implements CachingConfigurer {

    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException e, Cache cache, Object key) {
                log.atError()
                        .addKeyValue("event", "Cache GET error for key")
                        .addKeyValue("key", key)
                        .setCause(e)
                        .log();
            }

            @Override
            public void handleCachePutError(RuntimeException e, Cache cache, Object key, Object value) {
                log.atError()
                        .addKeyValue("event", "Cache PUT error for key")
                        .addKeyValue("key", key)
                        .setCause(e)
                        .log();
            }

            @Override
            public void handleCacheEvictError(RuntimeException e, Cache cache, Object key) {
                log.atError()
                        .addKeyValue("event", "Cache EVICT error for key")
                        .addKeyValue("key", key)
                        .setCause(e)
                        .log();
            }

            @Override
            public void handleCacheClearError(RuntimeException e, Cache cache) {
                log.atError()
                        .addKeyValue("event", "Cache CLEAR error")
                        .setCause(e)
                        .log();
            }
        };
    }
}
