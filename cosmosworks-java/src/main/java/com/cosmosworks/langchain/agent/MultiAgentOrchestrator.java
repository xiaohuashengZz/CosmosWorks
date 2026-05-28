package com.cosmosworks.langchain.agent;

import com.cosmosworks.common.constant.StatusConstants;
import com.cosmosworks.entity.Agent;
import com.cosmosworks.entity.Task;
import com.cosmosworks.entity.TaskChat;
import com.cosmosworks.entity.TeamMember;
import com.cosmosworks.mapper.AgentMapper;
import com.cosmosworks.mapper.TaskChatMapper;
import com.cosmosworks.mapper.TaskMapper;
import com.cosmosworks.mapper.TeamMemberMapper;
import com.cosmosworks.service.TaskService;
import com.cosmosworks.websocket.WebSocketHandler;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class MultiAgentOrchestrator {

    private final AgentFactory agentFactory;
    private final TeamMemberMapper teamMemberMapper;
    private final TaskMapper taskMapper;
    private final TaskChatMapper taskChatMapper;
    private final AgentMapper agentMapper;
    private final TaskService taskService;
    private final WebSocketHandler webSocketHandler;

    private final ExecutorService executor = Executors.newFixedThreadPool(10);

    public MultiAgentOrchestrator(AgentFactory agentFactory,
                                   TeamMemberMapper teamMemberMapper,
                                   TaskMapper taskMapper,
                                   TaskChatMapper taskChatMapper,
                                   AgentMapper agentMapper,
                                   TaskService taskService,
                                   WebSocketHandler webSocketHandler) {
        this.agentFactory = agentFactory;
        this.teamMemberMapper = teamMemberMapper;
        this.taskMapper = taskMapper;
        this.taskChatMapper = taskChatMapper;
        this.agentMapper = agentMapper;
        this.taskService = taskService;
        this.webSocketHandler = webSocketHandler;
    }

    public void executeTask(Task task) {
        task.setStatus(StatusConstants.TASK_RUNNING);
        taskMapper.updateById(task);

        List<TeamMember> members = teamMemberMapper.selectByTeamId(task.getTeamId());
        members.sort(Comparator.comparingInt(m -> m.getOrderNum() != null ? m.getOrderNum() : 0));

        int orderNum = 1;
        String previousResult = task.getContent();

        for (TeamMember member : members) {
            Agent agent = agentMapper.selectById(member.getAgentId());
            if (agent == null || agent.getStatus() != StatusConstants.ENABLED) {
                continue;
            }

            try {
                String input = previousResult;
                if (task.getCollaborationMode() == StatusConstants.COLLABORATION_PARALLEL) {
                    input = task.getContent();
                }

                String response = executeAgent(agent, input);

                TaskChat chat = new TaskChat();
                chat.setTaskId(task.getId());
                chat.setAgentId(agent.getId());
                chat.setContent(response);
                chat.setRole("agent");
                chat.setOrderNum(orderNum++);
                taskChatMapper.insert(chat);

                webSocketHandler.sendMessage(task.getId(), response, agent.getName());

                previousResult = response;

            } catch (Exception e) {
                TaskChat chat = new TaskChat();
                chat.setTaskId(task.getId());
                chat.setAgentId(agent.getId());
                chat.setContent("执行失败: " + e.getMessage());
                chat.setRole("agent");
                chat.setOrderNum(orderNum++);
                taskChatMapper.insert(chat);
            }
        }

        task.setResult(previousResult);
        task.setStatus(StatusConstants.TASK_COMPLETED);
        taskMapper.updateById(task);
    }

    private String executeAgent(Agent agent, String input) {
        ChatLanguageModel model = agentFactory.getModel(agent.getModelId());
        if (model == null) {
            throw new RuntimeException("模型未初始化");
        }

        Agent aiAgent = agentFactory.createAgent(model, agent.getSystemPrompt());
        return aiAgent.chat(input);
    }

    public void executeTaskParallel(Task task) {
        task.setStatus(StatusConstants.TASK_RUNNING);
        taskMapper.updateById(task);

        List<TeamMember> members = teamMemberMapper.selectByTeamId(task.getTeamId());

        List<CompletableFuture<String>> futures = new ArrayList<>();
        for (TeamMember member : members) {
            Agent agent = agentMapper.selectById(member.getAgentId());
            if (agent == null || agent.getStatus() != StatusConstants.ENABLED) {
                continue;
            }

            CompletableFuture<String> future = CompletableFuture.supplyAsync(
                    () -> executeAgent(agent, task.getContent()), executor);
            futures.add(future);
        }

        StringBuilder finalResult = new StringBuilder();
        for (CompletableFuture<String> future : futures) {
            try {
                finalResult.append(future.get()).append("\n\n");
            } catch (Exception e) {
                finalResult.append("执行失败: ").append(e.getMessage()).append("\n\n");
            }
        }

        task.setResult(finalResult.toString());
        task.setStatus(StatusConstants.TASK_COMPLETED);
        taskMapper.updateById(task);
    }
}