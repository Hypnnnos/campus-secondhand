package com.campus.secondhand.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.secondhand.aspect.OpLog;
import com.campus.secondhand.common.Result;
import com.campus.secondhand.dto.AuditDTO;
import com.campus.secondhand.dto.BanDTO;
import com.campus.secondhand.dto.BlacklistDTO;
import com.campus.secondhand.dto.RechargeDTO;
import com.campus.secondhand.entity.Banner;
import com.campus.secondhand.entity.Blacklist;
import com.campus.secondhand.entity.Category;
import com.campus.secondhand.entity.MerchantApply;
import com.campus.secondhand.entity.MerchantLevel;
import com.campus.secondhand.entity.OperationLog;
import com.campus.secondhand.entity.Product;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.security.RequireRole;
import com.campus.secondhand.service.AdminService;
import com.campus.secondhand.service.UserService;
import com.campus.secondhand.task.OrderTask;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 【文件职责】后台管理接口：看板、用户/商家/商品审核、充值、等级、轮播、日志
 * 【所在层】接口层（Controller）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@RequireRole("ADMIN")
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final OrderTask orderTask;

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(adminService.stats());
    }

    /** 手动触发一次“7 天自动确认”扫描，便于课堂演示 */
    @PostMapping("/orders/auto-confirm")
    public Result<Integer> autoConfirm() {
        return Result.ok(orderTask.scanNow());
    }

    @GetMapping("/users")
    public Result<IPage<User>> users(@RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) String role,
                                     @RequestParam(required = false) Integer status,
                                     @RequestParam(defaultValue = "1") long page,
                                     @RequestParam(defaultValue = "10") long size) {
        return Result.ok(adminService.userPage(keyword, role, status, page, size));
    }

    @OpLog(module = "用户管理", operation = "审核用户")
    @PutMapping("/users/{id}/audit")
    public Result<Void> auditUser(@PathVariable Long id, @RequestBody AuditDTO dto) {
        adminService.auditUser(id, Boolean.TRUE.equals(dto.getPass()), dto.getRemark());
        return Result.ok();
    }

    @OpLog(module = "用户管理", operation = "删除用户")
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return Result.ok();
    }

    @OpLog(module = "商家管理", operation = "设置商家等级")
    @PutMapping("/users/{id}/level")
    public Result<Void> setLevel(@PathVariable Long id, @RequestParam Integer level) {
        userService.setLevel(id, level);
        return Result.ok();
    }

    @OpLog(module = "钱包管理", operation = "用户充值")
    @PostMapping("/users/{id}/recharge")
    public Result<Void> recharge(@PathVariable Long id, @Valid @RequestBody RechargeDTO dto) {
        userService.recharge(id, dto.getAmount());
        return Result.ok();
    }

    @OpLog(module = "商家管理", operation = "限时封禁")
    @PostMapping("/users/{id}/ban")
    public Result<Void> ban(@PathVariable Long id, @RequestBody BanDTO dto) {
        userService.ban(id, dto.getDays(), dto.getReason());
        return Result.ok();
    }

    @OpLog(module = "商家管理", operation = "关闭店铺")
    @PostMapping("/merchants/{id}/close-shop")
    public Result<Void> closeShop(@PathVariable Long id) {
        userService.closeShop(id);
        return Result.ok();
    }

    @GetMapping("/merchant-applies")
    public Result<List<MerchantApply>> applies(@RequestParam(required = false) Integer status) {
        return Result.ok(adminService.merchantApplies(status));
    }

    @OpLog(module = "商家管理", operation = "审核商家入驻")
    @PutMapping("/merchant-applies/{id}/audit")
    public Result<Void> auditApply(@PathVariable Long id, @RequestBody AuditDTO dto) {
        adminService.auditApply(id, Boolean.TRUE.equals(dto.getPass()), dto.getRemark());
        return Result.ok();
    }

    @GetMapping("/products")
    public Result<IPage<Product>> products(@RequestParam(required = false) Integer status,
                                           @RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size) {
        return Result.ok(adminService.productPage(status, page, size));
    }

    @OpLog(module = "商品管理", operation = "审核商品")
    @PutMapping("/products/{id}/audit")
    public Result<Void> auditProduct(@PathVariable Long id, @RequestBody AuditDTO dto) {
        adminService.auditProduct(id, Boolean.TRUE.equals(dto.getPass()), dto.getRemark());
        return Result.ok();
    }

    @GetMapping("/levels")
    public Result<List<MerchantLevel>> levels() {
        return Result.ok(adminService.levels());
    }

    @OpLog(module = "基础配置", operation = "修改商家费率")
    @PutMapping("/levels/{id}")
    public Result<Void> updateLevel(@PathVariable Integer id, @RequestBody MerchantLevel level) {
        level.setId(id);
        adminService.updateLevel(level);
        return Result.ok();
    }

    @GetMapping("/logs")
    public Result<IPage<OperationLog>> logs(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(adminService.logs(page, size));
    }

    @GetMapping("/blacklist")
    public Result<List<Blacklist>> blacklist() {
        return Result.ok(adminService.blacklist(null));
    }

    @OpLog(module = "黑名单", operation = "平台拉黑")
    @PostMapping("/blacklist")
    public Result<Void> addBlacklist(@Valid @RequestBody BlacklistDTO dto) {
        adminService.addBlacklist(0L, dto);
        return Result.ok();
    }

    @OpLog(module = "黑名单", operation = "解除拉黑")
    @DeleteMapping("/blacklist/{id}")
    public Result<Void> deleteBlacklist(@PathVariable Long id) {
        adminService.removeBlacklist(id);
        return Result.ok();
    }

    @GetMapping("/categories")
    public Result<List<Category>> categories() {
        return Result.ok(adminService.allCategories());
    }

    @OpLog(module = "基础配置", operation = "新增分类")
    @PostMapping("/categories")
    public Result<Void> saveCategory(@RequestBody Category category) {
        adminService.saveCategory(category);
        return Result.ok();
    }

    @OpLog(module = "基础配置", operation = "修改分类")
    @PutMapping("/categories/{id}")
    public Result<Void> updateCategory(@PathVariable Integer id, @RequestBody Category category) {
        category.setId(id);
        adminService.updateCategory(category);
        return Result.ok();
    }

    @OpLog(module = "基础配置", operation = "删除分类")
    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Integer id) {
        adminService.deleteCategory(id);
        return Result.ok();
    }

    @GetMapping("/banners")
    public Result<List<Banner>> banners() {
        return Result.ok(adminService.banners());
    }

    @OpLog(module = "基础配置", operation = "新增轮播图")
    @PostMapping("/banners")
    public Result<Void> saveBanner(@RequestBody Banner banner) {
        adminService.saveBanner(banner);
        return Result.ok();
    }

    @OpLog(module = "基础配置", operation = "修改轮播图")
    @PutMapping("/banners/{id}")
    public Result<Void> updateBanner(@PathVariable Long id, @RequestBody Banner banner) {
        banner.setId(id);
        adminService.updateBanner(banner);
        return Result.ok();
    }

    @OpLog(module = "基础配置", operation = "删除轮播图")
    @DeleteMapping("/banners/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        adminService.deleteBanner(id);
        return Result.ok();
    }
}
