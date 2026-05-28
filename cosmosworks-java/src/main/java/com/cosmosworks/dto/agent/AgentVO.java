package com.cosmosworks.dto.agent;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AgentVO {
    private Long id;
    private String name;
    private String role;
    private String systemPrompt;
    private Long modelId;
    private String modelName;
    private BigDecimal temperature;
    private String tools;
    private Integer status;
    private Integer memoryType;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}