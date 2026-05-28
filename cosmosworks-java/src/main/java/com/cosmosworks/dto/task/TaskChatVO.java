package com.cosmosworks.dto.task;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskChatVO {
    private Long id;
    private Long taskId;
    private Long agentId;
    private String agentName;
    private String content;
    private String role;
    private LocalDateTime sendTime;
    private Integer orderNum;
}