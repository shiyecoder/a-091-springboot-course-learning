package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 考试实体类
 */
@Data
public class Exam {
    /** 考试ID */
    private Long id;
    /** 课程ID */
    private Long courseId;
    /** 考试标题 */
    private String title;
    /** 考试时长(分钟) */
    private Integer duration;
    /** 总分 */
    private Integer totalScore;
    /** 开始时间 */
    private Date startTime;
    /** 结束时间 */
    private Date endTime;
    /** 状态 0-未开始 1-进行中 2-已结束 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;

    /** 课程标题（非数据库字段） */
    private transient String courseTitle;
}
