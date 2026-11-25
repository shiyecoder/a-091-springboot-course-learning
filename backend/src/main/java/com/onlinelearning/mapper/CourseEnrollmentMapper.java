package com.onlinelearning.mapper;

import com.onlinelearning.entity.CourseEnrollment;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 课程选修记录Mapper接口
 */
public interface CourseEnrollmentMapper {
    /** 查询选修记录 */
    List<CourseEnrollment> findList(@Param("userId") Long userId, @Param("courseId") Long courseId);
    /** 查询用户是否已选修某课程 */
    CourseEnrollment findByUserAndCourse(@Param("userId") Long userId, @Param("courseId") Long courseId);
    /** 查询用户所有选修记录 */
    List<CourseEnrollment> findByUserId(@Param("userId") Long userId);
    /** 新增选修记录 */
    int insert(CourseEnrollment enrollment);
    /** 删除选修记录 */
    int deleteById(@Param("id") Long id);
    /** 根据用户和课程删除选修记录 */
    int deleteByUserAndCourse(@Param("userId") Long userId, @Param("courseId") Long courseId);
    /** 课程选课人数TOP N(Dashboard图表) */
    List<java.util.Map<String, Object>> countTopCourses(@Param("limit") int limit);
}
