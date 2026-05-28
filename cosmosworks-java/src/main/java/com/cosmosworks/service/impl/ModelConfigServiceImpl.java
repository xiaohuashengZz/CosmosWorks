package com.cosmosworks.service.impl;

import com.cosmosworks.common.constant.StatusConstants;
import com.cosmosworks.common.exception.BusinessException;
import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.dto.model.*;
import com.cosmosworks.entity.ModelConfig;
import com.cosmosworks.mapper.ModelConfigMapper;
import com.cosmosworks.service.ModelConfigService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ModelConfigServiceImpl implements ModelConfigService {

    private final ModelConfigMapper modelConfigMapper;

    public ModelConfigServiceImpl(ModelConfigMapper modelConfigMapper) {
        this.modelConfigMapper = modelConfigMapper;
    }

    @Override
    public List<ModelVO> list() {
        return modelConfigMapper.selectList(null).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public ModelVO getById(Long id) {
        ModelConfig config = modelConfigMapper.selectById(id);
        if (config == null) {
            throw new BusinessException("模型配置不存在");
        }
        return convertToVO(config);
    }

    @Override
    @Transactional
    public void create(ModelCreateDTO dto) {
        ModelConfig config = new ModelConfig();
        config.setName(dto.getName());
        config.setProvider(dto.getProvider());
        config.setModelName(dto.getModelName());
        config.setApiKey(dto.getApiKey());
        config.setBaseUrl(dto.getBaseUrl());
        config.setMaxTokens(dto.getMaxTokens() != null ? dto.getMaxTokens() : 4096);
        config.setTemperature(dto.getTemperature() != null ? dto.getTemperature() : new BigDecimal("0.7"));
        config.setStatus(StatusConstants.ENABLED);
        config.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : 0);
        modelConfigMapper.insert(config);
    }

    @Override
    @Transactional
    public void update(ModelUpdateDTO dto) {
        ModelConfig config = modelConfigMapper.selectById(dto.getId());
        if (config == null) {
            throw new BusinessException("模型配置不存在");
        }

        if (dto.getName() != null) config.setName(dto.getName());
        if (dto.getApiKey() != null) config.setApiKey(dto.getApiKey());
        if (dto.getBaseUrl() != null) config.setBaseUrl(dto.getBaseUrl());
        if (dto.getMaxTokens() != null) config.setMaxTokens(dto.getMaxTokens());
        if (dto.getTemperature() != null) config.setTemperature(dto.getTemperature());
        if (dto.getStatus() != null) config.setStatus(dto.getStatus());

        modelConfigMapper.updateById(config);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        modelConfigMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void setDefault(Long id) {
        ModelConfig config = modelConfigMapper.selectById(id);
        if (config == null) {
            throw new BusinessException("模型配置不存在");
        }

        com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<ModelConfig> wrapper =
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<ModelConfig>()
                        .eq(ModelConfig::getIsDefault, 1)
                        .set(ModelConfig::getIsDefault, 0);
        modelConfigMapper.update(null, wrapper);

        config.setIsDefault(1);
        modelConfigMapper.updateById(config);
    }

    private ModelVO convertToVO(ModelConfig config) {
        ModelVO vo = new ModelVO();
        vo.setId(config.getId());
        vo.setName(config.getName());
        vo.setProvider(config.getProvider());
        vo.setModelName(config.getModelName());
        vo.setBaseUrl(config.getBaseUrl());
        vo.setMaxTokens(config.getMaxTokens());
        vo.setTemperature(config.getTemperature());
        vo.setStatus(config.getStatus());
        vo.setIsDefault(config.getIsDefault());
        vo.setCreateTime(config.getCreateTime());
        return vo;
    }
}