package com.campus.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.secondhand.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 【文件职责】对应数据库表 user，继承 BaseMapper
 * 【所在层】数据访问层（Mapper/DAO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /** 原子增加积分，余额不足时返回 0（用于积分抵扣/退回） */
    @Update("UPDATE `user` SET points = points + #{delta} WHERE id = #{userId} AND points + #{delta} >= 0")
    int addPoints(@Param("userId") Long userId, @Param("delta") int delta);
}
