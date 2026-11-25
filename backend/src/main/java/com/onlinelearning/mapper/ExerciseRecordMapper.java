package com.onlinelearning.mapper;

import com.onlinelearning.entity.ExerciseRecord;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 练习记录Mapper接口
 */
public interface ExerciseRecordMapper {
    /** 新增练习记录 */
    int insert(ExerciseRecord record);
    /** 查询用户某章节的练习记录 */
    List<ExerciseRecord> findByUserAndChapter(@Param("userId") Long userId, @Param("chapterId") Long chapterId);
    /** 查询用户某道练习题的记录 */
    ExerciseRecord findByUserAndExercise(@Param("userId") Long userId, @Param("exerciseId") Long exerciseId);
    /** 分页查询练习记录 */
    List<ExerciseRecord> findList(@Param("exerciseId") Long exerciseId, @Param("userId") Long userId);
}
