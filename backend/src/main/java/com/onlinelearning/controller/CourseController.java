package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.Course;
import com.onlinelearning.mapper.CourseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程管理控制器
 */
@RestController
@RequestMapping("/api/course")
public class CourseController {

    @Autowired
    private CourseMapper courseMapper;

    /** 分页查询课程列表 */
    @GetMapping("/list")
    public Result<PageResult<Course>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Course> list = courseMapper.findList(title, categoryId, teacherId, status);
        PageInfo<Course> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 根据ID查询课程 */
    @GetMapping("/{id}")
    public Result<Course> getById(@PathVariable Long id) {
        return Result.success(courseMapper.findById(id));
    }

    /** 新增课程 */
    @PostMapping
    public Result<?> add(@RequestBody Course course) {
        courseMapper.insert(course);
        return Result.success("新增成功");
    }

    /** 更新课程 */
    @PutMapping
    public Result<?> update(@RequestBody Course course) {
        courseMapper.update(course);
        return Result.success("更新成功");
    }

    /** 删除课程 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        courseMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
