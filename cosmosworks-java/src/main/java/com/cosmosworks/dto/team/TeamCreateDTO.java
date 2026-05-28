package com.cosmosworks.dto.team;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class TeamCreateDTO {
    @NotBlank(message = "团队名称不能为空")
    private String name;

    private String description;
    private Integer isTemplate;
    private List<TeamMemberDTO> members;
}