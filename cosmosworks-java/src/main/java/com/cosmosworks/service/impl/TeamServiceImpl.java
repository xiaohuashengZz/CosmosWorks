package com.cosmosworks.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosmosworks.common.exception.BusinessException;
import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.dto.team.*;
import com.cosmosworks.entity.*;
import com.cosmosworks.mapper.*;
import com.cosmosworks.service.TeamService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TeamServiceImpl implements TeamService {

    private final TeamMapper teamMapper;
    private final TeamMemberMapper teamMemberMapper;
    private final AgentMapper agentMapper;
    private final UserMapper userMapper;

    public TeamServiceImpl(TeamMapper teamMapper,
                          TeamMemberMapper teamMemberMapper,
                          AgentMapper agentMapper,
                          UserMapper userMapper) {
        this.teamMapper = teamMapper;
        this.teamMemberMapper = teamMemberMapper;
        this.agentMapper = agentMapper;
        this.userMapper = userMapper;
    }

    @Override
    public PageResult<TeamVO> list(Integer pageNum, Integer pageSize, Integer isTemplate) {
        Page<Team> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Team> wrapper = new LambdaQueryWrapper<>();
        if (isTemplate != null) {
            wrapper.eq(Team::getIsTemplate, isTemplate);
        }
        Page<Team> result = teamMapper.selectPage(page, wrapper);

        List<TeamVO> records = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(result.getTotal(), records, (long) pageNum, (long) pageSize);
    }

    @Override
    public TeamVO getById(Long id) {
        Team team = teamMapper.selectById(id);
        if (team == null) {
            throw new BusinessException("团队不存在");
        }
        return convertToVO(team);
    }

    @Override
    @Transactional
    public void create(TeamCreateDTO dto) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userMapper.selectByUsername(username);

        Team team = new Team();
        team.setName(dto.getName());
        team.setDescription(dto.getDescription());
        team.setUserId(user.getId());
        team.setIsTemplate(dto.getIsTemplate() != null ? dto.getIsTemplate() : 0);
        teamMapper.insert(team);

        if (dto.getMembers() != null && !dto.getMembers().isEmpty()) {
            for (TeamMemberDTO memberDTO : dto.getMembers()) {
                TeamMember member = new TeamMember();
                member.setTeamId(team.getId());
                member.setAgentId(memberDTO.getAgentId());
                member.setRole(memberDTO.getRole());
                member.setOrderNum(memberDTO.getOrderNum());
                teamMemberMapper.insert(member);
            }
        }
    }

    @Override
    @Transactional
    public void update(Long id, TeamCreateDTO dto) {
        Team team = teamMapper.selectById(id);
        if (team == null) {
            throw new BusinessException("团队不存在");
        }

        if (dto.getName() != null) team.setName(dto.getName());
        if (dto.getDescription() != null) team.setDescription(dto.getDescription());
        if (dto.getIsTemplate() != null) team.setIsTemplate(dto.getIsTemplate());

        teamMapper.updateById(team);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        teamMapper.deleteById(id);
        teamMemberMapper.delete(new LambdaQueryWrapper<TeamMember>().eq(TeamMember::getTeamId, id));
    }

    @Override
    @Transactional
    public void addMember(Long teamId, TeamMemberDTO dto) {
        Team team = teamMapper.selectById(teamId);
        if (team == null) {
            throw new BusinessException("团队不存在");
        }

        TeamMember member = new TeamMember();
        member.setTeamId(teamId);
        member.setAgentId(dto.getAgentId());
        member.setRole(dto.getRole());
        member.setOrderNum(dto.getOrderNum());
        teamMemberMapper.insert(member);
    }

    @Override
    @Transactional
    public void removeMember(Long teamId, Long agentId) {
        teamMemberMapper.delete(new LambdaQueryWrapper<TeamMember>()
                .eq(TeamMember::getTeamId, teamId)
                .eq(TeamMember::getAgentId, agentId));
    }

    @Override
    @Transactional
    public void addMemberList(Long teamId, List<TeamMemberDTO> members) {
        for (TeamMemberDTO dto : members) {
            addMember(teamId, dto);
        }
    }

    private TeamVO convertToVO(Team team) {
        TeamVO vo = new TeamVO();
        vo.setId(team.getId());
        vo.setName(team.getName());
        vo.setDescription(team.getDescription());
        vo.setUserId(team.getUserId());
        vo.setIsTemplate(team.getIsTemplate());
        vo.setCreateTime(team.getCreateTime());

        if (team.getUserId() != null) {
            User user = userMapper.selectById(team.getUserId());
            if (user != null) {
                vo.setCreatorName(user.getNickname());
            }
        }

        List<TeamMember> members = teamMemberMapper.selectByTeamId(team.getId());
        List<AgentVO> agentVOList = members.stream().map(m -> {
            Agent agent = agentMapper.selectById(m.getAgentId());
            AgentVO agentVO = new AgentVO();
            if (agent != null) {
                agentVO.setId(agent.getId());
                agentVO.setName(agent.getName());
                agentVO.setRole(agent.getRole());
                agentVO.setSystemPrompt(agent.getSystemPrompt());
                agentVO.setTemperature(agent.getTemperature());
                agentVO.setStatus(agent.getStatus());
                agentVO.setCreateTime(agent.getCreateTime());
            }
            return agentVO;
        }).collect(Collectors.toList());
        vo.setMembers(agentVOList);

        return vo;
    }
}