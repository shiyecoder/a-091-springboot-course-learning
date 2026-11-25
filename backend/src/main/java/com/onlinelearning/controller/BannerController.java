package com.onlinelearning.controller;

import com.onlinelearning.common.Result;
import com.onlinelearning.entity.Banner;
import com.onlinelearning.mapper.BannerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 轮播图控制器
 */
@RestController
@RequestMapping("/api/banner")
public class BannerController {

    @Autowired
    private BannerMapper bannerMapper;

    /** 查询轮播图列表(管理端，全部状态) */
    @GetMapping("/list")
    public Result<List<Banner>> list(@RequestParam(required = false) Integer status) {
        return Result.success(bannerMapper.findList(status));
    }

    /** 公开接口：查询已启用的轮播图(学生端首页) */
    @GetMapping("/public")
    public Result<List<Banner>> publicList() {
        return Result.success(bannerMapper.findList(1));
    }

    /** 新增轮播图 */
    @PostMapping
    public Result<?> add(@RequestBody Banner banner) {
        bannerMapper.insert(banner);
        return Result.success("新增成功");
    }

    /** 修改轮播图 */
    @PutMapping
    public Result<?> update(@RequestBody Banner banner) {
        bannerMapper.update(banner);
        return Result.success("修改成功");
    }

    /** 删除轮播图 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        bannerMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
