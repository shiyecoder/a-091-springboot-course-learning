package com.onlinelearning.entity;

import lombok.Data;
import java.util.Date;

/**
 * 轮播图实体类
 */
@Data
public class Banner {
    /** ID */
    private Long id;
    /** 标题 */
    private String title;
    /** 描述 */
    private String description;
    /** 图片URL */
    private String imageUrl;
    /** 链接地址 */
    private String linkUrl;
    /** 背景色(渐变) */
    private String bgColor;
    /** 排序号(越小越靠前) */
    private Integer sortOrder;
    /** 状态 0-禁用 1-启用 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
}
