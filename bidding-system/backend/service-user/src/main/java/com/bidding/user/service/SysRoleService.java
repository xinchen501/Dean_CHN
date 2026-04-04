package com.bidding.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bidding.user.entity.SysRole;

import java.util.List;

/**
 * 角色服务接口
 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 根据用户 ID 查询角色列表
     */
    List<SysRole> getRolesByUserId(Long userId);

    /**
     * 根据角色 ID 查询菜单 ID 列表
     */
    List<Long> getMenuIdsByRoleId(Long roleId);

    /**
     * 分配菜单给角色
     */
    void assignMenus(Long roleId, List<Long> menuIds);

    /**
     * 分配角色给用户
     */
    void assignRolesToUser(Long userId, List<Long> roleIds);

    /**
     * 查询所有角色
     */
    List<SysRole> listAllRoles();
}
