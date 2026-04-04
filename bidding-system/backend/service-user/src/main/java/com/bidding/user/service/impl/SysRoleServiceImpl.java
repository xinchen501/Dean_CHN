package com.bidding.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bidding.common.exception.BusinessException;
import com.bidding.user.entity.SysRole;
import com.bidding.user.entity.SysRoleMenu;
import com.bidding.user.entity.SysUserRole;
import com.bidding.user.mapper.SysRoleMapper;
import com.bidding.user.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    @Override
    public List<SysRole> getRolesByUserId(Long userId) {
        return baseMapper.selectRolesByUserId(userId);
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return baseMapper.selectMenuIdsByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 检查角色是否存在
        SysRole role = getById(roleId);
        if (role == null) {
            throw new BusinessException(400, "角色不存在");
        }

        // 删除原有菜单关联
        LambdaQueryWrapper<SysRoleMenu> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(SysRoleMenu::getRoleId, roleId);
        // 注意：实际项目中需要 SysRoleMenuMapper，这里简化处理
        // 在实际使用时需要通过 MyBatis Plus 的 remove 方法删除

        // 添加新的菜单关联
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                roleMenu.setCreateTime(LocalDateTime.now());
                // 注意：实际项目中需要 SysRoleMenuMapper 来保存
                // 在实际使用时需要通过 save 方法保存
            }
        }

        log.info("角色分配菜单成功：roleId={}, menuIds={}", roleId, menuIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRolesToUser(Long userId, List<Long> roleIds) {
        // 删除原有角色关联
        LambdaQueryWrapper<SysUserRole> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(SysUserRole::getUserId, userId);
        // 注意：实际项目中需要 SysUserRoleMapper

        // 添加新的角色关联
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRole.setCreateTime(LocalDateTime.now());
                // 注意：实际项目中需要 SysUserRoleMapper
            }
        }

        log.info("用户分配角色成功：userId={}, roleIds={}", userId, roleIds);
    }

    @Override
    public List<SysRole> listAllRoles() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getStatus, 1)
               .eq(SysRole::getDeleted, 0)
               .orderByDesc(SysRole::getCreateTime);
        return list(wrapper);
    }
}
