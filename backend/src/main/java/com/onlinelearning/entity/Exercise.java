package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 练习题实体类
 */
@Data
public class Exercise {
    /** 练习题ID */
    private Long id;
    /** 章节ID */
    private Long chapterId;
    /** 题型 1-单选 2-多选 3-判断 4-填空 */
    private Integer type;
    /** 题目内容 */
    private String question;
    /** 选项(JSON格式) */
    private String options;
    /** 正确答案 */
    private String answer;
    /** 答案解析 */
    private String explanation;
    /** 排序号 */
    private Integer sortOrder;
    /** 创建时间 */
    private Date createTime;

    /** 章节标题（非数据库字段） */
    private transient String chapterTitle;
}
