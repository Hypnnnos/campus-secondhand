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
