package com.cosmosworks.service;

import com.cosmosworks.dto.model.*;
import com.cosmosworks.common.vo.PageResult;
import java.util.List;

public interface ModelConfigService {
    List<ModelVO> list();
    ModelVO getById(Long id);
    void create(ModelCreateDTO dto);
    void update(ModelUpdateDTO dto);
    void delete(Long id);
    void setDefault(Long id);
}