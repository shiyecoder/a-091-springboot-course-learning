package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.LectureNote;
import com.onlinelearning.mapper.LectureNoteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 讲义管理控制器
 */
@RestController
@RequestMapping("/api/lectureNote")
public class LectureNoteController {

    @Autowired
    private LectureNoteMapper lectureNoteMapper;

    /** 分页查询讲义列表 */
    @GetMapping("/list")
    public Result<PageResult<LectureNote>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long chapterId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String title) {
        PageHelper.startPage(pageNum, pageSize);
        List<LectureNote> list = lectureNoteMapper.findList(chapterId, courseId, title);
        PageInfo<LectureNote> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 根据章节查询讲义 */
    @GetMapping("/chapter/{chapterId}")
    public Result<List<LectureNote>> findByChapterId(@PathVariable Long chapterId) {
        return Result.success(lectureNoteMapper.findByChapterId(chapterId));
    }

    /** 根据ID查询讲义 */
    @GetMapping("/{id}")
    public Result<LectureNote> getById(@PathVariable Long id) {
        return Result.success(lectureNoteMapper.findById(id));
    }

    /** 新增讲义 */
    @PostMapping
    public Result<?> add(@RequestBody LectureNote note) {
        lectureNoteMapper.insert(note);
        return Result.success("新增成功");
    }

    /** 更新讲义 */
    @PutMapping
    public Result<?> update(@RequestBody LectureNote note) {
        lectureNoteMapper.update(note);
        return Result.success("更新成功");
    }

    /** 删除讲义 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        lectureNoteMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
