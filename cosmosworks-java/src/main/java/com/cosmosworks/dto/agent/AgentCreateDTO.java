package com.cosmosworks.dto.agent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class AgentCreateDTO {
    @NotBlank(message = "Agent名称不能为空")
    private String name;

    @NotBlank(message = "Agent角色不能为空")
    private String role;

    @NotBlank(message = "系统人设不能为空")
    private String systemPrompt;

    @NotNull(message = "模型ID不能为空")
    private Long modelId;

    private BigDecimal temperature = new BigDecimal("0.7");

    private String tools;
}