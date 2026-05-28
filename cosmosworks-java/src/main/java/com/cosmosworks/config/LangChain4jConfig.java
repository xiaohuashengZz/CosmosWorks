package com.cosmosworks.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LangChain4jConfig {

    @Value("${langchain4j.model.default-provider}")
    private String defaultProvider;

    @Value("${langchain4j.memory.short-term-max-tokens}")
    private int shortTermMaxTokens;

    @Bean
    public ChatLanguageModel chatLanguageModel(
            @Value("${langchain4j.model.default-model}") String modelName,
            @Value("${langchain4j.model.api-key}") String apiKey,
            @Value("${langchain4j.model.base-url:}") String baseUrl,
            @Value("${langchain4j.model.temperature:0.7}") double temperature) {
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .baseUrl(baseUrl)
                .temperature(temperature)
                .build();
    }
}