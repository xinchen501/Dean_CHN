package com.bidding.user.controller;

import com.bidding.common.result.Result;
import com.bidding.user.dto.RoleDTO;
import com.bidding.user.entity.SysRole;
import com.bidding.user.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 */
@Tag(name = "角色管理")
@RestController
@RequestMapping("/api/role")
@RequiredArgsConstructor
public class RoleController {

    private final SysRoleService roleService;

    @Operation(summary = "查询所有角色列表")
    @GetMapping("/list")
    public Result<List<SysRole>> listAllRoles() {
        List<SysRole> roles = roleService.listAllRoles();
        return Result.success(roles);
    }

    @Operation(summary = "根据用户 ID 查询角色列表")
    @GetMapping("/user/{userId}")
    public Result<List<SysRole>> getRolesByUserId(@PathVariable Long userId) {
        List<SysRole> roles = roleService.getRolesByUserId(userId);
        return Result.success(roles);
    }

    @Operation(summary = "根据角色 ID 查询菜单 ID 列表")
    @GetMapping("/menus/{roleId}")
    public Result<List<Long>> getMenuIdsByRoleId(@PathVariable Long roleId) {
        List<Long> menuIds = roleService.getMenuIdsByRoleId(roleId);
        return Result.success(menuIds);
    }

    @Operation(summary = "创建角色")
    @PostMapping
    public Result<Void> createRole(@RequestBody @Validated RoleDTO roleDTO) {
        SysRole role = new SysRole();
        role.setRoleCode(roleDTO.getRoleCode());
        role.setRoleName(roleDTO.getRoleName());
        role.setDescription(roleDTO.getDescription());
        role.setStatus(roleDTO.getStatus() != null ? roleDTO.getStatus() : 1);
        roleService.save(role);

        // 分配菜单
        if (roleDTO.getMenuIds() != null && !roleDTO.getMenuIds().isEmpty()) {
            roleService.assignMenus(role.getRoleId(), roleDTO.getMenuIds());
        }

        return Result.success();
    }

    @Operation(summary = "更新角色")
    @PutMapping
    public Result<Void> updateRole(@RequestBody @Validated RoleDTO roleDTO) {
        SysRole role = roleService.getById(roleDTO.getRoleId());
        if (role == null) {
            return Result.notFound("角色不存在");
        }

        role.setRoleCode(roleDTO.getRoleCode());
        role.setRoleName(roleDTO.getRoleName());
        role.setDescription(roleDTO.getDescription());
        role.setStatus(roleDTO.getStatus());
        roleService.updateById(role);

        // 重新分配菜单
        if (roleDTO.getMenuIds() != null) {
            roleService.assignMenus(role.getRoleId(), roleDTO.getMenuIds());
        }

        return Result.success();
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/{roleId}")
    public Result<Void> deleteRole(@PathVariable Long roleId) {
        roleService.removeById(roleId);
        return Result.success();
    }

    @Operation(summary = "分配菜单给角色")
    @PostMapping("/assign-menus")
    public Result<Void> assignMenus(@RequestParam Long roleId,
                                    @RequestBody List<Long> menuIds) {
        roleService.assignMenus(roleId, menuIds);
        return Result.success();
    }

    @Operation(summary = "分配角色给用户")
    @PostMapping("/assign-roles")
    public Result<Void> assignRolesToUser(@RequestParam Long userId,
                                          @RequestBody List<Long> roleIds) {
        roleService.assignRolesToUser(userId, roleIds);
        return Result.success();
    }
}
