package com.cosmosworks.service.impl;

import com.cosmosworks.common.exception.BusinessException;
import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.dto.permission.*;
import com.cosmosworks.entity.Permission;
import com.cosmosworks.mapper.PermissionMapper;
import com.cosmosworks.service.PermissionService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PermissionServiceImpl implements PermissionService {

    private final PermissionMapper permissionMapper;

    public PermissionServiceImpl(PermissionMapper permissionMapper) {
        this.permissionMapper = permissionMapper;
    }

    @Override
    public List<PermissionVO> getMenuTree() {
        List<Permission> rootPermissions = permissionMapper.selectRootPermissions();
        return rootPermissions.stream()
                .map(this::buildTree)
                .collect(Collectors.toList());
    }

    @Override
    public List<PermissionVO> getUserMenus() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return permissionMapper.selectByUserId(null).stream()
                .filter(p -> p.getType() == 1)
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public PageResult<PermissionVO> list(Integer pageNum, Integer pageSize) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Permission> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Permission> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Permission> result =
                permissionMapper.selectPage(page, wrapper);

        List<PermissionVO> records = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(result.getTotal(), records, (long) pageNum, (long) pageSize);
    }

    @Override
    public PermissionVO getById(Long id) {
        Permission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException("权限不存在");
        }
        return convertToVO(permission);
    }

    @Override
    @Transactional
    public void create(PermissionCreateDTO dto) {
        Permission permission = new Permission();
        permission.setCode(dto.getCode());
        permission.setName(dto.getName());
        permission.setType(dto.getType());
        permission.setParentId(dto.getParentId());
        permission.setPath(dto.getPath());
        permission.setIcon(dto.getIcon());
        permission.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        permission.setStatus(1);
        permissionMapper.insert(permission);
    }

    @Override
    @Transactional
    public void update(PermissionUpdateDTO dto) {
        Permission permission = permissionMapper.selectById(dto.getId());
        if (permission == null) {
            throw new BusinessException("权限不存在");
        }

        if (dto.getName() != null) permission.setName(dto.getName());
        if (dto.getPath() != null) permission.setPath(dto.getPath());
        if (dto.getIcon() != null) permission.setIcon(dto.getIcon());
        if (dto.getSortOrder() != null) permission.setSortOrder(dto.getSortOrder());
        if (dto.getStatus() != null) permission.setStatus(dto.getStatus());

        permissionMapper.updateById(permission);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        permissionMapper.deleteById(id);
    }

    @Override
    public List<PermissionVO> getButtons(Long parentId) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Permission> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(Permission::getParentId, parentId);
        wrapper.eq(Permission::getType, 2);

        return permissionMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private PermissionVO buildTree(Permission permission) {
        PermissionVO vo = convertToVO(permission);
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Permission> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(Permission::getParentId, permission.getId());
        wrapper.eq(Permission::getStatus, 1);
        wrapper.orderByAsc(Permission::getSortOrder);

        List<Permission> children = permissionMapper.selectList(wrapper);
        if (!children.isEmpty()) {
            vo.setChildren(children.stream()
                    .map(this::buildTree)
                    .collect(Collectors.toList()));
        }
        return vo;
    }

    private PermissionVO convertToVO(Permission permission) {
        PermissionVO vo = new PermissionVO();
        vo.setId(permission.getId());
        vo.setCode(permission.getCode());
        vo.setName(permission.getName());
        vo.setType(permission.getType());
        vo.setParentId(permission.getParentId());
        vo.setPath(permission.getPath());
        vo.setIcon(permission.getIcon());
        vo.setSortOrder(permission.getSortOrder());
        vo.setStatus(permission.getStatus());
        vo.setCreateTime(permission.getCreateTime());
        return vo;
    }
}