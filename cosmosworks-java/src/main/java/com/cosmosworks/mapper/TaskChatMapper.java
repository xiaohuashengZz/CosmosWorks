package com.cosmosworks.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cosmosworks.entity.TaskChat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TaskChatMapper extends BaseMapper<TaskChat> {

    @Select("SELECT * FROM task_chat WHERE task_id = #{taskId} ORDER BY order_num")
    List<TaskChat> selectByTaskId(@Param("taskId") Long taskId);
}