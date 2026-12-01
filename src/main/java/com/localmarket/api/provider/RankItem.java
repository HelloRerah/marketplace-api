package com.localmarket.api.provider;

// One listing sent to the AI service: its id and a sentence describing it
public record RankItem(long id, String text) {
}