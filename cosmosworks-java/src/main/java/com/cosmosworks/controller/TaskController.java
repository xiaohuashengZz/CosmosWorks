package com.cosmosworks.controller;

import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.common.vo.Result;
import com.cosmosworks.dto.task.*;
import com.cosmosworks.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/task")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/list")
    public Result<PageResult<TaskVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(taskService.list(pageNum, pageSize, status));
    }

    @GetMapping("/{id}")
    public Result<TaskVO> getById(@PathVariable Long id) {
        return Result.success(taskService.getById(id));
    }

    @PostMapping("/create")
    public Result<TaskVO> create(@Valid @RequestBody TaskCreateDTO dto) {
        return Result.success(taskService.create(dto));
    }

    @GetMapping("/{id}/chat")
    public Result<List<TaskChatVO>> getChats(@PathVariable Long id) {
        return Result.success(taskService.getChats(id));
    }

    @PostMapping("/{id}/stop")
    public Result<?> stop(@PathVariable Long id) {
        taskService.stop(id);
        return Result.success("任务已停止");
    }
}