package com.onlinelearning.entity;

import lombok.Data;

/**
 * 考试题目实体类
 */
@Data
public class ExamQuestion {
    /** 题目ID */
    private Long id;
    /** 考试ID */
    private Long examId;
    /** 题型 1-单选 2-多选 3-判断 */
    private Integer type;
    /** 题目内容 */
    private String question;
    /** 选项(JSON格式) */
    private String options;
    /** 正确答案 */
    private String answer;
    /** 分值 */
    private Integer score;
    /** 排序号 */
    private Integer sortOrder;
}
