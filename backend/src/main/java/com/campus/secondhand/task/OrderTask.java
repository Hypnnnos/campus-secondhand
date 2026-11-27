package com.campus.secondhand.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.secondhand.entity.Orders;
import com.campus.secondhand.mapper.OrdersMapper;
import com.campus.secondhand.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单定时任务。
 * <p>
 * 每 60 秒扫描一次“已付款、资金托管中”且到达自动确认时间的订单，
 * 自动确认收货并把货款结算给商家（对应需求中的“超过 7 天买家未确认，系统自动确认”）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTask {

    private final OrdersMapper ordersMapper;
    private final OrderService orderService;

    /**
     * 每60秒跑一次（首次启动延迟30秒）。
     * 找到“状态10 + 已到自动确认时间”的订单，逐笔结算。
     */
    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    public void autoConfirm() {
        int count = scanNow();
        if (count > 0) {
            log.info("定时任务自动确认订单 {} 笔", count);
        }
    }

    /**
     * 立即扫描一次，管理员演示时可以手动触发。
     * 单笔失败只记日志，不影响其他订单。
     */
    public int scanNow() {
        List<Orders> orders = ordersMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getStatus, 10)
                .isNotNull(Orders::getAutoConfirmTime)
                .le(Orders::getAutoConfirmTime, LocalDateTime.now()));
        int count = 0;
        for (Orders order : orders) {
            try {
                orderService.autoSettle(order.getId());
                count++;
            } catch (Exception e) {
                log.warn("订单 {} 自动确认失败: {}", order.getId(), e.getMessage());
            }
        }
        return count;
    }
}
