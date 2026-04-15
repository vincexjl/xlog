package com.blog.xlog.service;

import com.blog.xlog.dto.LoginRequest;
import com.blog.xlog.dto.LoginResponse;
import com.blog.xlog.dto.RegisterRequest;
import com.blog.xlog.entity.User;
import com.blog.xlog.mapper.UserMapper;
import com.blog.xlog.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户服务层
 * 负责用户相关的业务逻辑处理，包括注册、登录、用户信息管理等功能
 * 
 * @author XLog
 * @since 1.0.0
 */
@Slf4j
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * BCrypt密码加密器
     * 用于密码的加密存储和验证
     */
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户注册
     * 处理用户注册业务逻辑，包括用户名唯一性校验、邮箱唯一性校验、密码加密等
     * 
     * @param request 注册请求参数，包含用户名、密码、邮箱、昵称等信息
     * @return 注册成功后的用户ID
     * @throws RuntimeException 当用户名已存在或邮箱已被注册时抛出异常
     */
    @Transactional(rollbackFor = Exception.class)
    public Long register(RegisterRequest request) {
        log.info("用户注册请求 - 用户名: {}, 邮箱: {}", request.getUsername(), request.getEmail());
        
        // 校验用户名是否已存在
        User existUser = userMapper.findByUsername(request.getUsername());
        if (existUser != null) {
            log.warn("用户注册失败 - 用户名已存在: {}", request.getUsername());
            throw new RuntimeException("用户名已存在");
        }

        // 校验邮箱是否已存在
        if (request.getEmail() != null) {
            User existEmail = userMapper.findByEmail(request.getEmail());
            if (existEmail != null) {
                log.warn("用户注册失败 - 邮箱已被注册: {}", request.getEmail());
                throw new RuntimeException("邮箱已被注册");
            }
        }

        // 构建用户实体
        User user = new User();
        user.setUsername(request.getUsername());
        // 使用BCrypt加密密码
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setRole(0); // 默认为普通用户
        user.setStatus(1); // 默认为正常状态

        // 保存到数据库
        userMapper.insert(user);
        log.info("用户注册成功 - 用户ID: {}, 用户名: {}", user.getId(), user.getUsername());
        
        return user.getId();
    }

    /**
     * 用户登录
     * 处理用户登录业务逻辑，包括用户名验证、密码验证、状态检查、JWT令牌生成等
     * 
     * @param request 登录请求参数，包含用户名和密码
     * @return 登录响应对象，包含JWT令牌和用户信息
     * @throws RuntimeException 当用户名/密码错误或账号被禁用时抛出异常
     */
    public LoginResponse login(LoginRequest request) {
        log.info("用户登录请求 - 用户名: {}", request.getUsername());
        
        // 查询用户
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null) {
            log.warn("用户登录失败 - 用户名不存在: {}", request.getUsername());
            throw new RuntimeException("用户名或密码错误");
        }

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("用户登录失败 - 密码错误: {}", request.getUsername());
            throw new RuntimeException("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            log.warn("用户登录失败 - 账号已被禁用: {}", request.getUsername());
            throw new RuntimeException("账号已被禁用");
        }

        // 生成JWT令牌
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 构建响应对象
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setRole(user.getRole());
        response.setAvatar(user.getAvatar());

        log.info("用户登录成功 - 用户ID: {}, 用户名: {}, 角色: {}", user.getId(), user.getUsername(), user.getRole());
        return response;
    }

    /**
     * 获取用户信息
     */
    public User getUserInfo(Long userId) {
        User user = userMapper.findById(userId);
        if (user != null) {
            user.setPassword(null); // 不返回密码
        }
        return user;
    }

    /**
     * 更新用户信息
     * 更新用户的基本信息，如昵称、邮箱、头像等
     * 
     * @param userId 用户ID
     * @param user 包含要更新信息的用户对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserInfo(Long userId, User user) {
        log.info("更新用户信息请求 - 用户ID: {}", userId);
        
        User existUser = userMapper.findById(userId);
        if (existUser == null) {
            log.warn("更新用户信息失败 - 用户不存在: {}", userId);
            throw new RuntimeException("用户不存在");
        }

        // 更新允许修改的字段
        if (user.getNickname() != null) {
            existUser.setNickname(user.getNickname());
        }
        if (user.getEmail() != null) {
            existUser.setEmail(user.getEmail());
        }
        if (user.getAvatar() != null) {
            existUser.setAvatar(user.getAvatar());
        }

        userMapper.update(existUser);
        log.info("用户信息更新成功 - 用户ID: {}", userId);
    }

    /**
     * 修改密码
     * 验证旧密码后更新为新密码
     * 
     * @param userId 用户ID
     * @param oldPassword 当前密码
     * @param newPassword 新密码
     * @throws RuntimeException 当密码验证失败时抛出异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        log.info("修改密码请求 - 用户ID: {}", userId);
        
        if (oldPassword == null || oldPassword.isEmpty()) {
            throw new RuntimeException("请输入当前密码");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new RuntimeException("新密码至少6位");
        }

        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            log.warn("修改密码失败 - 当前密码错误: {}", userId);
            throw new RuntimeException("当前密码错误");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.update(user);
        log.info("用户密码修改成功 - 用户ID: {}", userId);
    }
}
