package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 试题库实体类
 */
@Data
public class QuestionBank {
    private Long id;
    /** 所属课程ID */
    private Long courseId;
    /** 题型 1-单选 2-多选 3-判断 4-填空 5-简答 */
    private Integer type;
    /** 题目内容 */
    private String question;
    /** 选项JSON */
    private String options;
    /** 正确答案 */
    private String answer;
    /** 解析 */
    private String explanation;
    /** 默认分值 */
    private Integer score;
    /** 难度 1-简单 2-中等 3-困难 */
    private Integer difficulty;
    /** 创建时间 */
    private Date createTime;

    // 非数据库字段
    private transient String courseTitle;
}
