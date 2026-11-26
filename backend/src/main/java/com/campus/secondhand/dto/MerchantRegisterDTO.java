package com.campus.secondhand.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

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
