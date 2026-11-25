package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.Experiment;
import com.onlinelearning.mapper.ExperimentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 实验资源管理控制器
 */
@RestController
@RequestMapping("/api/experiment")
public class ExperimentController {

    @Autowired
    private ExperimentMapper experimentMapper;

    /** 分页查询实验资源列表 */
    @GetMapping("/list")
    public Result<PageResult<Experiment>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long chapterId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String title) {
        PageHelper.startPage(pageNum, pageSize);
        List<Experiment> list = experimentMapper.findList(chapterId, courseId, title);
        PageInfo<Experiment> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 根据章节查询实验资源 */
    @GetMapping("/chapter/{chapterId}")
    public Result<List<Experiment>> findByChapterId(@PathVariable Long chapterId) {
        return Result.success(experimentMapper.findByChapterId(chapterId));
    }

    /** 根据ID查询实验资源 */
    @GetMapping("/{id}")
    public Result<Experiment> getById(@PathVariable Long id) {
        return Result.success(experimentMapper.findById(id));
    }

    /** 新增实验资源 */
    @PostMapping
    public Result<?> add(@RequestBody Experiment experiment) {
        experimentMapper.insert(experiment);
        return Result.success("新增成功");
    }

    /** 更新实验资源 */
    @PutMapping
    public Result<?> update(@RequestBody Experiment experiment) {
        experimentMapper.update(experiment);
        return Result.success("更新成功");
    }

    /** 删除实验资源 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        experimentMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
