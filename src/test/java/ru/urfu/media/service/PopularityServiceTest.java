package ru.urfu.media.service;

import java.time.Clock;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PopularityServiceTest {
    @Test
    void resetsRankingAtTheUtcHourBoundary() {
        var clock = mock(Clock.class);
        var redis = mock(StringRedisTemplate.class);
        ZSetOperations<String, String> scores = mock();
        when(redis.opsForZSet()).thenReturn(scores);
        Instant boundary = Instant.parse("2026-03-16T12:00:00Z");
        when(clock.instant()).thenReturn(boundary.minusSeconds(1), boundary);
        var popularity = new PopularityService(redis, clock);

        popularity.recordView("/api/articles/1");
        popularity.recordView("/api/articles/1");

        String previousKey = "media:views:" + boundary.minusSeconds(3600).getEpochSecond();
        String nextKey = "media:views:" + boundary.getEpochSecond();
        verify(scores).incrementScore(previousKey, "/api/articles/1", 1);
        verify(redis).expireAt(previousKey, boundary);
        verify(scores).incrementScore(nextKey, "/api/articles/1", 1);
        verify(redis).expireAt(nextKey, boundary.plusSeconds(3600));
    }
}
