package ru.urfu.media.service;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import ru.urfu.media.dto.PopularItem;

@Service
public class PopularityService {
    private final StringRedisTemplate redis;
    private final Clock clock;

    public PopularityService(StringRedisTemplate redis, Clock clock) {
        this.redis = redis;
        this.clock = clock;
    }

    public void recordView(String path) {
        Instant hour = currentHour();
        String key = key(hour);
        redis.opsForZSet().incrementScore(key, path, 1);
        redis.expireAt(key, hour.plus(1, ChronoUnit.HOURS));
    }

    public void remove(String path) {
        redis.opsForZSet().remove(key(currentHour()), path);
    }

    public List<PopularItem> topTen() {
        return redis.opsForZSet().reverseRangeWithScores(key(currentHour()), 0, 9).stream()
                .map(item -> new PopularItem(item.getValue(), item.getScore().longValue()))
                .toList();
    }

    private Instant currentHour() {
        return clock.instant().truncatedTo(ChronoUnit.HOURS);
    }

    private String key(Instant hour) {
        return "media:views:" + hour.getEpochSecond();
    }
}
