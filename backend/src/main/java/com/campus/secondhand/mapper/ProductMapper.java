package com.campus.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.secondhand.dto.ProductQuery;
import com.campus.secondhand.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 【文件职责】对应数据库表 product，继承 BaseMapper
 * 【所在层】数据访问层（Mapper/DAO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    IPage<Product> selectProductPage(Page<Product> page, @Param("q") ProductQuery query);

    Product selectProductDetail(@Param("id") Long id);

    /** 扣减库存：stock 足够且商品在售时才成功，返回影响行数 */
    @Update("UPDATE product SET stock = stock - #{qty} WHERE id = #{id} AND deleted = 0 AND status = 1 AND stock >= #{qty}")
    int deductStock(@Param("id") Long id, @Param("qty") Integer qty);

    @Update("UPDATE product SET stock = stock + #{qty}, sales = GREATEST(sales - #{qty}, 0) WHERE id = #{id}")
    int restoreStock(@Param("id") Long id, @Param("qty") Integer qty);

    @Update("UPDATE product SET sales = sales + #{qty} WHERE id = #{id}")
    int addSales(@Param("id") Long id, @Param("qty") Integer qty);
}
