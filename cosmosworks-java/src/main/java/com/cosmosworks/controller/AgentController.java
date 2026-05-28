package com.cosmosworks.controller;

import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.common.vo.Result;
import com.cosmosworks.dto.agent.*;
import com.cosmosworks.service.AgentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @GetMapping("/list")
    public Result<PageResult<AgentVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String role) {
        return Result.success(agentService.list(pageNum, pageSize, status, role));
    }

    @GetMapping("/{id}")
    public Result<AgentVO> getById(@PathVariable Long id) {
        return Result.success(agentService.getById(id));
    }

    @PostMapping("/create")
    public Result<?> create(@Valid @RequestBody AgentCreateDTO dto) {
        agentService.create(dto);
        return Result.success("创建成功");
    }

    @PostMapping("/update")
    public Result<?> update(@Valid @RequestBody AgentUpdateDTO dto) {
        agentService.update(dto);
        return Result.success("更新成功");
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        agentService.delete(id);
        return Result.success("删除成功");
    }

    @PostMapping("/changeStatus")
    public Result<?> changeStatus(@RequestParam Long id, @RequestParam Integer status) {
        agentService.changeStatus(id, status);
        return Result.success("状态更新成功");
    }
}