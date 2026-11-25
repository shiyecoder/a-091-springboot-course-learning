package com.onlinelearning.mapper;

import com.onlinelearning.entity.QuestionBank;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface QuestionBankMapper {
    List<QuestionBank> findList(@Param("courseId") Long courseId, @Param("type") Integer type, @Param("question") String question);
    QuestionBank findById(@Param("id") Long id);
    int insert(QuestionBank qb);
    int batchInsert(@Param("list") List<QuestionBank> list);
    int update(QuestionBank qb);
    int deleteById(@Param("id") Long id);
    /** 按条件随机抽题 */
    List<QuestionBank> randomPick(@Param("courseId") Long courseId, @Param("type") Integer type, @Param("difficulty") Integer difficulty, @Param("count") int count);
}
