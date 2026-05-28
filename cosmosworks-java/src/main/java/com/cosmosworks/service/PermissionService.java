package com.cosmosworks.service;

import com.cosmosworks.dto.permission.*;
import com.cosmosworks.common.vo.PageResult;
import java.util.List;

public interface PermissionService {
    List<PermissionVO> getMenuTree();
    List<PermissionVO> getUserMenus();
    PageResult<PermissionVO> list(Integer pageNum, Integer pageSize);
    PermissionVO getById(Long id);
    void create(PermissionCreateDTO dto);
    void update(PermissionUpdateDTO dto);
    void delete(Long id);
    List<PermissionVO> getButtons(Long parentId);
}