package com.onlinelearning.mapper;

import com.onlinelearning.entity.Course;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 课程Mapper接口
 */
public interface CourseMapper {
    /** 分页查询课程列表 */
    List<Course> findList(@Param("title") String title, @Param("categoryId") Long categoryId,
                          @Param("teacherId") Long teacherId, @Param("status") Integer status);
    /** 根据ID查询课程 */
    Course findById(@Param("id") Long id);
    /** 新增课程 */
    int insert(Course course);
    /** 更新课程 */
    int update(Course course);
    /** 删除课程 */
    int deleteById(@Param("id") Long id);
    /** 统计课程总数 */
    int count();
    /** 按分类统计课程数 */
    List<Map<String, Object>> countByCategory();
    /** 增加课程学生数 */
    int incrementStudentCount(@Param("id") Long id);
}
