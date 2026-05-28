package com.cosmosworks.dto.permission;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PermissionCreateDTO {
    @NotBlank(message = "权限代码不能为空")
    private String code;

    @NotBlank(message = "权限名称不能为空")
    private String name;

    private Integer type;
    private Long parentId;
    private String path;
    private String icon;
    private Integer sortOrder;
}