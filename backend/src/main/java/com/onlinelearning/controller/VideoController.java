package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.Video;
import com.onlinelearning.mapper.VideoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 视频管理控制器
 */
@RestController
@RequestMapping("/api/video")
public class VideoController {

    @Autowired
    private VideoMapper videoMapper;

    /** 分页查询视频列表 */
    @GetMapping("/list")
    public Result<PageResult<Video>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long chapterId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String title) {
        PageHelper.startPage(pageNum, pageSize);
        List<Video> list = videoMapper.findList(chapterId, courseId, title);
        PageInfo<Video> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 根据ID查询视频 */
    @GetMapping("/{id}")
    public Result<Video> getById(@PathVariable Long id) {
        return Result.success(videoMapper.findById(id));
    }

    /** 查询章节下所有视频 */
    @GetMapping("/chapter/{chapterId}")
    public Result<List<Video>> findByChapterId(@PathVariable Long chapterId) {
        return Result.success(videoMapper.findByChapterId(chapterId));
    }

    /** 查询所有视频(下拉选择用) */
    @GetMapping("/all")
    public Result<List<Video>> findAll() {
        return Result.success(videoMapper.findAll());
    }

    /** 新增视频 */
    @PostMapping
    public Result<?> add(@RequestBody Video video) {
        videoMapper.insert(video);
        return Result.success("新增成功");
    }

    /** 更新视频 */
    @PutMapping
    public Result<?> update(@RequestBody Video video) {
        videoMapper.update(video);
        return Result.success("更新成功");
    }

    /** 删除视频 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        videoMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
