package com.cosmosworks.dto.knowledge;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class KnowledgeVO {
    private Long id;
    private String name;
    private String description;
    private String vectorType;
    private Integer fileCount;
    private Integer status;
    private LocalDateTime createTime;
}