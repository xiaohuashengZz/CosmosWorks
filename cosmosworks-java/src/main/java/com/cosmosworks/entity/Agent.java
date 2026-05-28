package com.cosmosworks.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("agent")
public class Agent {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String role;
    private String systemPrompt;
    private Long modelId;
    private BigDecimal temperature;
    private String tools;
    private Integer status;
    private Integer memoryType;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}