package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户实体类
 */
@Data
public class User {
    /** 用户ID */
    private Long id;
    /** 用户名 */
    private String username;
    /** 密码(MD5加密) */
    private String password;
    /** 昵称 */
    private String nickname;
    /** 邮箱 */
    private String email;
    /** 手机号 */
    private String phone;
    /** 头像路径 */
    private String avatar;
    /** 性别 0-未知 1-男 2-女 */
    private Integer gender;
    /** 角色ID */
    private Long roleId;
    /** 状态 0-禁用 1-启用 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    // ---- 非数据库字段，用于页面展示 ----
    /** 角色名称 */
    private transient String roleName;
}
