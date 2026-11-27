package com.campus.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.secondhand.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【文件职责】对应数据库表 review，继承 BaseMapper
 * 【所在层】数据访问层（Mapper/DAO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    List<Review> selectByProduct(@Param("productId") Long productId);

    List<Review> selectByToUser(@Param("toUserId") Long toUserId, @Param("type") String type);
}
