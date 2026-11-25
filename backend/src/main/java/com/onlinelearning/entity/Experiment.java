package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 实验资源实体类
 */
@Data
public class Experiment {
    /** 实验ID */
    private Long id;
    /** 章节ID */
    private Long chapterId;
    /** 实验标题 */
    private String title;
    /** 实验描述 */
    private String description;
    /** 文件路径 */
    private String fileUrl;
    /** 创建时间 */
    private Date createTime;

    /** 章节标题（非数据库字段） */
    private transient String chapterTitle;
}
