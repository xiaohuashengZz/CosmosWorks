package com.cosmosworks.langchain.agent;

import dev.langchain4j.agent.Agent;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import lombok.Data;

@Data
public class AiAgentWrapper {
    private Long id;
    private String name;
    private String role;
    private Agent agent;
    private ChatLanguageModel model;
    private ChatMemory memory;
    private String systemPrompt;

    public AiAgentWrapper() {
    }

    public AiAgentWrapper(Long id, String name, String role, Agent agent, ChatLanguageModel model, String systemPrompt) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.agent = agent;
        this.model = model;
        this.systemPrompt = systemPrompt;
    }

    public String chat(String userMessage) {
        return agent.chat(userMessage);
    }

    public void addMessage(String message) {
        memory.add(message);
    }

    public void clearMemory() {
        memory.clear();
    }
}