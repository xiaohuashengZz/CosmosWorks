package com.cosmosworks.controller;

import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.common.vo.Result;
import com.cosmosworks.dto.plugin.*;
import com.cosmosworks.entity.Plugin;
import com.cosmosworks.service.PluginService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/plugin")
public class PluginController {

    private final PluginService pluginService;

    public PluginController(PluginService pluginService) {
        this.pluginService = pluginService;
    }

    @GetMapping("/list")
    public Result<PageResult<Plugin>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(pluginService.list(pageNum, pageSize, status));
    }

    @GetMapping("/{id}")
    public Result<Plugin> getById(@PathVariable Long id) {
        return Result.success(pluginService.getById(id));
    }

    @PostMapping("/create")
    public Result<?> create(@Valid @RequestBody PluginCreateDTO dto) {
        pluginService.create(dto);
        return Result.success("创建成功");
    }

    @PostMapping("/update")
    public Result<?> update(@Valid @RequestBody PluginUpdateDTO dto) {
        pluginService.update(dto);
        return Result.success("更新成功");
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        pluginService.delete(id);
        return Result.success("删除成功");
    }

    @PostMapping("/{id}/enable")
    public Result<?> enable(@PathVariable Long id) {
        pluginService.enable(id);
        return Result.success("启用成功");
    }

    @PostMapping("/{id}/disable")
    public Result<?> disable(@PathVariable Long id) {
        pluginService.disable(id);
        return Result.success("禁用成功");
    }
}