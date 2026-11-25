package com.onlinelearning.mapper;

import com.onlinelearning.entity.Exam;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 考试Mapper接口
 */
public interface ExamMapper {
    /** 分页查询考试列表 */
    List<Exam> findList(@Param("courseId") Long courseId, @Param("title") String title, @Param("status") Integer status);
    /** 根据ID查询考试 */
    Exam findById(@Param("id") Long id);
    /** 新增考试 */
    int insert(Exam exam);
    /** 更新考试 */
    int update(Exam exam);
    /** 删除考试 */
    int deleteById(@Param("id") Long id);
    /** 根据课程ID查询考试列表 */
    List<Exam> findByCourseId(@Param("courseId") Long courseId);
}
