package com.onlinelearning.mapper;

import com.onlinelearning.entity.ExamQuestion;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 考试题目Mapper接口
 */
public interface ExamQuestionMapper {
    /** 根据考试ID查询题目列表 */
    List<ExamQuestion> findByExamId(@Param("examId") Long examId);
    /** 根据ID查询题目 */
    ExamQuestion findById(@Param("id") Long id);
    /** 新增题目 */
    int insert(ExamQuestion question);
    /** 更新题目 */
    int update(ExamQuestion question);
    /** 删除题目 */
    int deleteById(@Param("id") Long id);
    /** 根据考试ID删除所有题目 */
    int deleteByExamId(@Param("examId") Long examId);
}
