package com.campus.secondhand.controller;

import com.campus.secondhand.common.Result;
import com.campus.secondhand.dto.BlacklistDTO;
import com.campus.secondhand.entity.Blacklist;
import com.campus.secondhand.security.RequireRole;
import com.campus.secondhand.security.UserContext;
import com.campus.secondhand.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 【文件职责】商家黑名单接口：查询、拉黑、解除
 * 【所在层】接口层（Controller）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@RestController
@RequestMapping("/merchant/blacklist")
@RequiredArgsConstructor
@RequireRole("MERCHANT")
public class BlacklistController {

    private final AdminService adminService;

    @GetMapping
    public Result<List<Blacklist>> list() {
        return Result.ok(adminService.blacklist(UserContext.userId()));
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody BlacklistDTO dto) {
        adminService.addBlacklist(UserContext.userId(), dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        adminService.removeMerchantBlacklist(id, UserContext.userId());
        return Result.ok();
    }
}
