package com.bidding.user.controller;

import com.bidding.common.result.Result;
import com.bidding.user.dto.LoginRequest;
import com.bidding.user.dto.RegisterRequest;
import com.bidding.user.dto.UserInfoDTO;
import com.bidding.user.entity.SysRole;
import com.bidding.user.entity.SysUser;
import com.bidding.user.service.SysRoleService;
import com.bidding.user.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户控制器
 */
@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final SysUserService userService;
    private final SysRoleService roleService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<String> login(@RequestBody @Validated LoginRequest request) {
        String token = userService.login(request.getUsername(), request.getPassword());
        return Result.success(token);
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Validated RegisterRequest request) {
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        userService.register(user);
        return Result.success();
    }

    @Operation(summary = "获取当前用户信息（含角色权限）")
    @GetMapping("/info/{userId}")
    public Result<UserInfoDTO> getUserInfo(@PathVariable Long userId) {
        SysUser user = userService.getById(userId);
        if (user == null) {
            return Result.notFound("用户不存在");
        }

        UserInfoDTO dto = new UserInfoDTO();
        dto.setUserId(user.getUserId());
        dto.setUsername(user.getUsername());
        dto.setRealName(user.getRealName());
        dto.setPhone(user.getPhone());
        dto.setEmail(user.getEmail());
        dto.setDeptId(user.getDeptId());
        dto.setAvatar(user.getAvatar());
        dto.setGender(user.getGender());
        dto.setStatus(user.getStatus());

        // 查询用户角色
        List<SysRole> roles = roleService.getRolesByUserId(userId);
        if (roles != null && !roles.isEmpty()) {
            dto.setRoles(roles.stream().map(role -> {
                UserInfoDTO.RoleInfo roleInfo = new UserInfoDTO.RoleInfo();
                roleInfo.setRoleId(role.getRoleId());
                roleInfo.setRoleCode(role.getRoleCode());
                roleInfo.setRoleName(role.getRoleName());
                return roleInfo;
            }).collect(Collectors.toList()));
        }

        // 隐藏敏感信息
        user.setPassword(null);
        user.setSalt(null);
        return Result.success(dto);
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestParam Long userId,
                                       @RequestParam String oldPassword,
                                       @RequestParam String newPassword) {
        userService.changePassword(userId, oldPassword, newPassword);
        return Result.success();
    }

    @Operation(summary = "分配角色给用户")
    @PostMapping("/assign-roles")
    public Result<Void> assignRoles(@RequestParam Long userId,
                                    @RequestBody List<Long> roleIds) {
        roleService.assignRolesToUser(userId, roleIds);
        return Result.success();
    }
}
