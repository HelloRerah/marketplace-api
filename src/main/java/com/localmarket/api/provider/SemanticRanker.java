package com.localmarket.api.provider;

import java.util.List;
import java.util.Map;

public interface SemanticRanker {

    // Returns a score per listing id: higher means closer in meaning to the query
    Map<Long, Double> rank(String query, List<RankItem> items);
}