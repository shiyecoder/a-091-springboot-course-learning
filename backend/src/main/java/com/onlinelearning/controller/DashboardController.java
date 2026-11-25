package com.onlinelearning.controller;

import com.onlinelearning.common.Result;
import com.onlinelearning.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘控制器 - 提供首页统计数据
 * 为前端5-7个图表提供数据
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private CourseMapper courseMapper;
    @Autowired
    private VideoMapper videoMapper;
    @Autowired
    private DanmakuMapper danmakuMapper;
    @Autowired
    private ExamRecordMapper examRecordMapper;
    @Autowired
    private LearningProgressMapper progressMapper;
    @Autowired
    private CourseEnrollmentMapper enrollmentMapper;
    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 获取概览统计数据(数字卡片)
     * 用户总数、课程总数、视频总数、弹幕总数
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", userMapper.count());
        data.put("courseCount", courseMapper.count());
        data.put("videoCount", videoMapper.count());
        data.put("danmakuCount", danmakuMapper.count());
        return Result.success(data);
    }

    /**
     * 图表1：各分类课程数量(柱状图)
     */
    @GetMapping("/courseByCategory")
    public Result<List<Map<String, Object>>> courseByCategory() {
        return Result.success(courseMapper.countByCategory());
    }

    /**
     * 图表2：用户角色分布(饼图)
     */
    @GetMapping("/userByRole")
    public Result<List<Map<String, Object>>> userByRole() {
        return Result.success(userMapper.countByRole());
    }

    /**
     * 图表3：最近7天学习人数趋势(折线图)
     */
    @GetMapping("/learningTrend")
    public Result<List<Map<String, Object>>> learningTrend() {
        return Result.success(progressMapper.countRecentDays(7));
    }

    /**
     * 图表4：课程选课人数TOP5(水平柱状图)
     */
    @GetMapping("/courseEnrollmentTop")
    public Result<List<Map<String, Object>>> courseEnrollmentTop() {
        return Result.success(enrollmentMapper.countTopCourses(5));
    }

    /**
     * 图表5：考试成绩分布(柱状图)
     */
    @GetMapping("/examScoreDistribution")
    public Result<List<Map<String, Object>>> examScoreDistribution() {
        return Result.success(examRecordMapper.scoreDistribution());
    }

    /**
     * 图表6：弹幕活跃时段分布(折线图)
     */
    @GetMapping("/danmakuHourly")
    public Result<List<Map<String, Object>>> danmakuHourly() {
        return Result.success(danmakuMapper.countByHour());
    }

    /**
     * 图表7：各课程视频数量(柱状图)
     */
    @GetMapping("/videoCountByCourse")
    public Result<List<Map<String, Object>>> videoCountByCourse() {
        return Result.success(videoMapper.countByCourse());
    }
}
