package com.cosmosworks.dto.task;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TaskVO {
    private Long id;
    private String title;
    private String content;
    private Long teamId;
    private String teamName;
    private Long userId;
    private String creatorName;
    private Integer status;
    private String statusName;
    private Integer collaborationMode;
    private String collaborationModeName;
    private String result;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime finishTime;
    private List<TaskChatVO> chats;
}