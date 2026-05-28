package com.cosmosworks.langchain.agent;

import dev.langchain4j.agent.Agent;
import dev.langchain4j.agent.AgentCompiler;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AgentFactory {

    private static final Map<Long, Agent> AGENT_CACHE = new ConcurrentHashMap<>();
    private static final Map<Long, ChatLanguageModel> MODEL_CACHE = new ConcurrentHashMap<>();

    public static Agent createAgent(ChatLanguageModel model, String systemPrompt, Object... tools) {
        AgentCompiler compiler = AiServices.create(AgentCompiler.class, model);
        if (tools.length > 0) {
            return compiler.compile(systemPrompt, tools);
        }
        return compiler.compile(systemPrompt);
    }

    public static void registerAgent(Long agentId, Agent agent) {
        AGENT_CACHE.put(agentId, agent);
    }

    public static Agent getAgent(Long agentId) {
        return AGENT_CACHE.get(agentId);
    }

    public static void removeAgent(Long agentId) {
        AGENT_CACHE.remove(agentId);
    }

    public static void registerModel(Long modelId, ChatLanguageModel model) {
        MODEL_CACHE.put(modelId, model);
    }

    public static ChatLanguageModel getModel(Long modelId) {
        return MODEL_CACHE.get(modelId);
    }

    public static void clearCache() {
        AGENT_CACHE.clear();
        MODEL_CACHE.clear();
    }
}