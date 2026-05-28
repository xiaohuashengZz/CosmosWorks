package com.cosmosworks.dto.model;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ModelUpdateDTO {
    @NotNull(message = "模型ID不能为空")
    private Long id;

    private String name;
    private String apiKey;
    private String baseUrl;
    private Integer maxTokens;
    private BigDecimal temperature;
    private Integer status;
}