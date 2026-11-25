package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.VideoQuiz;
import com.onlinelearning.entity.QuizAnswerLog;
import com.onlinelearning.mapper.VideoQuizMapper;
import com.onlinelearning.mapper.QuizAnswerLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 视频内嵌测试题控制器 - 创新功能
 * 在视频特定时间点弹出测试题
 */
@RestController
@RequestMapping("/api/videoQuiz")
public class VideoQuizController {

    @Autowired
    private VideoQuizMapper videoQuizMapper;

    @Autowired
    private QuizAnswerLogMapper quizAnswerLogMapper;

    /** 分页查询测试题列表(管理端) */
    @GetMapping("/list")
    public Result<PageResult<VideoQuiz>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long videoId,
            @RequestParam(required = false) String question) {
        PageHelper.startPage(pageNum, pageSize);
        List<VideoQuiz> list = videoQuizMapper.findList(videoId, question);
        PageInfo<VideoQuiz> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 根据视频ID获取所有测试题(播放端) */
    @GetMapping("/video/{videoId}")
    public Result<List<VideoQuiz>> findByVideoId(@PathVariable Long videoId) {
        return Result.success(videoQuizMapper.findByVideoId(videoId));
    }

    /** 根据ID查询测试题 */
    @GetMapping("/{id}")
    public Result<VideoQuiz> getById(@PathVariable Long id) {
        return Result.success(videoQuizMapper.findById(id));
    }

    /** 新增测试题 */
    @PostMapping
    public Result<?> add(@RequestBody VideoQuiz quiz) {
        videoQuizMapper.insert(quiz);
        return Result.success("新增成功");
    }

    /** 更新测试题 */
    @PutMapping
    public Result<?> update(@RequestBody VideoQuiz quiz) {
        videoQuizMapper.update(quiz);
        return Result.success("更新成功");
    }

    /** 删除测试题 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        videoQuizMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /** 学生提交答案 */
    @PostMapping("/answer")
    public Result<?> submitAnswer(@RequestBody QuizAnswerLog log, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        log.setUserId(userId);
        // 获取题目信息判断是否正确
        VideoQuiz quiz = videoQuizMapper.findById(log.getQuizId());
        if (quiz != null) {
            log.setVideoId(quiz.getVideoId());
            log.setIsCorrect(quiz.getAnswer().equals(log.getSelectedAnswer()) ? 1 : 0);
        }
        quizAnswerLogMapper.insert(log);
        return Result.success(log.getIsCorrect() == 1 ? "回答正确！" : "回答错误，正确答案：" + quiz.getAnswer());
    }

    /** 查询答题记录(分页) */
    @GetMapping("/answerLog/list")
    public Result<PageResult<QuizAnswerLog>> answerLogList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long quizId,
            @RequestParam(required = false) Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<QuizAnswerLog> list = quizAnswerLogMapper.findList(quizId, userId);
        PageInfo<QuizAnswerLog> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }
}
