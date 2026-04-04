package com.bidding.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

/**
 * 角色 DTO
 */
@Data
@Schema(description = "角色信息")
public class RoleDTO {

    @Schema(description = "角色 ID")
    private Long roleId;

    @NotBlank(message = "角色编码不能为空")
    @Schema(description = "角色编码")
    private String roleCode;

    @NotBlank(message = "角色名称不能为空")
    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "角色描述")
    private String description;

    @Schema(description = "状态：0-禁用，1-正常")
    private Integer status;

    @Schema(description = "关联的菜单 ID 列表")
    private List<Long> menuIds;
}
