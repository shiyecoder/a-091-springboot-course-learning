package com.onlinelearning.mapper;

import com.onlinelearning.entity.VideoQuiz;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 视频关联测试题Mapper接口
 */
public interface VideoQuizMapper {
    /** 分页查询测试题列表 */
    List<VideoQuiz> findList(@Param("videoId") Long videoId, @Param("question") String question);
    /** 根据视频ID查询测试题（按时间排序） */
    List<VideoQuiz> findByVideoId(@Param("videoId") Long videoId);
    /** 根据ID查询测试题 */
    VideoQuiz findById(@Param("id") Long id);
    /** 新增测试题 */
    int insert(VideoQuiz quiz);
    /** 更新测试题 */
    int update(VideoQuiz quiz);
    /** 删除测试题 */
    int deleteById(@Param("id") Long id);
    /** 统计各题正确率 */
    List<Map<String, Object>> getQuizStats(@Param("videoId") Long videoId);
}
