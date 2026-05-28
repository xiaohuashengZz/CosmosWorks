package com.cosmosworks.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("model_config")
public class ModelConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String provider;
    private String modelName;
    private String apiKey;
    private String baseUrl;
    private Integer maxTokens;
    private BigDecimal temperature;
    private Integer status;
    private Integer isDefault;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}