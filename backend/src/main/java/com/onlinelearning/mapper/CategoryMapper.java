package com.onlinelearning.mapper;

import com.onlinelearning.entity.Category;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 课程分类Mapper接口
 */
public interface CategoryMapper {
    /** 查询所有分类 */
    List<Category> findAll();
    /** 根据ID查询分类 */
    Category findById(@Param("id") Long id);
    /** 分页查询分类列表 */
    List<Category> findList(@Param("name") String name);
    /** 新增分类 */
    int insert(Category category);
    /** 更新分类 */
    int update(Category category);
    /** 删除分类 */
    int deleteById(@Param("id") Long id);
}
