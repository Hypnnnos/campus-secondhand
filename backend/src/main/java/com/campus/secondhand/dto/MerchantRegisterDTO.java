package com.campus.secondhand.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 【文件职责】接收前端参数：MerchantRegisterDTO
 * 【所在层】入参对象（DTO）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MerchantRegisterDTO extends RegisterDTO {
    @NotBlank(message = "请输入店铺名称")
    private String shopName;
    @NotBlank(message = "请上传营业执照")
    private String businessLicense;
    @NotBlank(message = "请上传身份证")
    private String idCard;
}
