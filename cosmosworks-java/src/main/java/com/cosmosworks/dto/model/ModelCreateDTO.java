package com.cosmosworks.dto.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ModelCreateDTO {
    @NotBlank(message = "模型名称不能为空")
    private String name;

    @NotBlank(message = "提供商不能为空")
    private String provider;

    @NotBlank(message = "模型标识不能为空")
    private String modelName;

    @NotNull(message = "API密钥不能为空")
    private String apiKey;

    private String baseUrl;
    private Integer maxTokens = 4096;
    private BigDecimal temperature = new BigDecimal("0.7");
    private Integer isDefault = 0;
}