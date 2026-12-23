package ru.urfu.media;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.json.JsonCompareMode.STRICT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
class MediaApiIntegrationTest {
    private static final String VIDEO = """
            {"title":"Studio","url":"https://example.org/studio.mp4","durationSeconds":120}
            """;
    private static final String EPISODE = """
            {"number":1,"title":"Pilot","audioUrl":"https://example.org/1.mp3","durationSeconds":60}
            """;

    private final MockMvc mvc;
    private final ObjectMapper mapper;
    private final CacheManager caches;
    private final JdbcTemplate jdbc;

    @MockitoBean
    private Clock clock;

    @Autowired
    MediaApiIntegrationTest(MockMvc mvc, ObjectMapper mapper, CacheManager caches, JdbcTemplate jdbc) {
        this.mvc = mvc;
        this.mapper = mapper;
        this.caches = caches;
        this.jdbc = jdbc;
    }

    @BeforeEach
    void fixRankingHour() {
        // Keep Redis expiry in the future even if a test crosses the current hour boundary.
        when(clock.instant()).thenReturn(Instant.now().plusSeconds(3600));
    }

    static Stream<Arguments> contentExamples() {
        return Stream.of(
                Arguments.of("articles", """
                        {"title":"Sound","text":"Part one","author":"Editor","publicationDate":"2026-03-16"}
                        """, """
                        {"title":"Mix","text":"Part two","author":"Host","publicationDate":"2026-03-17"}
                        """),
                Arguments.of("videos", VIDEO, """
                        {"title":"Tour","url":"https://example.org/tour.mp4","durationSeconds":240}
                        """),
                Arguments.of("podcasts", """
                        {"title":"Radio","episodes":[
                          {"number":1,"title":"Pilot","audioUrl":"https://example.org/1.mp3","durationSeconds":60},
                          {"number":2,"title":"Voice","audioUrl":"https://example.org/2.mp3","durationSeconds":90}]}
                        """, """
                        {"title":"Radio Live","episodes":[
                          {"number":2,"title":"Voice Live","audioUrl":"https://example.org/live.mp3","durationSeconds":180},
                          {"number":3,"title":"Music","audioUrl":"https://example.org/3.mp3","durationSeconds":240}]}
                        """)
        );
    }

    @ParameterizedTest
    @MethodSource("contentExamples")
    void fullLifecycleWithCacheAndRanking(String resource, String initial, String updated) throws Exception {
        String collection = "/api/" + resource;
        var created = mvc.perform(post(collection).contentType(APPLICATION_JSON).content(initial))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse();
        long id = mapper.readTree(created.getContentAsByteArray()).get("id").asLong();
        String path = collection + "/" + id;
        String original = withId(initial, id);
        String replacement = withId(updated, id);
        var cache = caches.getCache(resource);

        assertThat(created.getHeader("Location")).isEqualTo(path);
        assertThat(mapper.readTree(created.getContentAsByteArray())).isEqualTo(mapper.readTree(original));
        mvc.perform(get(collection)).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) id)));
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(content().json(original, STRICT));
        assertThat(cache.get(id)).isNotNull();
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(content().json(original, STRICT));
        mvc.perform(head(path)).andExpect(status().isOk());
        mvc.perform(get("/api/popular")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].path").value(path))
                .andExpect(jsonPath("$[0].views").value(2));

        mvc.perform(put(path).contentType(APPLICATION_JSON).content(updated))
                .andExpect(status().isOk()).andExpect(content().json(replacement, STRICT));
        assertThat(cache.get(id)).isNull();
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(content().json(replacement, STRICT));

        mvc.perform(delete(path)).andExpect(status().isNoContent()).andExpect(content().string(""));
        assertThat(cache.get(id)).isNull();
        if (resource.equals("podcasts")) {
            assertThat(jdbc.queryForObject("SELECT count(*) FROM episodes WHERE podcast_id = ?", Long.class, id))
                    .isZero();
        }
        mvc.perform(get(path)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.fields").isMap());
        mvc.perform(put(path).contentType(APPLICATION_JSON).content(initial)).andExpect(status().isNotFound());
        mvc.perform(delete(path)).andExpect(status().isNotFound());
        mvc.perform(get("/api/popular")).andExpect(jsonPath("$").isEmpty());
    }

    static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("articles", """
                        {"title":"  ","text":"Text","author":"Editor","publicationDate":"2026-03-16"}
                        """, "title"),
                Arguments.of("articles", """
                        {"title":"Sound","text":"Text","author":"Editor"}
                        """, "publicationDate"),
                Arguments.of("videos", VIDEO.replace("https:", "ftp:"), "url"),
                Arguments.of("videos", VIDEO.replace("120", "0"), "durationSeconds"),
                Arguments.of("podcasts", """
                        {"title":"Radio","episodes":[null]}
                        """, "episodes[0]"),
                Arguments.of("podcasts", """
                        {"title":"Radio","episodes":[%s]}
                        """.formatted(EPISODE.replace("https:", "file:")), "episodes[0].audioUrl"),
                Arguments.of("podcasts", """
                        {"title":"Radio","episodes":[%s,%s]}
                        """.formatted(EPISODE, EPISODE), "episodes")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidRequests")
    void rejectsInvalidContent(String resource, String body, String field) throws Exception {
        mvc.perform(post("/api/" + resource).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.fields", hasKey(field)));
    }

    @Test
    void reportsMalformedJsonAndInvalidIdsInTheSameFormat() throws Exception {
        mvc.perform(post("/api/videos").contentType(APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fields").isMap());
        mvc.perform(get("/api/articles/abc"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fields").isMap());
        mvc.perform(get("/api/articles/0"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.id").isNotEmpty());
    }

    @Test
    void invalidUpdateKeepsTheOriginalVideo() throws Exception {
        String path = mvc.perform(post("/api/videos").contentType(APPLICATION_JSON).content(VIDEO))
                .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
        mvc.perform(put(path).contentType(APPLICATION_JSON).content(VIDEO.replace("120", "-1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.durationSeconds").isNotEmpty());
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$.durationSeconds").value(120));
        mvc.perform(delete(path)).andExpect(status().isNoContent());
    }

    @Test
    void limitsRankingToTenItemsInDescendingOrder() throws Exception {
        List<String> paths = new ArrayList<>();
        for (int views = 1; views <= 11; views++) {
            String path = mvc.perform(post("/api/videos").contentType(APPLICATION_JSON).content(VIDEO))
                    .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
            paths.add(path);
            for (int i = 0; i < views; i++) {
                mvc.perform(get(path)).andExpect(status().isOk());
            }
        }

        mvc.perform(get("/api/popular")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)))
                .andExpect(jsonPath("$[0].path").value(paths.getLast()))
                .andExpect(jsonPath("$[0].views").value(11))
                .andExpect(jsonPath("$[9].views").value(2));
        for (String path : paths) {
            mvc.perform(delete(path)).andExpect(status().isNoContent());
        }
    }

    @Test
    void documentsTypedRequestsAndResponses() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/articles'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/videos/{id}'].get.responses['404']").exists())
                .andExpect(jsonPath("$.components.schemas.PodcastRequest.properties.episodes").exists())
                .andExpect(jsonPath("$.components.schemas.PodcastResponse.properties.id").exists());
    }

    private String withId(String json, long id) throws Exception {
        ObjectNode object = (ObjectNode) mapper.readTree(json);
        return object.put("id", id).toString();
    }
}
