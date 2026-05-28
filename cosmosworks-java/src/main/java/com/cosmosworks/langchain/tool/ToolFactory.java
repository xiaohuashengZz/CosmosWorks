package com.cosmosworks.langchain.tool;

import dev.langchain4j.agent.Tool;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ToolFactory {

    private static final Map<String, Object> TOOL_REGISTRY = new HashMap<>();

    public static void registerTool(String name, Object tool) {
        TOOL_REGISTRY.put(name, tool);
    }

    public static Object getTool(String name) {
        return TOOL_REGISTRY.get(name);
    }

    public static List<Object> getTools(List<String> toolNames) {
        List<Object> tools = new ArrayList<>();
        if (toolNames != null) {
            for (String name : toolNames) {
                Object tool = TOOL_REGISTRY.get(name);
                if (tool != null) {
                    tools.add(tool);
                }
            }
        }
        return tools;
    }

    public static void clearTools() {
        TOOL_REGISTRY.clear();
    }
}