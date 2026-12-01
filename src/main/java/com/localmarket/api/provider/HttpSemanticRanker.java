package com.localmarket.api.provider;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

// Talks to the Python AI service over HTTP
@Component
public class HttpSemanticRanker implements SemanticRanker {

    public record Request(String query, List<RankItem> items) {
    }

    public record Score(long id, double score) {
    }

    private final RestClient client;

    public HttpSemanticRanker(@Value("${app.ai.url:http://localhost:8000}") String baseUrl) {
        // Short timeouts: if the AI service is down we want to fall back quickly
                HttpClient http = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(1))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    @Override
    public Map<Long, Double> rank(String query, List<RankItem> items) {
        Score[] scores = client.post()
                .uri("/rank")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new Request(query, items))
                .retrieve()
                .body(Score[].class);

        Map<Long, Double> result = new HashMap<>();
        if (scores != null) {
            for (Score s : scores) {
                result.put(s.id(), s.score());
            }
        }
        return result;
    }
}