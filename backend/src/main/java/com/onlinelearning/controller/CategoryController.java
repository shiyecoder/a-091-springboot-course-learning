package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.Category;
import com.onlinelearning.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程分类控制器
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryMapper categoryMapper;

    /** 分页查询分类列表 */
    @GetMapping("/list")
    public Result<PageResult<Category>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<Category> list = categoryMapper.findList(name);
        PageInfo<Category> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 查询所有分类(下拉选择用) */
    @GetMapping("/all")
    public Result<List<Category>> findAll() {
        return Result.success(categoryMapper.findAll());
    }

    /** 新增分类 */
    @PostMapping
    public Result<?> add(@RequestBody Category category) {
        categoryMapper.insert(category);
        return Result.success("新增成功");
    }

    /** 更新分类 */
    @PutMapping
    public Result<?> update(@RequestBody Category category) {
        categoryMapper.update(category);
        return Result.success("更新成功");
    }

    /** 删除分类 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
