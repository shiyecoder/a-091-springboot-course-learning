package com.onlinelearning.mapper;

import com.onlinelearning.entity.LectureNote;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 讲义Mapper接口
 */
public interface LectureNoteMapper {
    /** 分页查询讲义列表 */
    List<LectureNote> findList(@Param("chapterId") Long chapterId, @Param("courseId") Long courseId, @Param("title") String title);
    /** 根据ID查询讲义 */
    LectureNote findById(@Param("id") Long id);
    /** 新增讲义 */
    int insert(LectureNote note);
    /** 更新讲义 */
    int update(LectureNote note);
    /** 删除讲义 */
    int deleteById(@Param("id") Long id);
    /** 增加下载次数 */
    int incrementDownloadCount(@Param("id") Long id);
    /** 根据章节ID查询讲义 */
    List<LectureNote> findByChapterId(@Param("chapterId") Long chapterId);
}
