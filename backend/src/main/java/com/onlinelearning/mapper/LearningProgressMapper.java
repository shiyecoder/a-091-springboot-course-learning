package com.onlinelearning.mapper;

import com.onlinelearning.entity.LearningProgress;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 学习进度Mapper接口
 */
public interface LearningProgressMapper {
    /** 查询学习进度列表 */
    List<LearningProgress> findList(@Param("userId") Long userId, @Param("courseId") Long courseId);
    /** 查询用户某个视频的进度 */
    LearningProgress findByUserAndVideo(@Param("userId") Long userId, @Param("videoId") Long videoId);
    /** 查询用户某课程的学习进度 */
    List<LearningProgress> findByUserAndCourse(@Param("userId") Long userId, @Param("courseId") Long courseId);
    /** 新增学习进度 */
    int insert(LearningProgress progress);
    /** 更新学习进度 */
    int update(LearningProgress progress);
    /** 删除学习进度 */
    int deleteById(@Param("id") Long id);
    /** 最近N天每日学习人数(Dashboard折线图) */
    List<Map<String, Object>> countRecentDays(@Param("days") int days);
    /** 统计活跃用户数(近7天有学习记录) */
    int countActiveUsers();
    /** 按课程聚合用户学习进度(课程级别) */
    List<Map<String, Object>> findCourseProgressByUser(@Param("userId") Long userId);
}
