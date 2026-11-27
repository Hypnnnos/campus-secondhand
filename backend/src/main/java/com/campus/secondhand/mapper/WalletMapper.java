package com.campus.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.secondhand.entity.Wallet;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

/**
 * 【文件职责】对应数据库表 wallet，继承 BaseMapper
 * 【所在层】数据访问层（Mapper/DAO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Mapper
public interface WalletMapper extends BaseMapper<Wallet> {

    /**
     * 加余额：充值、退款、结算。
     * 用 SQL 直接加减，避免“先查再改”的并发问题。
     */
    @Update("UPDATE wallet SET balance = balance + #{amount} WHERE user_id = #{userId}")
    int addBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /**
     * 扣余额：WHERE balance >= amount 是并发控制。
     * 返回0行 = 余额不足，上层抛异常回滚。
     */
    @Update("UPDATE wallet SET balance = balance - #{amount} WHERE user_id = #{userId} AND balance >= #{amount}")
    int deductBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
}
