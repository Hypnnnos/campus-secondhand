package com.campus.secondhand.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.secondhand.common.Result;
import com.campus.secondhand.dto.AuditDTO;
import com.campus.secondhand.dto.OrderCreateDTO;
import com.campus.secondhand.dto.OrderQuery;
import com.campus.secondhand.dto.ReturnDTO;
import com.campus.secondhand.entity.Orders;
import com.campus.secondhand.security.RequireRole;
import com.campus.secondhand.security.UserContext;
import com.campus.secondhand.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 【文件职责】订单接口：下单、我的订单、详情、确认收货、退货、商家订单
 * 【所在层】接口层（Controller）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders")
    @RequireRole({"USER", "MERCHANT"})
    public Result<List<Orders>> create(@Valid @RequestBody OrderCreateDTO dto) {
        return Result.ok(orderService.create(dto));
    }

    @GetMapping("/orders")
    @RequireRole({"USER", "MERCHANT"})
    public Result<IPage<Orders>> myOrders(OrderQuery query) {
        query.setBuyerId(UserContext.userId());
        return Result.ok(orderService.page(query));
    }

    @GetMapping("/orders/{id}")
    @RequireRole({"USER", "MERCHANT", "ADMIN"})
    public Result<Orders> detail(@PathVariable Long id) {
        return Result.ok(orderService.detail(id));
    }

    @PutMapping("/orders/{id}/confirm")
    @RequireRole({"USER", "MERCHANT"})
    public Result<Void> confirm(@PathVariable Long id) {
        orderService.confirm(id);
        return Result.ok();
    }

    @PutMapping("/orders/{id}/return")
    @RequireRole({"USER", "MERCHANT"})
    public Result<Void> requestReturn(@PathVariable Long id, @RequestBody ReturnDTO dto) {
        orderService.requestReturn(id, dto.getReason());
        return Result.ok();
    }

    @GetMapping("/merchant/orders")
    @RequireRole("MERCHANT")
    public Result<IPage<Orders>> merchantOrders(OrderQuery query) {
        query.setMerchantId(UserContext.userId());
        return Result.ok(orderService.page(query));
    }

    @PutMapping("/merchant/orders/{id}/return/audit")
    @RequireRole("MERCHANT")
    public Result<Void> auditReturn(@PathVariable Long id, @RequestBody AuditDTO dto) {
        orderService.auditReturn(id, Boolean.TRUE.equals(dto.getPass()), dto.getRemark());
        return Result.ok();
    }

    @GetMapping("/admin/orders")
    @RequireRole("ADMIN")
    public Result<IPage<Orders>> adminOrders(OrderQuery query) {
        return Result.ok(orderService.page(query));
    }
}
