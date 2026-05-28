package com.cosmosworks.service;

import com.cosmosworks.dto.task.*;
import com.cosmosworks.common.vo.PageResult;
import java.util.List;

public interface TaskService {
    PageResult<TaskVO> list(Integer pageNum, Integer pageSize, Integer status);
    TaskVO getById(Long id);
    TaskVO create(TaskCreateDTO dto);
    List<TaskChatVO> getChats(Long taskId);
    void stop(Long id);
    void updateResult(Long id, String result);
}