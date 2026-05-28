package com.cosmosworks.dto.plugin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PluginCreateDTO {
    @NotBlank(message = "插件名称不能为空")
    private String name;

    @NotBlank(message = "插件代码不能为空")
    private String code;

    private String description;

    @NotBlank(message = "插件类名不能为空")
    private String className;

    private String params;
}