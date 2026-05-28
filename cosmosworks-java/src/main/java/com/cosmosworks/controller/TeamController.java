package com.cosmosworks.controller;

import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.common.vo.Result;
import com.cosmosworks.dto.team.*;
import com.cosmosworks.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/team")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping("/list")
    public Result<PageResult<TeamVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer isTemplate) {
        return Result.success(teamService.list(pageNum, pageSize, isTemplate));
    }

    @GetMapping("/{id}")
    public Result<TeamVO> getById(@PathVariable Long id) {
        return Result.success(teamService.getById(id));
    }

    @PostMapping("/create")
    public Result<?> create(@Valid @RequestBody TeamCreateDTO dto) {
        teamService.create(dto);
        return Result.success("创建成功");
    }

    @PostMapping("/update")
    public Result<?> update(@RequestParam Long id, @Valid @RequestBody TeamCreateDTO dto) {
        teamService.update(id, dto);
        return Result.success("更新成功");
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        teamService.delete(id);
        return Result.success("删除成功");
    }

    @PostMapping("/addMember")
    public Result<?> addMember(@RequestParam Long teamId, @Valid @RequestBody TeamMemberDTO dto) {
        teamService.addMember(teamId, dto);
        return Result.success("成员添加成功");
    }

    @PostMapping("/removeMember")
    public Result<?> removeMember(@RequestParam Long teamId, @RequestParam Long agentId) {
        teamService.removeMember(teamId, agentId);
        return Result.success("成员移除成功");
    }
}