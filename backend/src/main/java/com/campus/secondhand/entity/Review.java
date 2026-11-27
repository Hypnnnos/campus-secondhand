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
 * 【文件职责】对应数据库表 review
 * 【所在层】实体层（Entity）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Data
@TableName("review")
public class Review {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long productId;
    private Long fromUserId;
    private Long toUserId;
    private String type;
    private Integer rating;
    private String content;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String fromUsername;
    @TableField(exist = false)
    private String toUsername;
    @TableField(exist = false)
    private String productName;

}
