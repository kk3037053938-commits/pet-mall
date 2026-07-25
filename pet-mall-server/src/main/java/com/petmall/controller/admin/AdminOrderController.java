package com.petmall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petmall.common.BizException;
import com.petmall.common.Result;
import com.petmall.entity.OrderInfo;
import com.petmall.entity.OrderItem;
import com.petmall.entity.User;
import com.petmall.mapper.OrderInfoMapper;
import com.petmall.mapper.OrderItemMapper;
import com.petmall.mapper.UserMapper;
import com.petmall.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderInfoMapper orderInfoMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;
    private final OrderService orderService;

    @GetMapping("/page")
    public Result<Page<OrderInfo>> page(@RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(required = false) Integer status,
                                        @RequestParam(required = false) String orderNo) {
        Page<OrderInfo> result = orderInfoMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<OrderInfo>()
                        .eq(status != null, OrderInfo::getStatus, status)
                        .like(orderNo != null && !orderNo.isBlank(), OrderInfo::getOrderNo, orderNo)
                        .orderByDesc(OrderInfo::getCreateTime));
        for (OrderInfo order : result.getRecords()) {
            fill(order);
        }
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<OrderInfo> detail(@PathVariable Long id) {
        OrderInfo order = orderInfoMapper.selectById(id);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        fill(order);
        return Result.success(order);
    }

    @PostMapping("/ship/{id}")
    public Result<Void> ship(@PathVariable Long id) {
        orderService.ship(id);
        return Result.success();
    }

    private void fill(OrderInfo order) {
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
        order.setItems(items);
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            order.setUsername(user.getUsername());
            order.setNickname(user.getNickname());
        }
    }
}
