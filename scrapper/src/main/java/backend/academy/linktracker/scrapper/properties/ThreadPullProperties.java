package backend.academy.linktracker.scrapper.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.scheduler")
public record ThreadPullProperties(int corePoolSize, int maxPoolSize) {}
