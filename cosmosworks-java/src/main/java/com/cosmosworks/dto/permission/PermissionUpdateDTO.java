package com.cosmosworks.dto.permission;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PermissionUpdateDTO {
    private Long id;

    @NotBlank(message = "权限名称不能为空")
    private String name;

    private String path;
    private String icon;
    private Integer sortOrder;
    private Integer status;
}