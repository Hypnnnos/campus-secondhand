package com.campus.secondhand.vo;

import com.campus.secondhand.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginVO {
    private String token;
    private User user;
}
