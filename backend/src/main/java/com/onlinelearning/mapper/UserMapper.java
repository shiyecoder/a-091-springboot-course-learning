package com.onlinelearning.mapper;

import com.onlinelearning.entity.User;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户Mapper接口
 */
public interface UserMapper {
    /** 根据用户名查询用户 */
    User findByUsername(@Param("username") String username);
    /** 根据ID查询用户 */
    User findById(@Param("id") Long id);
    /** 分页查询用户列表 */
    List<User> findList(@Param("username") String username, @Param("roleId") Long roleId, @Param("status") Integer status);
    /** 新增用户 */
    int insert(User user);
    /** 更新用户 */
    int update(User user);
    /** 删除用户 */
    int deleteById(@Param("id") Long id);
    /** 统计用户总数 */
    int count();
    /** 按角色统计用户数 */
    List<java.util.Map<String, Object>> countByRole();
    /** 按月统计新增用户 */
    List<java.util.Map<String, Object>> countByMonth();
}
