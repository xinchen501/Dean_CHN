package com.bidding.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bidding.user.entity.SysMenu;
import com.bidding.user.mapper.SysMenuMapper;
import com.bidding.user.service.SysMenuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 菜单服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Override
    public List<SysMenu> getMenusByUserId(Long userId) {
        return baseMapper.selectMenusByUserId(userId);
    }

    @Override
    public List<SysMenu> getMenusByRoleId(Long roleId) {
        return baseMapper.selectMenusByRoleId(roleId);
    }

    @Override
    public List<String> getPermsByUserId(Long userId) {
        return baseMapper.selectPermsByUserId(userId);
    }

    @Override
    public List<SysMenu> getMenuTree(Long parentId) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMenu::getParentId, parentId)
               .eq(SysMenu::getStatus, 1)
               .eq(SysMenu::getDeleted, 0)
               .orderByAsc(SysMenu::getSort);
        return list(wrapper);
    }

    @Override
    public List<SysMenu> listAllMenusAsTree() {
        // 查询所有一级菜单
        List<SysMenu> rootMenus = getMenuTree(0L);
        // 递归加载子菜单
        for (SysMenu menu : rootMenus) {
            loadChildren(menu);
        }
        return rootMenus;
    }

    /**
     * 递归加载子菜单
     */
    private void loadChildren(SysMenu parentMenu) {
        List<SysMenu> children = getMenuTree(parentMenu.getMenuId());
        if (children != null && !children.isEmpty()) {
            // 如果需要，可以设置到父对象中（需要实体类支持 children 字段）
            for (SysMenu child : children) {
                loadChildren(child);
            }
        }
    }
}
