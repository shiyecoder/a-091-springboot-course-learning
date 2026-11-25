package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 讲义实体类
 */
@Data
public class LectureNote {
    /** 讲义ID */
    private Long id;
    /** 章节ID */
    private Long chapterId;
    /** 讲义标题 */
    private String title;
    /** 文件路径 */
    private String fileUrl;
    /** 文件类型 */
    private String fileType;
    /** 文件大小(字节) */
    private Long fileSize;
    /** 下载次数 */
    private Integer downloadCount;
    /** 创建时间 */
    private Date createTime;

    /** 章节标题（非数据库字段） */
    private transient String chapterTitle;
}
