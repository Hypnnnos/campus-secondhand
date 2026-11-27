package com.campus.secondhand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 【文件职责】对应数据库表 product
 * 【所在层】实体层（Entity）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Data
@TableName("product")
public class Product {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    private Integer categoryId;
    private String name;
    private String description;
    private BigDecimal originalPrice;
    private BigDecimal price;
    private String size;
    private String conditionLevel;
    private Integer negotiable;
    private Integer stock;
    private Integer sales;
    private BigDecimal goodRate;
    private Integer status;
    private String rejectReason;
    private String coverImage;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String shopName;
    @TableField(exist = false)
    private Integer merchantLevel;
    @TableField(exist = false)
    private String categoryName;
    @TableField(exist = false)
    private List<String> images;

}
