package com.onlinelearning.controller;

import com.onlinelearning.common.Result;
import com.onlinelearning.entity.CourseEnrollment;
import com.onlinelearning.mapper.CourseEnrollmentMapper;
import com.onlinelearning.mapper.CourseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 课程选课控制器
 */
@RestController
@RequestMapping("/api/enrollment")
public class CourseEnrollmentController {

    @Autowired
    private CourseEnrollmentMapper enrollmentMapper;

    @Autowired
    private CourseMapper courseMapper;

    /** 学生选课 */
    @PostMapping("/{courseId}")
    public Result<?> enroll(@PathVariable Long courseId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        // 检查是否已选课
        CourseEnrollment existing = enrollmentMapper.findByUserAndCourse(userId, courseId);
        if (existing != null) {
            return Result.error("您已选修该课程");
        }
        CourseEnrollment enrollment = new CourseEnrollment();
        enrollment.setUserId(userId);
        enrollment.setCourseId(courseId);
        enrollmentMapper.insert(enrollment);
        // 更新课程学生数
        courseMapper.incrementStudentCount(courseId);
        return Result.success("选课成功");
    }

    /** 学生退课 */
    @DeleteMapping("/{courseId}")
    public Result<?> cancel(@PathVariable Long courseId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        enrollmentMapper.deleteByUserAndCourse(userId, courseId);
        return Result.success("退课成功");
    }

    /** 查询当前用户已选课程ID列表 */
    @GetMapping("/my")
    public Result<List<CourseEnrollment>> myEnrollments(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(enrollmentMapper.findByUserId(userId));
    }

    /** 检查是否已选课 */
    @GetMapping("/check/{courseId}")
    public Result<Boolean> check(@PathVariable Long courseId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        CourseEnrollment existing = enrollmentMapper.findByUserAndCourse(userId, courseId);
        return Result.success(existing != null);
    }
}
