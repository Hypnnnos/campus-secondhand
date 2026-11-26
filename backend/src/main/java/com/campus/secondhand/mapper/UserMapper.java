package com.campus.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.secondhand.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    /** 原子增加积分，余额不足时返回 0（用于积分抵扣/退回） */
    @Update("UPDATE `user` SET points = points + #{delta} WHERE id = #{userId} AND points + #{delta} >= 0")
    int addPoints(@Param("userId") Long userId, @Param("delta") int delta);
}
