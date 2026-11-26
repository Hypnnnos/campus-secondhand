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

@Data
@TableName("orders")
public class Orders {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long buyerId;
    private Long merchantId;
    private BigDecimal totalAmount;
    private BigDecimal pointsDeduct;
    private BigDecimal payAmount;
    private BigDecimal feeRate;
    private BigDecimal feeAmount;
    private BigDecimal settleAmount;
    private Integer status;
    private LocalDateTime tradeTime;
    private String tradePlace;
    private LocalDateTime payTime;
    private LocalDateTime confirmTime;
    private LocalDateTime settleTime;
    private LocalDateTime autoConfirmTime;
    private LocalDateTime returnDeadline;
    private String returnReason;
    private String returnAuditRemark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String buyerName;
    @TableField(exist = false)
    private String merchantName;
    @TableField(exist = false)
    private List<OrderItem> items;
    @TableField(exist = false)
    private Boolean reviewed;

}
