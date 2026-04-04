package com.bidding.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bidding.user.entity.SysDept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 部门 Mapper 接口
 */
@Mapper
public interface SysDeptMapper extends BaseMapper<SysDept> {

    /**
     * 查询部门树形列表
     */
    List<SysDept> selectDeptTree(@Param("parentId") Long parentId);

    /**
     * 根据部门 ID 查询子部门数量
     */
    int countChildrenByParentId(@Param("parentId") Long parentId);
}
