package com.cosmosworks.service;

import com.cosmosworks.dto.team.*;
import com.cosmosworks.common.vo.PageResult;

public interface TeamService {
    PageResult<TeamVO> list(Integer pageNum, Integer pageSize, Integer isTemplate);
    TeamVO getById(Long id);
    void create(TeamCreateDTO dto);
    void update(Long id, TeamCreateDTO dto);
    void delete(Long id);
    void addMember(Long teamId, TeamMemberDTO dto);
    void removeMember(Long teamId, Long agentId);
    void addMemberList(Long teamId, java.util.List<TeamMemberDTO> members);
}