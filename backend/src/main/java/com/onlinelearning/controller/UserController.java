package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.User;
import com.onlinelearning.mapper.UserMapper;
import com.onlinelearning.util.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserMapper userMapper;

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    public Result<PageResult<User>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long roleId,
            @RequestParam(required = false) Integer status) {
        // 使用PageHelper进行分页
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userMapper.findList(username, roleId, status);
        PageInfo<User> pageInfo = new PageInfo<>(list);
        // 隐藏密码
        list.forEach(u -> u.setPassword(null));
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userMapper.findById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public Result<User> getCurrentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userMapper.findById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 新增用户
     */
    @PostMapping
    public Result<?> add(@RequestBody User user) {
        // 检查用户名唯一
        if (userMapper.findByUsername(user.getUsername()) != null) {
            return Result.error("用户名已存在");
        }
        // 密码加密
        user.setPassword(Md5Util.encrypt(user.getPassword()));
        userMapper.insert(user);
        return Result.success("新增成功");
    }

    /**
     * 更新用户信息
     */
    @PutMapping
    public Result<?> update(@RequestBody User user) {
        // 如果传了密码则加密
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(Md5Util.encrypt(user.getPassword()));
        } else {
            user.setPassword(null); // 不更新密码
        }
        userMapper.update(user);
        return Result.success("更新成功");
    }

    /**
     * 更新个人信息
     */
    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody User user, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        user.setId(userId);
        // 不允许修改角色
        user.setRoleId(null);
        user.setStatus(null);
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(Md5Util.encrypt(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        userMapper.update(user);
        return Result.success("更新成功");
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");

        // 验证旧密码
        User user = userMapper.findById(userId);
        if (!Md5Util.encrypt(oldPassword).equals(user.getPassword())) {
            return Result.error("旧密码错误");
        }

        // 更新密码
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setPassword(Md5Util.encrypt(newPassword));
        userMapper.update(updateUser);
        return Result.success("密码修改成功");
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        userMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
