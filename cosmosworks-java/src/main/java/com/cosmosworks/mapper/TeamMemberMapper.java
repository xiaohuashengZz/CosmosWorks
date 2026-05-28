package com.cosmosworks.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cosmosworks.entity.TeamMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TeamMemberMapper extends BaseMapper<TeamMember> {

    @Select("SELECT * FROM team_member WHERE team_id = #{teamId} ORDER BY order_num")
    List<TeamMember> selectByTeamId(@Param("teamId") Long teamId);

    @Select("SELECT tm.* FROM team_member tm " +
            "INNER JOIN team t ON tm.team_id = t.id " +
            "WHERE t.user_id = #{userId}")
    List<TeamMember> selectByUserId(@Param("userId") Long userId);
}