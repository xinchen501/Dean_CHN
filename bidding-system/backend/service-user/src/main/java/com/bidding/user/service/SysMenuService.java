package com.bidding.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bidding.user.entity.SysMenu;

import java.util.List;

/**
 * 菜单服务接口
 */
public interface SysMenuService extends IService<SysMenu> {

    /**
     * 根据用户 ID 查询菜单列表
     */
    List<SysMenu> getMenusByUserId(Long userId);

    /**
     * 根据角色 ID 查询菜单列表
     */
    List<SysMenu> getMenusByRoleId(Long roleId);

    /**
     * 查询权限标识列表
     */
    List<String> getPermsByUserId(Long userId);

    /**
     * 查询菜单树形列表
     */
    List<SysMenu> getMenuTree(Long parentId);

    /**
     * 查询所有菜单（树形结构）
     */
    List<SysMenu> listAllMenusAsTree();
}
