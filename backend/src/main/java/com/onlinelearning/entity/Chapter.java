package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 章节实体类
 */
@Data
public class Chapter {
    /** 章节ID */
    private Long id;
    /** 课程ID */
    private Long courseId;
    /** 章节标题 */
    private String title;
    /** 排序号 */
    private Integer sortOrder;
    /** 创建时间 */
    private Date createTime;

    /** 课程标题（非数据库字段） */
    private transient String courseTitle;
}
