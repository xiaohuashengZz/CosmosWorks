package com.cosmosworks.dto.agent;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class AgentUpdateDTO {
    @NotNull(message = "Agent ID不能为空")
    private Long id;

    private String name;
    private String role;
    private String systemPrompt;
    private Long modelId;
    private BigDecimal temperature;
    private String tools;
    private Integer status;
    private Integer memoryType;
}