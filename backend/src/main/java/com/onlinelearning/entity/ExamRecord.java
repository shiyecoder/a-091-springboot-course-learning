package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 考试记录实体类
 */
@Data
public class ExamRecord {
    /** 记录ID */
    private Long id;
    /** 考试ID */
    private Long examId;
    /** 用户ID */
    private Long userId;
    /** 得分 */
    private Integer score;
    /** 答案(JSON格式) */
    private String answers;
    /** 开始时间 */
    private Date startTime;
    /** 提交时间 */
    private Date submitTime;
    /** 状态 0-进行中 1-已完成(已批改) 2-待批改(含主观题) */
    private Integer status;
    /** 客观题得分(自动批改) */
    private Integer objectiveScore;
    /** 主观题得分(教师批改) */
    private Integer subjectiveScore;
    /** 教师评语 */
    private String comment;
    /** 创建时间 */
    private Date createTime;

    /** 用户昵称（非数据库字段） */
    private transient String userName;
    /** 考试标题（非数据库字段） */
    private transient String examTitle;
}
