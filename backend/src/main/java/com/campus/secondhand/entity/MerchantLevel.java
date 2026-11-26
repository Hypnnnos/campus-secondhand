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
@TableName("merchant_level")
public class MerchantLevel {

    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer level;
    private String name;
    private BigDecimal feeRate;
    private BigDecimal minSales;
    private BigDecimal minSatisfaction;
    private String description;

}
