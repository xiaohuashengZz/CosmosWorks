package com.cosmosworks.service;

import com.cosmosworks.dto.plugin.*;
import com.cosmosworks.common.vo.PageResult;

public interface PluginService {
    PageResult<Plugin> list(Integer pageNum, Integer pageSize, Integer status);
    Plugin getById(Long id);
    void create(PluginCreateDTO dto);
    void update(PluginUpdateDTO dto);
    void delete(Long id);
    void enable(Long id);
    void disable(Long id);
}