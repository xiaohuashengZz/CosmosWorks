package com.cosmosworks.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cosmosworks.entity.Team;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TeamMapper extends BaseMapper<Team> {

    @Select("SELECT * FROM team WHERE user_id = #{userId}")
    List<Team> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM team WHERE is_template = 1")
    List<Team> selectTemplates();
}