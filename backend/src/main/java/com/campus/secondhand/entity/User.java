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
 * 【文件职责】对应数据库表 user
 * 【所在层】实体层（Entity）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    @JsonIgnore
    private String password;
    private String realName;
    private String phone;
    private String email;
    private String city;
    private Integer gender;
    private String bankAccount;
    private String avatar;
    private String role;
    private Integer status;
    private String rejectReason;
    private String shopName;
    private String businessLicense;
    private String idCard;
    private Integer merchantLevel;
    private BigDecimal satisfaction;
    private BigDecimal buyerRate;
    private BigDecimal totalSales;
    private Integer points;
    private LocalDateTime banUntil;
    private Integer shopStatus;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

}
