package com.cosmosworks.controller;

import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.common.vo.Result;
import com.cosmosworks.dto.knowledge.*;
import com.cosmosworks.service.KnowledgeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @GetMapping("/list")
    public Result<PageResult<KnowledgeVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(knowledgeService.list(pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<KnowledgeVO> getById(@PathVariable Long id) {
        return Result.success(knowledgeService.getById(id));
    }

    @PostMapping("/create")
    public Result<?> create(@Valid @RequestBody KnowledgeCreateDTO dto) {
        knowledgeService.create(dto);
        return Result.success("创建成功");
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        knowledgeService.delete(id);
        return Result.success("删除成功");
    }

    @PostMapping("/{id}/upload")
    public Result<?> upload(@PathVariable Long id) {
        return Result.success("上传功能开发中");
    }

    @PostMapping("/{id}/deleteDoc")
    public Result<?> deleteDoc(@PathVariable Long id, @RequestParam Long docId) {
        knowledgeService.deleteDocument(id, docId);
        return Result.success("删除成功");
    }

    @PostMapping("/{id}/search")
    public Result<List<String>> search(@PathVariable Long id, @Valid @RequestBody KnowledgeSearchDTO dto) {
        return Result.success(knowledgeService.search(id, dto));
    }
}