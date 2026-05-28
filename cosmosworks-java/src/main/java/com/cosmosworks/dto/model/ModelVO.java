package com.cosmosworks.dto.model;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ModelVO {
    private Long id;
    private String name;
    private String provider;
    private String modelName;
    private String baseUrl;
    private Integer maxTokens;
    private BigDecimal temperature;
    private Integer status;
    private Integer isDefault;
    private LocalDateTime createTime;
}