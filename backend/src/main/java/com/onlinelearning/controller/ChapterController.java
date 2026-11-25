package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.Chapter;
import com.onlinelearning.mapper.ChapterMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 章节管理控制器
 */
@RestController
@RequestMapping("/api/chapter")
public class ChapterController {

    @Autowired
    private ChapterMapper chapterMapper;

    /** 分页查询章节列表 */
    @GetMapping("/list")
    public Result<PageResult<Chapter>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String title) {
        PageHelper.startPage(pageNum, pageSize);
        List<Chapter> list = chapterMapper.findList(courseId, title);
        PageInfo<Chapter> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 查询课程下所有章节(下拉选择用) */
    @GetMapping("/course/{courseId}")
    public Result<List<Chapter>> findByCourseId(@PathVariable Long courseId) {
        return Result.success(chapterMapper.findByCourseId(courseId));
    }

    /** 新增章节 */
    @PostMapping
    public Result<?> add(@RequestBody Chapter chapter) {
        chapterMapper.insert(chapter);
        return Result.success("新增成功");
    }

    /** 更新章节 */
    @PutMapping
    public Result<?> update(@RequestBody Chapter chapter) {
        chapterMapper.update(chapter);
        return Result.success("更新成功");
    }

    /** 删除章节 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        chapterMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
