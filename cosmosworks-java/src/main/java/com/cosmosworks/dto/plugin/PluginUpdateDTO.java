package com.cosmosworks.dto.plugin;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PluginUpdateDTO {
    @NotNull(message = "插件ID不能为空")
    private Long id;

    private String name;
    private String description;
    private String params;
    private Integer status;
}