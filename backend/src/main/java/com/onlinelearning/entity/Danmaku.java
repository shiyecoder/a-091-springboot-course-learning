package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 弹幕实体类
 */
@Data
public class Danmaku {
    /** 弹幕ID */
    private Long id;
    /** 视频ID */
    private Long videoId;
    /** 用户ID */
    private Long userId;
    /** 弹幕内容 */
    private String content;
    /** 视频时间点(秒) */
    private Double videoTime;
    /** 弹幕颜色 */
    private String color;
    /** 创建时间 */
    private Date createTime;

    // ---- 非数据库字段 ----
    /** 视频标题 */
    private transient String videoTitle;
    /** 用户昵称 */
    private transient String userName;
}
