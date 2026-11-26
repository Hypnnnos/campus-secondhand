package com.campus.secondhand.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductDTO {
    private Long id;
    @NotNull(message = "请选择分类")
    private Integer categoryId;
    @NotBlank(message = "请输入商品名称")
    private String name;
    private String description;
    @NotNull(message = "请输入原价")
    @DecimalMin(value = "0.01", message = "原价必须大于0")
    private BigDecimal originalPrice;
    @NotNull(message = "请输入售价")
    @DecimalMin(value = "0.01", message = "售价必须大于0")
    private BigDecimal price;
    private String size;
    private String conditionLevel;
    private Integer negotiable;
    @NotNull(message = "请输入库存")
    @Min(value = 1, message = "库存至少为1")
    private Integer stock;
    private String coverImage;
    private List<String> images;
}
