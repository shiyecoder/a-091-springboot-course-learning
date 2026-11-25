package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.Danmaku;
import com.onlinelearning.mapper.DanmakuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 弹幕管理控制器
 * 管理员可以查看和删除弹幕(包含批量删除)
 */
@RestController
@RequestMapping("/api/danmaku")
public class DanmakuController {

    @Autowired
    private DanmakuMapper danmakuMapper;

    /** 分页查询弹幕(管理端) */
    @GetMapping("/list")
    public Result<PageResult<Danmaku>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long videoId,
            @RequestParam(required = false) String content) {
        PageHelper.startPage(pageNum, pageSize);
        List<Danmaku> list = danmakuMapper.findList(videoId, content);
        PageInfo<Danmaku> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 获取视频关联的弹幕列表(播放端) */
    @GetMapping("/video/{videoId}")
    public Result<List<Danmaku>> findByVideoId(@PathVariable Long videoId) {
        return Result.success(danmakuMapper.findByVideoId(videoId));
    }

    /** 发送弹幕 */
    @PostMapping
    public Result<?> add(@RequestBody Danmaku danmaku, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        danmaku.setUserId(userId);
        danmakuMapper.insert(danmaku);
        return Result.success("发送成功");
    }

    /** 删除弹幕 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        danmakuMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /** 批量删除弹幕 */
    @DeleteMapping("/batch")
    public Result<?> batchDelete(@RequestBody List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            danmakuMapper.deleteBatch(ids);
        }
        return Result.success("批量删除成功");
    }
}
