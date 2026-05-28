package com.cosmosworks.dto.permission;

import lombok.Data;
import java.util.List;

@Data
public class PermissionAssignDTO {
    private Long roleId;
    private List<Long> permissionIds;
}