package com.cosmosworks.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("task_chat")
public class TaskChat {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private Long agentId;
    private String content;
    private String role;
    private LocalDateTime sendTime;
    private Integer orderNum;
}