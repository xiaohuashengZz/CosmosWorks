package com.cosmosworks.dto.knowledge;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class KnowledgeSearchDTO {
    @NotBlank(message = "搜索内容不能为空")
    private String query;

    private Integer topK = 5;
}