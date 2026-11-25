package com.onlinelearning.mapper;

import com.onlinelearning.entity.Role;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 角色Mapper接口
 */
public interface RoleMapper {
    /** 查询所有角色 */
    List<Role> findAll();
    /** 根据ID查询角色 */
    Role findById(@Param("id") Long id);
    /** 分页查询角色列表 */
    List<Role> findList(@Param("name") String name);
    /** 新增角色 */
    int insert(Role role);
    /** 更新角色 */
    int update(Role role);
    /** 删除角色 */
    int deleteById(@Param("id") Long id);
}
