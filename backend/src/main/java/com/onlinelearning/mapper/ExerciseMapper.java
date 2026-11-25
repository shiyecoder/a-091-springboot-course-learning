package com.onlinelearning.mapper;

import com.onlinelearning.entity.Exercise;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 练习题Mapper接口
 */
public interface ExerciseMapper {
    /** 分页查询练习题列表 */
    List<Exercise> findList(@Param("chapterId") Long chapterId, @Param("courseId") Long courseId, @Param("question") String question);
    /** 根据ID查询练习题 */
    Exercise findById(@Param("id") Long id);
    /** 根据章节ID查询练习题 */
    List<Exercise> findByChapterId(@Param("chapterId") Long chapterId);
    /** 新增练习题 */
    int insert(Exercise exercise);
    /** 更新练习题 */
    int update(Exercise exercise);
    /** 删除练习题 */
    int deleteById(@Param("id") Long id);
}
