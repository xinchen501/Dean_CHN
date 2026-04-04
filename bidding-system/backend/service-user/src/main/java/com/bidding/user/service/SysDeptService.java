package com.bidding.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bidding.user.entity.SysDept;

import java.util.List;

/**
 * 部门服务接口
 */
public interface SysDeptService extends IService<SysDept> {

    /**
     * 查询部门树形列表
     */
    List<SysDept> getDeptTree(Long parentId);

    /**
     * 查询所有部门（树形结构）
     */
    List<SysDept> listAllDeptsAsTree();

    /**
     * 根据部门 ID 查询子部门数量
     */
    int countChildrenByParentId(Long parentId);

    /**
     * 检查部门是否有子部门
     */
    boolean hasChildren(Long deptId);
}
