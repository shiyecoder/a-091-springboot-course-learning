package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 学习进度实体类
 */
@Data
public class LearningProgress {
    /** ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 视频ID */
    private Long videoId;
    /** 课程ID */
    private Long courseId;
    /** 最后观看位置(秒) */
    private Integer lastPosition;
    /** 是否完成 0-未完成 1-已完成 */
    private Integer isCompleted;
    /** 总观看时长(秒) */
    private Integer totalDuration;
    /** 更新时间 */
    private Date updateTime;

    // ---- 非数据库字段 ----
    /** 用户昵称 */
    private transient String userName;
    /** 视频标题 */
    private transient String videoTitle;
    /** 课程标题 */
    private transient String courseTitle;
}
