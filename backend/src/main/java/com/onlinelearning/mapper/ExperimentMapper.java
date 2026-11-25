package com.onlinelearning.mapper;

import com.onlinelearning.entity.Experiment;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 实验资源Mapper接口
 */
public interface ExperimentMapper {
    /** 分页查询实验资源列表 */
    List<Experiment> findList(@Param("chapterId") Long chapterId, @Param("courseId") Long courseId, @Param("title") String title);
    /** 根据ID查询实验资源 */
    Experiment findById(@Param("id") Long id);
    /** 新增实验资源 */
    int insert(Experiment experiment);
    /** 更新实验资源 */
    int update(Experiment experiment);
    /** 删除实验资源 */
    int deleteById(@Param("id") Long id);
    /** 根据章节ID查询实验资源 */
    List<Experiment> findByChapterId(@Param("chapterId") Long chapterId);
}
