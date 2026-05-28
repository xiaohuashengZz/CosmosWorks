package com.cosmosworks.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cosmosworks.entity.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    @Select("SELECT * FROM task WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Task> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM task WHERE team_id = #{teamId} ORDER BY create_time DESC")
    List<Task> selectByTeamId(@Param("teamId") Long teamId);
}