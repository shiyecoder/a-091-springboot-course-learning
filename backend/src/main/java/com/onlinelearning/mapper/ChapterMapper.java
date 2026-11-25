package com.onlinelearning.mapper;

import com.onlinelearning.entity.Chapter;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 章节Mapper接口
 */
public interface ChapterMapper {
    /** 分页查询章节列表 */
    List<Chapter> findList(@Param("courseId") Long courseId, @Param("title") String title);
    /** 根据ID查询章节 */
    Chapter findById(@Param("id") Long id);
    /** 根据课程ID查询所有章节 */
    List<Chapter> findByCourseId(@Param("courseId") Long courseId);
    /** 新增章节 */
    int insert(Chapter chapter);
    /** 更新章节 */
    int update(Chapter chapter);
    /** 删除章节 */
    int deleteById(@Param("id") Long id);
}
