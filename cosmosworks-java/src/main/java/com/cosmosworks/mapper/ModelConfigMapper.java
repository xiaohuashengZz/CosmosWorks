package com.cosmosworks.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cosmosworks.entity.ModelConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ModelConfigMapper extends BaseMapper<ModelConfig> {

    @Select("SELECT * FROM model_config WHERE is_default = 1 AND status = 1 LIMIT 1")
    ModelConfig selectDefault();
}