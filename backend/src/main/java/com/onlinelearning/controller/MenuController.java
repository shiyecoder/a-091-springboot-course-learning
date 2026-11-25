package com.onlinelearning.controller;

import com.onlinelearning.common.Result;
import com.onlinelearning.entity.Menu;
import com.onlinelearning.mapper.MenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Autowired
    private MenuMapper menuMapper;

    /** 查询所有菜单(树形结构) */
    @GetMapping("/list")
    public Result<List<Menu>> list() {
        List<Menu> allMenus = menuMapper.findAll();
        return Result.success(buildMenuTree(allMenus));
    }

    /** 查询所有菜单(平铺，用于分配菜单时的选择) */
    @GetMapping("/all")
    public Result<List<Menu>> findAll() {
        return Result.success(menuMapper.findAll());
    }

    /** 根据当前用户角色获取动态菜单(树形结构) */
    @GetMapping("/nav")
    public Result<List<Menu>> getNavMenus(HttpServletRequest request) {
        Long roleId = (Long) request.getAttribute("roleId");
        List<Menu> menus = menuMapper.findByRoleId(roleId);
        return Result.success(buildMenuTree(menus));
    }

    /** 新增菜单 */
    @PostMapping
    public Result<?> add(@RequestBody Menu menu) {
        menuMapper.insert(menu);
        return Result.success("新增成功");
    }

    /** 更新菜单 */
    @PutMapping
    public Result<?> update(@RequestBody Menu menu) {
        menuMapper.update(menu);
        return Result.success("更新成功");
    }

    /** 删除菜单 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        menuMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /**
     * 将平铺的菜单列表构建为树形结构
     * @param menus 所有菜单列表
     * @return 树形菜单列表
     */
    private List<Menu> buildMenuTree(List<Menu> menus) {
        List<Menu> tree = new ArrayList<>();
        for (Menu menu : menus) {
            // 找到顶级菜单(parent_id=0)
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                menu.setChildren(getChildren(menu.getId(), menus));
                tree.add(menu);
            }
        }
        return tree;
    }

    /**
     * 递归获取子菜单
     */
    private List<Menu> getChildren(Long parentId, List<Menu> allMenus) {
        List<Menu> children = new ArrayList<>();
        for (Menu menu : allMenus) {
            if (parentId.equals(menu.getParentId())) {
                menu.setChildren(getChildren(menu.getId(), allMenus));
                children.add(menu);
            }
        }
        return children.isEmpty() ? null : children;
    }
}
