package com.bidding.user.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bidding.common.constant.SystemConstants;
import com.bidding.common.exception.BusinessException;
import com.bidding.user.entity.SysUser;
import com.bidding.user.mapper.SysUserMapper;
import com.bidding.user.service.SysUserService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final StringRedisTemplate redisTemplate;

    @Value("${jwt.secret: bidding-system-secret-key-for-jwt-token-generation}")
    private String jwtSecret;

    @Value("${jwt.expiration: 7200}")
    private Long jwtExpiration;

    @Override
    public SysUser getByUsername(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        return getOne(wrapper);
    }

    @Override
    public String login(String username, String password) {
        // 检查登录失败次数
        String failCountKey = SystemConstants.RedisKey.LOGIN_FAIL_COUNT + username;
        String failCountStr = redisTemplate.opsForValue().get(failCountKey);
        if (failCountStr != null && Integer.parseInt(failCountStr) >= 5) {
            throw new BusinessException(400, "登录失败次数过多，请稍后重试");
        }

        // 查询用户
        SysUser user = getByUsername(username);
        if (user == null) {
            incrementLoginFailCount(username);
            throw new BusinessException(400, "用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(400, "用户已被禁用");
        }

        // 验证密码
        if (!BCrypt.checkpw(password, user.getPassword())) {
            incrementLoginFailCount(username);
            throw new BusinessException(400, "用户名或密码错误");
        }

        // 清除登录失败计数
        redisTemplate.delete(failCountKey);

        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        updateById(user);

        // 生成 JWT Token
        String token = generateToken(user);

        // 将 Token 存入 Redis
        String tokenKey = SystemConstants.RedisKey.USER_TOKEN + user.getUserId();
        redisTemplate.opsForValue().set(tokenKey, token, jwtExpiration, TimeUnit.SECONDS);

        log.info("用户登录成功：{}", username);
        return token;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(SysUser user) {
        // 检查用户名是否存在
        SysUser existUser = getByUsername(user.getUsername());
        if (existUser != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        // 生成盐值并加密密码
        String salt = BCrypt.gensalt(SystemConstants.User.SALT_LENGTH);
        String encodedPassword = BCrypt.hashpw(user.getPassword(), salt);

        user.setSalt(salt);
        user.setPassword(encodedPassword);
        user.setStatus(1);
        
        save(user);
        log.info("用户注册成功：{}", user.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException(400, "用户不存在");
        }

        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new BusinessException(400, "原密码错误");
        }

        // 加密新密码
        String salt = BCrypt.gensalt(SystemConstants.User.SALT_LENGTH);
        String encodedNewPassword = BCrypt.hashpw(newPassword, salt);

        user.setSalt(salt);
        user.setPassword(encodedNewPassword);
        updateById(user);

        // 使其他设备 Token 失效
        String tokenKey = SystemConstants.RedisKey.USER_TOKEN + userId;
        redisTemplate.delete(tokenKey);

        log.info("用户修改密码成功：{}", userId);
    }

    /**
     * 增加登录失败次数
     */
    private void incrementLoginFailCount(String username) {
        String key = SystemConstants.RedisKey.LOGIN_FAIL_COUNT + username;
        redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, 30, TimeUnit.MINUTES);
    }

    /**
     * 生成 JWT Token
     */
    private String generateToken(SysUser user) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        return Jwts.builder()
                .subject(String.valueOf(user.getUserId()))
                .claim("username", user.getUsername())
                .claim("realName", user.getRealName())
                .claim("deptId", user.getDeptId())
                .issuedAt(new java.util.Date())
                .expiration(new java.util.Date(System.currentTimeMillis() + jwtExpiration * 1000))
                .signWith(key)
                .compact();
    }
}
