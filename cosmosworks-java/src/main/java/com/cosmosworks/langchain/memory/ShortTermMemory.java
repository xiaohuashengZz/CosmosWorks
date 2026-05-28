package com.cosmosworks.langchain.memory;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.data.message.ChatMessage;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ShortTermMemory implements ChatMemory {

    private final List<ChatMessage> messages = new ArrayList<>();
    private final int maxTokens;

    public ShortTermMemory(int maxTokens) {
        this.maxTokens = maxTokens;
    }

    public ShortTermMemory() {
        this(2048);
    }

    @Override
    public List<ChatMessage> getMessages() {
        return new ArrayList<>(messages);
    }

    @Override
    public void add(ChatMessage message) {
        messages.add(message);
        while (getTokenCount() > maxTokens && messages.size() > 1) {
            messages.remove(0);
        }
    }

    @Override
    public void clear() {
        messages.clear();
    }

    @Override
    public int getTokenCount() {
        return messages.stream()
                .mapToInt(m -> m.toString().split("\\s+").length)
                .sum();
    }

    public boolean isEmpty() {
        return messages.isEmpty();
    }
}