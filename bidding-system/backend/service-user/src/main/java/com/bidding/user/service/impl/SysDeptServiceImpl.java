package com.bidding.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bidding.user.entity.SysDept;
import com.bidding.user.mapper.SysDeptMapper;
import com.bidding.user.service.SysDeptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 部门服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Override
    public List<SysDept> getDeptTree(Long parentId) {
        return baseMapper.selectDeptTree(parentId);
    }

    @Override
    public List<SysDept> listAllDeptsAsTree() {
        // 查询所有一级部门
        List<SysDept> rootDepts = getDeptTree(0L);
        // 递归加载子部门
        for (SysDept dept : rootDepts) {
            loadChildren(dept);
        }
        return rootDepts;
    }

    @Override
    public int countChildrenByParentId(Long parentId) {
        return baseMapper.countChildrenByParentId(parentId);
    }

    @Override
    public boolean hasChildren(Long deptId) {
        return countChildrenByParentId(deptId) > 0;
    }

    /**
     * 递归加载子部门
     */
    private void loadChildren(SysDept parentDept) {
        List<SysDept> children = getDeptTree(parentDept.getDeptId());
        if (children != null && !children.isEmpty()) {
            // 如果需要，可以设置到父对象中（需要实体类支持 children 字段）
            for (SysDept child : children) {
                loadChildren(child);
            }
        }
    }
}
