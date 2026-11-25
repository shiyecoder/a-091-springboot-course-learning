package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.Role;
import com.onlinelearning.mapper.MenuMapper;
import com.onlinelearning.mapper.RoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private MenuMapper menuMapper;

    /** 分页查询角色列表 */
    @GetMapping("/list")
    public Result<PageResult<Role>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<Role> list = roleMapper.findList(name);
        PageInfo<Role> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 查询所有角色(下拉选择用) */
    @GetMapping("/all")
    public Result<List<Role>> findAll() {
        return Result.success(roleMapper.findAll());
    }

    /** 根据ID查询角色 */
    @GetMapping("/{id}")
    public Result<Role> getById(@PathVariable Long id) {
        return Result.success(roleMapper.findById(id));
    }

    /** 新增角色 */
    @PostMapping
    public Result<?> add(@RequestBody Role role) {
        roleMapper.insert(role);
        return Result.success("新增成功");
    }

    /** 更新角色 */
    @PutMapping
    public Result<?> update(@RequestBody Role role) {
        roleMapper.update(role);
        return Result.success("更新成功");
    }

    /** 删除角色 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        roleMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /** 查询角色已分配的菜单ID */
    @GetMapping("/{roleId}/menus")
    public Result<List<Long>> getRoleMenus(@PathVariable Long roleId) {
        return Result.success(menuMapper.findMenuIdsByRoleId(roleId));
    }

    /** 为角色分配菜单 */
    @PostMapping("/{roleId}/menus")
    public Result<?> assignMenus(@PathVariable Long roleId, @RequestBody Map<String, List<Long>> params) {
        List<Long> menuIds = params.get("menuIds");
        // 先删除旧的关联
        menuMapper.deleteRoleMenus(roleId);
        // 再插入新的关联
        if (menuIds != null && !menuIds.isEmpty()) {
            menuMapper.insertRoleMenus(roleId, menuIds);
        }
        return Result.success("分配菜单成功");
    }
}
