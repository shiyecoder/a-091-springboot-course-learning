package com.onlinelearning.mapper;

import com.onlinelearning.entity.ExamRecord;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 考试记录Mapper接口
 */
public interface ExamRecordMapper {
    /** 查询考试记录列表 */
    List<ExamRecord> findList(@Param("examId") Long examId, @Param("userId") Long userId);
    /** 根据ID查询考试记录 */
    ExamRecord findById(@Param("id") Long id);
    /** 查询用户某次考试的记录 */
    ExamRecord findByExamAndUser(@Param("examId") Long examId, @Param("userId") Long userId);
    /** 新增考试记录 */
    int insert(ExamRecord record);
    /** 更新考试记录 */
    int update(ExamRecord record);
    /** 考试成绩分布统计(Dashboard图表) */
    List<java.util.Map<String, Object>> scoreDistribution();
}
