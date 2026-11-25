package com.onlinelearning.mapper;

import com.onlinelearning.entity.Danmaku;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 弹幕Mapper接口
 */
public interface DanmakuMapper {
    /** 分页查询弹幕列表（管理端） */
    List<Danmaku> findList(@Param("videoId") Long videoId, @Param("content") String content);
    /** 根据视频ID查询弹幕列表（播放端） */
    List<Danmaku> findByVideoId(@Param("videoId") Long videoId);
    /** 新增弹幕 */
    int insert(Danmaku danmaku);
    /** 删除弹幕 */
    int deleteById(@Param("id") Long id);
    /** 批量删除弹幕 */
    int deleteBatch(@Param("ids") List<Long> ids);
    /** 统计弹幕总数 */
    int count();
    /** 按小时统计弹幕数(Dashboard图表) */
    List<java.util.Map<String, Object>> countByHour();
}
