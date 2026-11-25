package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 课程选修记录实体类
 */
@Data
public class CourseEnrollment {
    /** ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 课程ID */
    private Long courseId;
    /** 加入时间 */
    private Date createTime;

    // ---- 非数据库字段 ----
    /** 课程标题 */
    private transient String courseTitle;
    /** 用户昵称 */
    private transient String userName;
}
