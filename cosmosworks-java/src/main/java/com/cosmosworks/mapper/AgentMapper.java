package com.cosmosworks.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cosmosworks.entity.Agent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AgentMapper extends BaseMapper<Agent> {

    @Select("SELECT * FROM agent WHERE status = 1")
    List<Agent> selectActiveAgents();

    @Select("SELECT * FROM agent WHERE model_id = #{modelId} AND status = 1")
    List<Agent> selectByModelId(@Param("modelId") Long modelId);
}