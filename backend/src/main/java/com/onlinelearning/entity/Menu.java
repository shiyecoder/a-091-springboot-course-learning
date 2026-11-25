package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 菜单实体类
 */
@Data
public class Menu {
    /** 菜单ID */
    private Long id;
    /** 父菜单ID，0表示顶级 */
    private Long parentId;
    /** 菜单名称 */
    private String name;
    /** 路由路径 */
    private String path;
    /** 组件路径 */
    private String component;
    /** 图标 */
    private String icon;
    /** 排序号 */
    private Integer sortOrder;
    /** 类型 1-目录 2-菜单 */
    private Integer type;
    /** 是否可见 0-隐藏 1-显示 */
    private Integer visible;
    /** 状态 0-禁用 1-启用 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    /** 子菜单列表（非数据库字段） */
    private transient List<Menu> children;
}
