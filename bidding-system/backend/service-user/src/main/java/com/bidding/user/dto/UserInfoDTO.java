package com.bidding.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 用户信息 DTO（包含角色和权限）
 */
@Data
@Schema(description = "用户详细信息")
public class UserInfoDTO {

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "部门 ID")
    private Long deptId;

    @Schema(description = "部门名称")
    private String deptName;

    @Schema(description = "头像 URL")
    private String avatar;

    @Schema(description = "性别：0-女，1-男")
    private Integer gender;

    @Schema(description = "状态：0-禁用，1-正常")
    private Integer status;

    @Schema(description = "角色列表")
    private List<RoleInfo> roles;

    @Schema(description = "权限标识列表")
    private List<String> perms;

    /**
     * 角色信息
     */
    @Data
    @Schema(description = "角色信息")
    public static class RoleInfo {
        @Schema(description = "角色 ID")
        private Long roleId;
        @Schema(description = "角色编码")
        private String roleCode;
        @Schema(description = "角色名称")
        private String roleName;
    }
}
