package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 视频关联测试题实体类（创新点）
 */
@Data
public class VideoQuiz {
    /** 测试题ID */
    private Long id;
    /** 视频ID */
    private Long videoId;
    /** 触发时间点(秒) */
    private Integer triggerTime;
    /** 题目内容 */
    private String question;
    /** 题目类型 1-单选 2-多选 3-判断 */
    private Integer type;
    /** 选项(JSON格式) */
    private String options;
    /** 正确答案 */
    private String answer;
    /** 答案解析 */
    private String explanation;
    /** 创建时间 */
    private Date createTime;

    /** 视频标题（非数据库字段） */
    private transient String videoTitle;
}
