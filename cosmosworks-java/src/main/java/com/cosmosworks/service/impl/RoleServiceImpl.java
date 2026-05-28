package com.cosmosworks.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosmosworks.common.constant.StatusConstants;
import com.cosmosworks.common.exception.BusinessException;
import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.dto.permission.PermissionAssignDTO;
import com.cosmosworks.dto.role.RoleCreateDTO;
import com.cosmosworks.dto.role.RoleUpdateDTO;
import com.cosmosworks.dto.role.RoleVO;
import com.cosmosworks.entity.Permission;
import com.cosmosworks.entity.Role;
import com.cosmosworks.entity.RolePermission;
import com.cosmosworks.mapper.PermissionMapper;
import com.cosmosworks.mapper.RoleMapper;
import com.cosmosworks.mapper.RolePermissionMapper;
import com.cosmosworks.service.RoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl implements RoleService {

    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final PermissionMapper permissionMapper;

    public RoleServiceImpl(RoleMapper roleMapper,
                           RolePermissionMapper rolePermissionMapper,
                           PermissionMapper permissionMapper) {
        this.roleMapper = roleMapper;
        this.rolePermissionMapper = rolePermissionMapper;
        this.permissionMapper = permissionMapper;
    }

    @Override
    public PageResult<RoleVO> list(Integer pageNum, Integer pageSize, String code, Integer status) {
        Page<Role> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        if (code != null) {
            wrapper.eq(Role::getCode, code);
        }
        if (status != null) {
            wrapper.eq(Role::getStatus, status);
        }
        Page<Role> result = roleMapper.selectPage(page, wrapper);

        List<RoleVO> records = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(result.getTotal(), records, (long) pageNum, (long) pageSize);
    }

    @Override
    public RoleVO getById(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        RoleVO vo = convertToVO(role);
        vo.setPermissions(getPermissions(id));
        return vo;
    }

    @Override
    @Transactional
    public void create(RoleCreateDTO dto) {
        Role role = new Role();
        role.setCode(dto.getCode());
        role.setName(dto.getName());
        role.setDescription(dto.getDescription());
        role.setStatus(StatusConstants.ENABLED);
        roleMapper.insert(role);
    }

    @Override
    @Transactional
    public void update(RoleUpdateDTO dto) {
        Role role = roleMapper.selectById(dto.getId());
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        if (dto.getName() != null) role.setName(dto.getName());
        if (dto.getDescription() != null) role.setDescription(dto.getDescription());
        if (dto.getStatus() != null) role.setStatus(dto.getStatus());

        roleMapper.updateById(role);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == 1) {
            throw new BusinessException("不能删除超级管理员角色");
        }
        roleMapper.deleteById(id);
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, id));
    }

    @Override
    public List<String> getPermissions(Long roleId) {
        List<Long> permissionIds = rolePermissionMapper.selectPermissionIdsByRoleId(roleId);
        List<String> permissions = new ArrayList<>();
        for (Long permissionId : permissionIds) {
            Permission permission = permissionMapper.selectById(permissionId);
            if (permission != null) {
                permissions.add(permission.getCode());
            }
        }
        return permissions;
    }

    @Override
    @Transactional
    public void assignPermissions(PermissionAssignDTO dto) {
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, dto.getRoleId()));
        for (Long permissionId : dto.getPermissionIds()) {
            RolePermission rp = new RolePermission();
            rp.setRoleId(dto.getRoleId());
            rp.setPermissionId(permissionId);
            rp.setCreateTime(LocalDateTime.now());
            rolePermissionMapper.insert(rp);
        }
    }

    private RoleVO convertToVO(Role role) {
        RoleVO vo = new RoleVO();
        vo.setId(role.getId());
        vo.setCode(role.getCode());
        vo.setName(role.getName());
        vo.setDescription(role.getDescription());
        vo.setStatus(role.getStatus());
        vo.setCreateTime(role.getCreateTime());
        return vo;
    }

    private List<String> getPermissions(Long roleId) {
        List<Long> permissionIds = rolePermissionMapper.selectPermissionIdsByRoleId(roleId);
        List<String> permissions = new ArrayList<>();
        for (Long permissionId : permissionIds) {
            Permission permission = permissionMapper.selectById(permissionId);
            if (permission != null) {
                permissions.add(permission.getCode());
            }
        }
        return permissions;
    }
}