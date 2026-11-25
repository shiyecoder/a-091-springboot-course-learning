package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.Exercise;
import com.onlinelearning.entity.ExerciseRecord;
import com.onlinelearning.mapper.ExerciseMapper;
import com.onlinelearning.mapper.ExerciseRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 章节练习题控制器
 */
@RestController
@RequestMapping("/api/exercise")
public class ExerciseController {

    @Autowired
    private ExerciseMapper exerciseMapper;

    @Autowired
    private ExerciseRecordMapper exerciseRecordMapper;

    /** 分页查询练习题列表 */
    @GetMapping("/list")
    public Result<PageResult<Exercise>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long chapterId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String question) {
        PageHelper.startPage(pageNum, pageSize);
        List<Exercise> list = exerciseMapper.findList(chapterId, courseId, question);
        PageInfo<Exercise> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 根据章节ID查询练习题 */
    @GetMapping("/chapter/{chapterId}")
    public Result<List<Exercise>> findByChapterId(@PathVariable Long chapterId) {
        return Result.success(exerciseMapper.findByChapterId(chapterId));
    }

    /** 根据ID查询练习题 */
    @GetMapping("/{id}")
    public Result<Exercise> getById(@PathVariable Long id) {
        return Result.success(exerciseMapper.findById(id));
    }

    /** 新增练习题 */
    @PostMapping
    public Result<?> add(@RequestBody Exercise exercise) {
        exerciseMapper.insert(exercise);
        return Result.success("新增成功");
    }

    /** 更新练习题 */
    @PutMapping
    public Result<?> update(@RequestBody Exercise exercise) {
        exerciseMapper.update(exercise);
        return Result.success("更新成功");
    }

    /** 删除练习题 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        exerciseMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /** 提交练习答案 */
    @PostMapping("/submit")
    public Result<?> submit(@RequestBody ExerciseRecord record, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        record.setUserId(userId);
        // 获取正确答案
        Exercise exercise = exerciseMapper.findById(record.getExerciseId());
        if (exercise != null) {
            record.setIsCorrect(exercise.getAnswer().equals(record.getSelectedAnswer()) ? 1 : 0);
        }
        exerciseRecordMapper.insert(record);
        return Result.success(record.getIsCorrect() == 1 ? "回答正确！" : "回答错误，正确答案：" + exercise.getAnswer());
    }

    /** 分页查询练习记录 */
    @GetMapping("/record/list")
    public Result<PageResult<ExerciseRecord>> recordList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long exerciseId,
            @RequestParam(required = false) Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<ExerciseRecord> list = exerciseRecordMapper.findList(exerciseId, userId);
        PageInfo<ExerciseRecord> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }
}
