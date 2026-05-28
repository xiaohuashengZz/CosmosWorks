package com.cosmosworks.dto.team;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AgentVO {
    private Long id;
    private String name;
    private String role;
    private String systemPrompt;
    private BigDecimal temperature;
    private Integer status;
    private LocalDateTime createTime;
}