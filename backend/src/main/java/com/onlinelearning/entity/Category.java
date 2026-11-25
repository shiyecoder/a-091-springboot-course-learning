package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 课程分类实体类
 */
@Data
public class Category {
    /** 分类ID */
    private Long id;
    /** 分类名称 */
    private String name;
    /** 排序号 */
    private Integer sortOrder;
    /** 状态 0-禁用 1-启用 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
}
