package com.bidding.user.controller;

import com.bidding.common.result.Result;
import com.bidding.user.dto.DeptDTO;
import com.bidding.user.entity.SysDept;
import com.bidding.user.service.SysDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门管理控制器
 */
@Tag(name = "部门管理")
@RestController
@RequestMapping("/api/dept")
@RequiredArgsConstructor
public class DeptController {

    private final SysDeptService deptService;

    @Operation(summary = "查询所有部门（树形结构）")
    @GetMapping("/tree")
    public Result<List<SysDept>> listAllDeptsAsTree() {
        List<SysDept> depts = deptService.listAllDeptsAsTree();
        return Result.success(depts);
    }

    @Operation(summary = "查询部门子列表")
    @GetMapping("/children/{parentId}")
    public Result<List<SysDept>> getDeptChildren(@PathVariable Long parentId) {
        List<SysDept> depts = deptService.getDeptTree(parentId);
        return Result.success(depts);
    }

    @Operation(summary = "创建部门")
    @PostMapping
    public Result<Void> createDept(@RequestBody @Validated DeptDTO deptDTO) {
        SysDept dept = new SysDept();
        dept.setParentId(deptDTO.getParentId() != null ? deptDTO.getParentId() : 0L);
        dept.setDeptName(deptDTO.getDeptName());
        dept.setDeptCode(deptDTO.getDeptCode());
        dept.setSort(deptDTO.getSort() != null ? deptDTO.getSort() : 0);
        dept.setLeaderId(deptDTO.getLeaderId());
        dept.setPhone(deptDTO.getPhone());
        dept.setStatus(deptDTO.getStatus() != null ? deptDTO.getStatus() : 1);
        deptService.save(dept);
        return Result.success();
    }

    @Operation(summary = "更新部门")
    @PutMapping
    public Result<Void> updateDept(@RequestBody @Validated DeptDTO deptDTO) {
        SysDept dept = deptService.getById(deptDTO.getDeptId());
        if (dept == null) {
            return Result.notFound("部门不存在");
        }

        dept.setDeptName(deptDTO.getDeptName());
        dept.setDeptCode(deptDTO.getDeptCode());
        dept.setSort(deptDTO.getSort());
        dept.setLeaderId(deptDTO.getLeaderId());
        dept.setPhone(deptDTO.getPhone());
        dept.setStatus(deptDTO.getStatus());
        deptService.updateById(dept);
        return Result.success();
    }

    @Operation(summary = "删除部门")
    @DeleteMapping("/{deptId}")
    public Result<Void> deleteDept(@PathVariable Long deptId) {
        // 检查是否有子部门
        if (deptService.hasChildren(deptId)) {
            return Result.error("该部门下存在子部门，无法删除");
        }
        deptService.removeById(deptId);
        return Result.success();
    }
}
