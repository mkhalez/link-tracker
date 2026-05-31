package backend.academy.linktracker.bot.ratelimiter;

import com.github.benmanes.caffeine.cache.LoadingCache;
import io.github.bucket4j.Bucket;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RateLimiter {
    private final LoadingCache<Long, Bucket> cache;
    private final static int ONE_REQUEST = 1;

    public boolean hasAccess(long id) {
        return cache.get(id).tryConsume(ONE_REQUEST);
    }
}
