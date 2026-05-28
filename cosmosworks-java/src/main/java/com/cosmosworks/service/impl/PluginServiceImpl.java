package com.cosmosworks.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosmosworks.common.constant.StatusConstants;
import com.cosmosworks.common.exception.BusinessException;
import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.dto.plugin.*;
import com.cosmosworks.entity.Plugin;
import com.cosmosworks.mapper.PluginMapper;
import com.cosmosworks.service.PluginService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PluginServiceImpl implements PluginService {

    private final PluginMapper pluginMapper;

    public PluginServiceImpl(PluginMapper pluginMapper) {
        this.pluginMapper = pluginMapper;
    }

    @Override
    public PageResult<Plugin> list(Integer pageNum, Integer pageSize, Integer status) {
        Page<Plugin> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Plugin> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Plugin::getStatus, status);
        }
        Page<Plugin> result = pluginMapper.selectPage(page, wrapper);
        return PageResult.of(result.getTotal(), result.getRecords(), (long) pageNum, (long) pageSize);
    }

    @Override
    public Plugin getById(Long id) {
        Plugin plugin = pluginMapper.selectById(id);
        if (plugin == null) {
            throw new BusinessException("插件不存在");
        }
        return plugin;
    }

    @Override
    @Transactional
    public void create(PluginCreateDTO dto) {
        Plugin plugin = new Plugin();
        plugin.setName(dto.getName());
        plugin.setCode(dto.getCode());
        plugin.setDescription(dto.getDescription());
        plugin.setClassName(dto.getClassName());
        plugin.setParams(dto.getParams());
        plugin.setStatus(StatusConstants.ENABLED);
        pluginMapper.insert(plugin);
    }

    @Override
    @Transactional
    public void update(PluginUpdateDTO dto) {
        Plugin plugin = pluginMapper.selectById(dto.getId());
        if (plugin == null) {
            throw new BusinessException("插件不存在");
        }

        if (dto.getName() != null) plugin.setName(dto.getName());
        if (dto.getDescription() != null) plugin.setDescription(dto.getDescription());
        if (dto.getParams() != null) plugin.setParams(dto.getParams());
        if (dto.getStatus() != null) plugin.setStatus(dto.getStatus());

        pluginMapper.updateById(plugin);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        pluginMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void enable(Long id) {
        Plugin plugin = pluginMapper.selectById(id);
        if (plugin == null) {
            throw new BusinessException("插件不存在");
        }
        plugin.setStatus(StatusConstants.ENABLED);
        pluginMapper.updateById(plugin);
    }

    @Override
    @Transactional
    public void disable(Long id) {
        Plugin plugin = pluginMapper.selectById(id);
        if (plugin == null) {
            throw new BusinessException("插件不存在");
        }
        plugin.setStatus(StatusConstants.DISABLED);
        pluginMapper.updateById(plugin);
    }
}