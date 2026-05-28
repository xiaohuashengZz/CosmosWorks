package com.cosmosworks.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cosmosworks.common.constant.StatusConstants;
import com.cosmosworks.common.exception.BusinessException;
import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.dto.task.*;
import com.cosmosworks.entity.*;
import com.cosmosworks.mapper.*;
import com.cosmosworks.service.TaskService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskMapper taskMapper;
    private final TaskChatMapper taskChatMapper;
    private final TeamMapper teamMapper;
    private final AgentMapper agentMapper;
    private final UserMapper userMapper;

    public TaskServiceImpl(TaskMapper taskMapper,
                          TaskChatMapper taskChatMapper,
                          TeamMapper teamMapper,
                          AgentMapper agentMapper,
                          UserMapper userMapper) {
        this.taskMapper = taskMapper;
        this.taskChatMapper = taskChatMapper;
        this.teamMapper = teamMapper;
        this.agentMapper = agentMapper;
        this.userMapper = userMapper;
    }

    @Override
    public PageResult<TaskVO> list(Integer pageNum, Integer pageSize, Integer status) {
        Page<Task> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Task::getStatus, status);
        }
        wrapper.orderByDesc(Task::getCreateTime);
        Page<Task> result = taskMapper.selectPage(page, wrapper);

        List<TaskVO> records = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(result.getTotal(), records, (long) pageNum, (long) pageSize);
    }

    @Override
    public TaskVO getById(Long id) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        return convertToVO(task);
    }

    @Override
    @Transactional
    public TaskVO create(TaskCreateDTO dto) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userMapper.selectByUsername(username);

        Task task = new Task();
        task.setTitle(dto.getTitle());
        task.setContent(dto.getContent());
        task.setTeamId(dto.getTeamId());
        task.setUserId(user.getId());
        task.setStatus(StatusConstants.TASK_PENDING);
        task.setCollaborationMode(dto.getCollaborationMode() != null ? dto.getCollaborationMode() : 1);
        taskMapper.insert(task);

        return convertToVO(task);
    }

    @Override
    public List<TaskChatVO> getChats(Long taskId) {
        List<TaskChat> chats = taskChatMapper.selectByTaskId(taskId);
        return chats.stream().map(this::convertChatToVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void stop(Long id) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        task.setStatus(StatusConstants.TASK_FAILED);
        task.setFinishTime(LocalDateTime.now());
        taskMapper.updateById(task);
    }

    @Override
    @Transactional
    public void updateResult(Long id, String result) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        task.setResult(result);
        task.setStatus(StatusConstants.TASK_COMPLETED);
        task.setFinishTime(LocalDateTime.now());
        taskMapper.updateById(task);
    }

    private TaskVO convertToVO(Task task) {
        TaskVO vo = new TaskVO();
        vo.setId(task.getId());
        vo.setTitle(task.getTitle());
        vo.setContent(task.getContent());
        vo.setTeamId(task.getTeamId());
        vo.setUserId(task.getUserId());
        vo.setStatus(task.getStatus());
        vo.setCollaborationMode(task.getCollaborationMode());
        vo.setResult(task.getResult());
        vo.setCreateTime(task.getCreateTime());
        vo.setUpdateTime(task.getUpdateTime());
        vo.setFinishTime(task.getFinishTime());

        if (task.getTeamId() != null) {
            Team team = teamMapper.selectById(task.getTeamId());
            if (team != null) {
                vo.setTeamName(team.getName());
            }
        }

        if (task.getUserId() != null) {
            User user = userMapper.selectById(task.getUserId());
            if (user != null) {
                vo.setCreatorName(user.getNickname());
            }
        }

        if (task.getStatus() != null) {
            vo.setStatusName(switch (task.getStatus()) {
                case 0 -> "待执行";
                case 1 -> "执行中";
                case 2 -> "已完成";
                case 3 -> "失败";
                default -> "未知";
            });
        }

        if (task.getCollaborationMode() != null) {
            vo.setCollaborationModeName(switch (task.getCollaborationMode()) {
                case 1 -> "串行";
                case 2 -> "并行";
                case 3 -> "自由讨论";
                default -> "未知";
            });
        }

        return vo;
    }

    private TaskChatVO convertChatToVO(TaskChat chat) {
        TaskChatVO vo = new TaskChatVO();
        vo.setId(chat.getId());
        vo.setTaskId(chat.getTaskId());
        vo.setAgentId(chat.getAgentId());
        vo.setContent(chat.getContent());
        vo.setRole(chat.getRole());
        vo.setSendTime(chat.getSendTime());
        vo.setOrderNum(chat.getOrderNum());

        if (chat.getAgentId() != null) {
            Agent agent = agentMapper.selectById(chat.getAgentId());
            if (agent != null) {
                vo.setAgentName(agent.getName());
            }
        }

        return vo;
    }
}