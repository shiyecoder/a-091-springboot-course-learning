package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 课程实体类
 */
@Data
public class Course {
    /** 课程ID */
    private Long id;
    /** 课程标题 */
    private String title;
    /** 课程封面 */
    private String cover;
    /** 课程描述 */
    private String description;
    /** 分类ID */
    private Long categoryId;
    /** 教师ID */
    private Long teacherId;
    /** 状态 0-草稿 1-已发布 2-已下架 */
    private Integer status;
    /** 学习人数 */
    private Integer studentCount;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    // ---- 非数据库字段 ----
    /** 分类名称 */
    private transient String categoryName;
    /** 教师昵称 */
    private transient String teacherName;
}
