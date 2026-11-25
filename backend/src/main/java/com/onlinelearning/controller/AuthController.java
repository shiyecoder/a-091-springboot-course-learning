package com.onlinelearning.controller;

import com.onlinelearning.common.Result;
import com.onlinelearning.entity.User;
import com.onlinelearning.mapper.UserMapper;
import com.onlinelearning.util.JwtUtil;
import com.onlinelearning.util.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器 - 登录注册
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户登录
     * @param params 包含username和password
     * @return Token和用户信息
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        // 参数校验
        if (username == null || password == null) {
            return Result.error("用户名和密码不能为空");
        }

        // 查询用户
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return Result.error("用户名不存在");
        }

        // 验证密码
        if (!Md5Util.encrypt(password).equals(user.getPassword())) {
            return Result.error("密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用，请联系管理员");
        }

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoleId());

        // 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        // 不返回密码
        user.setPassword(null);
        data.put("user", user);

        return Result.success("登录成功", data);
    }

    /**
     * 用户注册
     * @param user 用户信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        // 参数校验
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }

        // 检查用户名是否已存在
        if (userMapper.findByUsername(user.getUsername()) != null) {
            return Result.error("用户名已存在");
        }

        // 密码MD5加密
        user.setPassword(Md5Util.encrypt(user.getPassword()));
        // 默认启用
        user.setStatus(1);
        // 默认学生角色ID为3
        if (user.getRoleId() == null) {
            user.setRoleId(3L);
        }

        userMapper.insert(user);
        return Result.success("注册成功");
    }
}
