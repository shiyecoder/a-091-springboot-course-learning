package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.QuestionBank;
import com.onlinelearning.mapper.QuestionBankMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 试题库控制器
 */
@RestController
@RequestMapping("/api/questionBank")
public class QuestionBankController {

    @Autowired
    private QuestionBankMapper questionBankMapper;

    /** 分页查询 */
    @GetMapping("/list")
    public Result<PageResult<QuestionBank>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String question) {
        PageHelper.startPage(pageNum, pageSize);
        List<QuestionBank> list = questionBankMapper.findList(courseId, type, question);
        PageInfo<QuestionBank> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 新增 */
    @PostMapping
    public Result<?> add(@RequestBody QuestionBank qb) {
        questionBankMapper.insert(qb);
        return Result.success("新增成功");
    }

    /** 批量导入 */
    @PostMapping("/import")
    public Result<?> batchImport(@RequestBody List<QuestionBank> list) {
        if (list == null || list.isEmpty()) return Result.error("导入数据为空");
        questionBankMapper.batchInsert(list);
        return Result.success("成功导入 " + list.size() + " 道试题");
    }

    /** 更新 */
    @PutMapping
    public Result<?> update(@RequestBody QuestionBank qb) {
        questionBankMapper.update(qb);
        return Result.success("更新成功");
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        questionBankMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /** 随机抽题(组卷用) */
    @PostMapping("/random")
    public Result<List<QuestionBank>> randomPick(@RequestBody Map<String, Object> params) {
        Long courseId = params.get("courseId") != null ? Long.valueOf(params.get("courseId").toString()) : null;
        Integer type = params.get("type") != null ? Integer.valueOf(params.get("type").toString()) : null;
        Integer difficulty = params.get("difficulty") != null ? Integer.valueOf(params.get("difficulty").toString()) : null;
        int count = params.get("count") != null ? Integer.parseInt(params.get("count").toString()) : 10;
        return Result.success(questionBankMapper.randomPick(courseId, type, difficulty, count));
    }
}
