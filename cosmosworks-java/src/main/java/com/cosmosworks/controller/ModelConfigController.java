package com.cosmosworks.controller;

import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.common.vo.Result;
import com.cosmosworks.dto.model.*;
import com.cosmosworks.service.ModelConfigService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/model")
public class ModelConfigController {

    private final ModelConfigService modelConfigService;

    public ModelConfigController(ModelConfigService modelConfigService) {
        this.modelConfigService = modelConfigService;
    }

    @GetMapping("/list")
    public Result<List<ModelVO>> list() {
        return Result.success(modelConfigService.list());
    }

    @GetMapping("/{id}")
    public Result<ModelVO> getById(@PathVariable Long id) {
        return Result.success(modelConfigService.getById(id));
    }

    @PostMapping("/create")
    public Result<?> create(@Valid @RequestBody ModelCreateDTO dto) {
        modelConfigService.create(dto);
        return Result.success("创建成功");
    }

    @PostMapping("/update")
    public Result<?> update(@Valid @RequestBody ModelUpdateDTO dto) {
        modelConfigService.update(dto);
        return Result.success("更新成功");
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        modelConfigService.delete(id);
        return Result.success("删除成功");
    }

    @PostMapping("/setDefault")
    public Result<?> setDefault(@RequestParam Long id) {
        modelConfigService.setDefault(id);
        return Result.success("已设为默认模型");
    }
}