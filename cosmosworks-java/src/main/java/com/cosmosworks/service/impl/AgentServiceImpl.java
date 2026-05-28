package com.cosmosworks.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosmosworks.common.constant.StatusConstants;
import com.cosmosworks.common.exception.BusinessException;
import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.dto.agent.*;
import com.cosmosworks.entity.Agent;
import com.cosmosworks.entity.ModelConfig;
import com.cosmosworks.mapper.AgentMapper;
import com.cosmosworks.mapper.ModelConfigMapper;
import com.cosmosworks.service.AgentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AgentServiceImpl implements AgentService {

    private final AgentMapper agentMapper;
    private final ModelConfigMapper modelConfigMapper;

    public AgentServiceImpl(AgentMapper agentMapper, ModelConfigMapper modelConfigMapper) {
        this.agentMapper = agentMapper;
        this.modelConfigMapper = modelConfigMapper;
    }

    @Override
    public PageResult<AgentVO> list(Integer pageNum, Integer pageSize, Integer status, String role) {
        Page<Agent> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Agent> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Agent::getStatus, status);
        }
        if (role != null) {
            wrapper.like(Agent::getRole, role);
        }
        Page<Agent> result = agentMapper.selectPage(page, wrapper);

        java.util.List<AgentVO> records = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(java.util.stream.Collectors.toList());

        return PageResult.of(result.getTotal(), records, (long) pageNum, (long) pageSize);
    }

    @Override
    public AgentVO getById(Long id) {
        Agent agent = agentMapper.selectById(id);
        if (agent == null) {
            throw new BusinessException("Agent不存在");
        }
        return convertToVO(agent);
    }

    @Override
    @Transactional
    public void create(AgentCreateDTO dto) {
        Agent agent = new Agent();
        agent.setName(dto.getName());
        agent.setRole(dto.getRole());
        agent.setSystemPrompt(dto.getSystemPrompt());
        agent.setModelId(dto.getModelId());
        agent.setTemperature(dto.getTemperature() != null ? dto.getTemperature() : new BigDecimal("0.7"));
        agent.setTools(dto.getTools());
        agent.setStatus(StatusConstants.ENABLED);
        agent.setMemoryType(StatusConstants.MEMORY_SHORT_TERM);
        agentMapper.insert(agent);
    }

    @Override
    @Transactional
    public void update(AgentUpdateDTO dto) {
        Agent agent = agentMapper.selectById(dto.getId());
        if (agent == null) {
            throw new BusinessException("Agent不存在");
        }

        if (dto.getName() != null) agent.setName(dto.getName());
        if (dto.getRole() != null) agent.setRole(dto.getRole());
        if (dto.getSystemPrompt() != null) agent.setSystemPrompt(dto.getSystemPrompt());
        if (dto.getModelId() != null) agent.setModelId(dto.getModelId());
        if (dto.getTemperature() != null) agent.setTemperature(dto.getTemperature());
        if (dto.getTools() != null) agent.setTools(dto.getTools());
        if (dto.getStatus() != null) agent.setStatus(dto.getStatus());
        if (dto.getMemoryType() != null) agent.setMemoryType(dto.getMemoryType());

        agentMapper.updateById(agent);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        agentMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void changeStatus(Long id, Integer status) {
        Agent agent = agentMapper.selectById(id);
        if (agent == null) {
            throw new BusinessException("Agent不存在");
        }
        agent.setStatus(status);
        agentMapper.updateById(agent);
    }

    private AgentVO convertToVO(Agent agent) {
        AgentVO vo = new AgentVO();
        vo.setId(agent.getId());
        vo.setName(agent.getName());
        vo.setRole(agent.getRole());
        vo.setSystemPrompt(agent.getSystemPrompt());
        vo.setModelId(agent.getModelId());
        vo.setTemperature(agent.getTemperature());
        vo.setTools(agent.getTools());
        vo.setStatus(agent.getStatus());
        vo.setMemoryType(agent.getMemoryType());
        vo.setCreateTime(agent.getCreateTime());
        vo.setUpdateTime(agent.getUpdateTime());

        if (agent.getModelId() != null) {
            ModelConfig modelConfig = modelConfigMapper.selectById(agent.getModelId());
            if (modelConfig != null) {
                vo.setModelName(modelConfig.getName());
            }
        }

        return vo;
    }
}