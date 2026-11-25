package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 视频实体类
 */
@Data
public class Video {
    /** 视频ID */
    private Long id;
    /** 章节ID */
    private Long chapterId;
    /** 视频标题 */
    private String title;
    /** 视频文件路径 */
    private String url;
    /** 视频时长(秒) */
    private Integer duration;
    /** 排序号 */
    private Integer sortOrder;
    /** 创建时间 */
    private Date createTime;

    // ---- 非数据库字段 ----
    /** 课程ID */
    private transient Long courseId;
    /** 章节标题 */
    private transient String chapterTitle;
    /** 课程标题 */
    private transient String courseTitle;
}
