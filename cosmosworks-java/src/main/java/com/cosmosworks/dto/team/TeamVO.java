package com.cosmosworks.dto.team;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TeamVO {
    private Long id;
    private String name;
    private String description;
    private Long userId;
    private String creatorName;
    private Integer isTemplate;
    private LocalDateTime createTime;
    private List<AgentVO> members;
}