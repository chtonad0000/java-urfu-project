package ru.urfu.media.config;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import ru.urfu.media.dto.ArticleResponse;
import ru.urfu.media.dto.PodcastResponse;
import ru.urfu.media.dto.VideoResponse;
import ru.urfu.media.service.ContentService;

@Configuration
@EnableCaching
public class RedisConfig {
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    CacheResolver contentCacheResolver(RedisCacheManager cacheManager) {
        return context -> {
            ContentService<?, ?, ?> service = (ContentService<?, ?, ?>) context.getTarget();
            return List.of(cacheManager.getCache(service.cacheName()));
        };
    }

    @Bean
    RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory, ObjectMapper mapper) {
        return RedisCacheManager.builder(connectionFactory)
                .withInitialCacheConfigurations(Map.of(
                        "articles", cache(mapper, ArticleResponse.class),
                        "videos", cache(mapper, VideoResponse.class),
                        "podcasts", cache(mapper, PodcastResponse.class)))
                .disableCreateOnMissingCache()
                .transactionAware()
                .build();
    }

    private <T> RedisCacheConfiguration cache(ObjectMapper mapper, Class<T> type) {
        var serializer = new Jackson2JsonRedisSerializer<>(mapper, type);
        return RedisCacheConfiguration.defaultCacheConfig()
                .prefixCacheNameWith("media:")
                .serializeValuesWith(SerializationPair.fromSerializer(serializer))
                .entryTtl(Duration.ofMinutes(10))
                .disableCachingNullValues();
    }
}
