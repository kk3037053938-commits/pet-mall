package com.petmall.controller.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petmall.common.Result;
import com.petmall.entity.OrderInfo;
import com.petmall.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user/order")
@RequiredArgsConstructor
public class UserOrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public Result<OrderInfo> create(@RequestBody Map<String, Object> body) {
        Long addressId = body.get("addressId") == null ? null : Long.valueOf(body.get("addressId").toString());
        Long userCouponId = body.get("userCouponId") == null ? null : Long.valueOf(body.get("userCouponId").toString());
        String remark = body.get("remark") == null ? null : body.get("remark").toString();
        if (addressId == null) {
            return Result.error("请选择收货地址");
        }
        return Result.success(orderService.create(addressId, userCouponId, remark));
    }

    @GetMapping("/page")
    public Result<Page<OrderInfo>> page(@RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(required = false) Integer status) {
        return Result.success(orderService.myPage(page, size, status));
    }

    @GetMapping("/{orderNo}")
    public Result<OrderInfo> detail(@PathVariable String orderNo) {
        return Result.success(orderService.myDetail(orderNo));
    }

    @PostMapping("/pay/{orderNo}")
    public Result<Void> pay(@PathVariable String orderNo) {
        orderService.pay(orderNo);
        return Result.success();
    }

    @PostMapping("/cancel/{orderNo}")
    public Result<Void> cancel(@PathVariable String orderNo) {
        orderService.cancel(orderNo);
        return Result.success();
    }

    @PostMapping("/confirm/{orderNo}")
    public Result<Void> confirm(@PathVariable String orderNo) {
        orderService.confirm(orderNo);
        return Result.success();
    }
}
