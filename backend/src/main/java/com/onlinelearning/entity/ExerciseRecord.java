package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 练习记录实体类
 */
@Data
public class ExerciseRecord {
    /** 记录ID */
    private Long id;
    /** 练习题ID */
    private Long exerciseId;
    /** 用户ID */
    private Long userId;
    /** 所选答案 */
    private String selectedAnswer;
    /** 是否正确 0-错误 1-正确 */
    private Integer isCorrect;
    /** 创建时间 */
    private Date createTime;
}
