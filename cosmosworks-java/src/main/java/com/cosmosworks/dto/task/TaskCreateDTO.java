package com.cosmosworks.dto.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TaskCreateDTO {
    @NotBlank(message = "任务名称不能为空")
    private String title;

    @NotBlank(message = "任务内容不能为空")
    private String content;

    @NotNull(message = "团队ID不能为空")
    private Long teamId;

    private Integer collaborationMode = 1;
}