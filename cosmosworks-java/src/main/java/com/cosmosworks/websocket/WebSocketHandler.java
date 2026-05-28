package com.cosmosworks.websocket;

import com.cosmosworks.common.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketHandler extends TextWebSocketHandler {

    private final Map<Long, WebSocketSession> taskSessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String path = session.getUri().getPath();
        String taskIdStr = path.substring(path.lastIndexOf('/') + 1);
        Long taskId = Long.parseLong(taskIdStr);
        taskSessions.put(taskId, session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        taskSessions.remove(getTaskIdFromSession(session));
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        taskSessions.remove(getTaskIdFromSession(session));
        session.close(CloseStatus.SERVER_ERROR);
    }

    public void sendMessage(Long taskId, String content, String agentName) {
        WebSocketSession session = taskSessions.get(taskId);
        if (session != null && session.isOpen()) {
            try {
                Map<String, Object> message = Map.of(
                        "type", "chat",
                        "agentName", agentName,
                        "content", content,
                        "timestamp", System.currentTimeMillis()
                );
                String json = objectMapper.writeValueAsString(message);
                session.sendMessage(new TextMessage(json));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void sendTaskStatus(Long taskId, Integer status, String message) {
        WebSocketSession session = taskSessions.get(taskId);
        if (session != null && session.isOpen()) {
            try {
                Map<String, Object> msg = Map.of(
                        "type", "status",
                        "status", status,
                        "message", message,
                        "timestamp", System.currentTimeMillis()
                );
                String json = objectMapper.writeValueAsString(msg);
                session.sendMessage(new TextMessage(json));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void sendProgress(Long taskId, Integer progress, String message) {
        WebSocketSession session = taskSessions.get(taskId);
        if (session != null && session.isOpen()) {
            try {
                Map<String, Object> msg = Map.of(
                        "type", "progress",
                        "progress", progress,
                        "message", message,
                        "timestamp", System.currentTimeMillis()
                );
                String json = objectMapper.writeValueAsString(msg);
                session.sendMessage(new TextMessage(json));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void closeSession(Long taskId) {
        WebSocketSession session = taskSessions.remove(taskId);
        if (session != null && session.isOpen()) {
            try {
                session.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private Long getTaskIdFromSession(WebSocketSession session) {
        String path = session.getUri().getPath();
        String taskIdStr = path.substring(path.lastIndexOf('/') + 1);
        return Long.parseLong(taskIdStr);
    }

    public boolean hasSession(Long taskId) {
        WebSocketSession session = taskSessions.get(taskId);
        return session != null && session.isOpen();
    }
}