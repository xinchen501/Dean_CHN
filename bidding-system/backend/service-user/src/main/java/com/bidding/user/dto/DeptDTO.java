package com.bidding.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

/**
 * 部门 DTO
 */
@Data
@Schema(description = "部门信息")
public class DeptDTO {

    @Schema(description = "部门 ID")
    private Long deptId;

    @Schema(description = "父部门 ID")
    private Long parentId;

    @NotBlank(message = "部门名称不能为空")
    @Schema(description = "部门名称")
    private String deptName;

    @Schema(description = "部门编码")
    private String deptCode;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "负责人 ID")
    private Long leaderId;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "状态：0-禁用，1-正常")
    private Integer status;

    @Schema(description = "子部门列表")
    private List<DeptDTO> children;
}
