package com.cosmosworks.dto.team;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TeamMemberDTO {
    @NotNull(message = "Agent ID不能为空")
    private Long agentId;

    private String role;
    private Integer orderNum;
}