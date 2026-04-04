package com.bidding.user.controller;

import com.bidding.common.result.Result;
import com.bidding.user.dto.MenuDTO;
import com.bidding.user.entity.SysMenu;
import com.bidding.user.service.SysMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理控制器
 */
@Tag(name = "菜单管理")
@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {

    private final SysMenuService menuService;

    @Operation(summary = "查询所有菜单（树形结构）")
    @GetMapping("/tree")
    public Result<List<SysMenu>> listAllMenusAsTree() {
        List<SysMenu> menus = menuService.listAllMenusAsTree();
        return Result.success(menus);
    }

    @Operation(summary = "根据用户 ID 查询菜单列表")
    @GetMapping("/user/{userId}")
    public Result<List<SysMenu>> getMenusByUserId(@PathVariable Long userId) {
        List<SysMenu> menus = menuService.getMenusByUserId(userId);
        return Result.success(menus);
    }

    @Operation(summary = "根据角色 ID 查询菜单列表")
    @GetMapping("/role/{roleId}")
    public Result<List<SysMenu>> getMenusByRoleId(@PathVariable Long roleId) {
        List<SysMenu> menus = menuService.getMenusByRoleId(roleId);
        return Result.success(menus);
    }

    @Operation(summary = "查询用户权限标识列表")
    @GetMapping("/perms/user/{userId}")
    public Result<List<String>> getPermsByUserId(@PathVariable Long userId) {
        List<String> perms = menuService.getPermsByUserId(userId);
        return Result.success(perms);
    }

    @Operation(summary = "查询菜单子列表")
    @GetMapping("/children/{parentId}")
    public Result<List<SysMenu>> getMenuChildren(@PathVariable Long parentId) {
        List<SysMenu> menus = menuService.getMenuTree(parentId);
        return Result.success(menus);
    }

    @Operation(summary = "创建菜单")
    @PostMapping
    public Result<Void> createMenu(@RequestBody @Validated MenuDTO menuDTO) {
        SysMenu menu = new SysMenu();
        menu.setParentId(menuDTO.getParentId() != null ? menuDTO.getParentId() : 0L);
        menu.setMenuName(menuDTO.getMenuName());
        menu.setMenuType(menuDTO.getMenuType());
        menu.setPath(menuDTO.getPath());
        menu.setComponent(menuDTO.getComponent());
        menu.setPerms(menuDTO.getPerms());
        menu.setIcon(menuDTO.getIcon());
        menu.setSort(menuDTO.getSort() != null ? menuDTO.getSort() : 0);
        menu.setVisible(menuDTO.getVisible() != null ? menuDTO.getVisible() : 1);
        menu.setStatus(menuDTO.getStatus() != null ? menuDTO.getStatus() : 1);
        menuService.save(menu);
        return Result.success();
    }

    @Operation(summary = "更新菜单")
    @PutMapping
    public Result<Void> updateMenu(@RequestBody @Validated MenuDTO menuDTO) {
        SysMenu menu = menuService.getById(menuDTO.getMenuId());
        if (menu == null) {
            return Result.notFound("菜单不存在");
        }

        menu.setParentId(menuDTO.getParentId());
        menu.setMenuName(menuDTO.getMenuName());
        menu.setMenuType(menuDTO.getMenuType());
        menu.setPath(menuDTO.getPath());
        menu.setComponent(menuDTO.getComponent());
        menu.setPerms(menuDTO.getPerms());
        menu.setIcon(menuDTO.getIcon());
        menu.setSort(menuDTO.getSort());
        menu.setVisible(menuDTO.getVisible());
        menu.setStatus(menuDTO.getStatus());
        menuService.updateById(menu);
        return Result.success();
    }

    @Operation(summary = "删除菜单")
    @DeleteMapping("/{menuId}")
    public Result<Void> deleteMenu(@PathVariable Long menuId) {
        // 检查是否有子菜单
        List<SysMenu> children = menuService.getMenuTree(menuId);
        if (children != null && !children.isEmpty()) {
            return Result.error("该菜单下存在子菜单，无法删除");
        }
        menuService.removeById(menuId);
        return Result.success();
    }
}
