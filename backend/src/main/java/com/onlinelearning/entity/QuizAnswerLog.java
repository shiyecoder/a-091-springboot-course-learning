package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 答题记录实体类
 */
@Data
public class QuizAnswerLog {
    /** 记录ID */
    private Long id;
    /** 测试题ID */
    private Long quizId;
    /** 用户ID */
    private Long userId;
    /** 视频ID */
    private Long videoId;
    /** 所选答案 */
    private String selectedAnswer;
    /** 是否正确 0-错误 1-正确 */
    private Integer isCorrect;
    /** 尝试次数 */
    private Integer attemptCount;
    /** 创建时间 */
    private Date createTime;

    /** 用户昵称（非数据库字段） */
    private transient String userName;
    /** 题目内容（非数据库字段） */
    private transient String question;
}
