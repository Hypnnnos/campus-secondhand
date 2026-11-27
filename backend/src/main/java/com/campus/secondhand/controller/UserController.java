package com.campus.secondhand.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.secondhand.common.Result;
import com.campus.secondhand.dto.PasswordDTO;
import com.campus.secondhand.dto.ProfileDTO;
import com.campus.secondhand.entity.PointsLog;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.entity.Wallet;
import com.campus.secondhand.entity.WalletLog;
import com.campus.secondhand.security.RequireRole;
import com.campus.secondhand.security.UserContext;
import com.campus.secondhand.service.UserService;
import com.campus.secondhand.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 【文件职责】当前用户接口：个人资料、修改密码、钱包、积分流水
 * 【所在层】接口层（Controller）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@RequireRole({"USER", "MERCHANT", "ADMIN"})
public class UserController {

    private final UserService userService;
    private final WalletService walletService;

    @GetMapping("/profile")
    public Result<User> profile() {
        return Result.ok(userService.profile(UserContext.userId()));
    }

    @PutMapping("/profile")
    public Result<User> update(@RequestBody ProfileDTO dto) {
        return Result.ok(userService.updateProfile(dto));
    }

    @PutMapping("/password")
    public Result<Void> password(@Valid @RequestBody PasswordDTO dto) {
        userService.changePassword(dto);
        return Result.ok();
    }

    @GetMapping("/wallet")
    public Result<Wallet> wallet() {
        return Result.ok(walletService.getOrCreate(UserContext.userId()));
    }

    @GetMapping("/wallet/logs")
    public Result<IPage<WalletLog>> walletLogs(@RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size) {
        return Result.ok(walletService.walletLogs(UserContext.userId(), page, size));
    }

    @GetMapping("/points/logs")
    public Result<IPage<PointsLog>> pointsLogs(@RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size) {
        return Result.ok(walletService.pointsLogs(UserContext.userId(), page, size));
    }
}
