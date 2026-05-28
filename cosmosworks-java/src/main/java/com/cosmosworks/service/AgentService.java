package com.cosmosworks.service;

import com.cosmosworks.dto.agent.*;
import com.cosmosworks.common.vo.PageResult;

public interface AgentService {
    PageResult<AgentVO> list(Integer pageNum, Integer pageSize, Integer status, String role);
    AgentVO getById(Long id);
    void create(AgentCreateDTO dto);
    void update(AgentUpdateDTO dto);
    void delete(Long id);
    void changeStatus(Long id, Integer status);
}