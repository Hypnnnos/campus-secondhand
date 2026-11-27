package com.campus.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.secondhand.dto.OrderQuery;
import com.campus.secondhand.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 【文件职责】对应数据库表 orders，继承 BaseMapper
 * 【所在层】数据访问层（Mapper/DAO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {

    IPage<Orders> selectOrderPage(Page<Orders> page, @Param("q") OrderQuery query);

    Orders selectOrderDetail(@Param("id") Long id);
}
