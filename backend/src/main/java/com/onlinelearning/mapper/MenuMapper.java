package com.onlinelearning.mapper;

import com.onlinelearning.entity.Menu;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 菜单Mapper接口
 */
public interface MenuMapper {
    /** 查询所有菜单 */
    List<Menu> findAll();
    /** 根据ID查询菜单 */
    Menu findById(@Param("id") Long id);
    /** 根据角色ID查询菜单(动态菜单) */
    List<Menu> findByRoleId(@Param("roleId") Long roleId);
    /** 新增菜单 */
    int insert(Menu menu);
    /** 更新菜单 */
    int update(Menu menu);
    /** 删除菜单 */
    int deleteById(@Param("id") Long id);
    /** 根据角色ID查询已分配的菜单ID列表 */
    List<Long> findMenuIdsByRoleId(@Param("roleId") Long roleId);
    /** 删除角色的所有菜单关联 */
    int deleteRoleMenus(@Param("roleId") Long roleId);
    /** 批量插入角色菜单关联 */
    int insertRoleMenus(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);
}
