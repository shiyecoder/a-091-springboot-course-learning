package com.onlinelearning.mapper;

import com.onlinelearning.entity.Banner;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 轮播图Mapper接口
 */
public interface BannerMapper {
    List<Banner> findList(@Param("status") Integer status);
    Banner findById(@Param("id") Long id);
    int insert(Banner banner);
    int update(Banner banner);
    int deleteById(@Param("id") Long id);
}
