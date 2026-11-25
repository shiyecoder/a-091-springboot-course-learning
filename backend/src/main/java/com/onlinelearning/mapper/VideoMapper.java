package com.onlinelearning.mapper;

import com.onlinelearning.entity.Video;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 视频Mapper接口
 */
public interface VideoMapper {
    /** 分页查询视频列表 */
    List<Video> findList(@Param("chapterId") Long chapterId, @Param("courseId") Long courseId, @Param("title") String title);
    /** 根据ID查询视频 */
    Video findById(@Param("id") Long id);
    /** 根据章节ID查询所有视频 */
    List<Video> findByChapterId(@Param("chapterId") Long chapterId);
    /** 新增视频 */
    int insert(Video video);
    /** 更新视频 */
    int update(Video video);
    /** 删除视频 */
    int deleteById(@Param("id") Long id);
    /** 统计视频总数 */
    int count();
    /** 查询所有视频（用于下拉选择） */
    List<Video> findAll();
    /** 按课程统计视频数量(Dashboard图表) */
    List<java.util.Map<String, Object>> countByCourse();
}
