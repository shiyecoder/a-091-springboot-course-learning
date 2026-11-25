package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.LearningProgress;
import com.onlinelearning.mapper.LearningProgressMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 学习进度控制器
 */
@RestController
@RequestMapping("/api/progress")
public class LearningProgressController {

    @Autowired
    private LearningProgressMapper progressMapper;

    /** 分页查询学习进度(管理端) */
    @GetMapping("/list")
    public Result<PageResult<LearningProgress>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long courseId) {
        PageHelper.startPage(pageNum, pageSize);
        List<LearningProgress> list = progressMapper.findList(userId, courseId);
        PageInfo<LearningProgress> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 查询当前用户某课程的学习进度 */
    @GetMapping("/my")
    public Result<List<LearningProgress>> myProgress(
            @RequestParam Long courseId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(progressMapper.findByUserAndCourse(userId, courseId));
    }

    /** 更新学习进度(视频播放心跳上报) */
    @PostMapping("/update")
    public Result<?> updateProgress(@RequestBody LearningProgress progress, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        progress.setUserId(userId);
        // 查询是否已有记录
        LearningProgress existing = progressMapper.findByUserAndVideo(userId, progress.getVideoId());
        if (existing != null) {
            // 更新已有记录
            existing.setLastPosition(progress.getLastPosition());
            existing.setTotalDuration(existing.getTotalDuration() + 5); // 每次心跳+5秒
            if (progress.getIsCompleted() != null && progress.getIsCompleted() == 1) {
                existing.setIsCompleted(1);
            }
            progressMapper.update(existing);
        } else {
            // 新增记录
            progress.setTotalDuration(5);
            progressMapper.insert(progress);
        }
        return Result.success("更新成功");
    }

    /** 删除学习进度记录 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        progressMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /** 按课程聚合当前用户的学习进度(学生端) */
    @GetMapping("/course-summary")
    public Result<List<Map<String, Object>>> courseSummary(
            @RequestParam(required = false) Long userId, HttpServletRequest request) {
        Long uid = userId != null ? userId : (Long) request.getAttribute("userId");
        return Result.success(progressMapper.findCourseProgressByUser(uid));
    }
}
