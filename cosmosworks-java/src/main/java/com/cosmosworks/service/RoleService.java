package com.cosmosworks.service;

import com.cosmosworks.dto.role.*;
import com.cosmosworks.common.vo.PageResult;
import java.util.List;

public interface RoleService {
    PageResult<RoleVO> list(Integer pageNum, Integer pageSize, String code, Integer status);
    RoleVO getById(Long id);
    void create(RoleCreateDTO dto);
    void update(RoleUpdateDTO dto);
    void delete(Long id);
    List<String> getPermissions(Long roleId);
    void assignPermissions(PermissionAssignDTO dto);
}