package com.onlinelearning.mapper;

import com.onlinelearning.entity.QuizAnswerLog;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 答题记录Mapper接口
 */
public interface QuizAnswerLogMapper {
    /** 查询用户某个测试题的答题记录 */
    QuizAnswerLog findByQuizAndUser(@Param("quizId") Long quizId, @Param("userId") Long userId);
    /** 新增答题记录 */
    int insert(QuizAnswerLog log);
    /** 更新答题记录 */
    int update(QuizAnswerLog log);
    /** 查询视频下用户的所有答题记录 */
    List<QuizAnswerLog> findByVideoAndUser(@Param("videoId") Long videoId, @Param("userId") Long userId);
    /** 查询测试题的所有答题记录 */
    List<QuizAnswerLog> findByQuizId(@Param("quizId") Long quizId);
    /** 分页查询答题记录 */
    List<QuizAnswerLog> findList(@Param("quizId") Long quizId, @Param("userId") Long userId);
}
