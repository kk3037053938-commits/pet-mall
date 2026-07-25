package com.petmall.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petmall.common.Result;
import com.petmall.entity.Coupon;
import com.petmall.entity.UserCoupon;
import com.petmall.mapper.CouponMapper;
import com.petmall.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/user/coupon")
@RequiredArgsConstructor
public class UserCouponController {

    private final CouponMapper couponMapper;
    private final CouponService couponService;

    /** 可领取的优惠券（公开） */
    @GetMapping("/available")
    public Result<List<Coupon>> available() {
        return Result.success(couponMapper.selectList(new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getStatus, 1)
                .gt(Coupon::getValidEnd, LocalDateTime.now())
                .orderByDesc(Coupon::getCreateTime)));
    }

    @PostMapping("/receive/{couponId}")
    public Result<Void> receive(@PathVariable Long couponId) {
        couponService.receive(couponId);
        return Result.success();
    }

    @GetMapping("/my")
    public Result<List<UserCoupon>> my() {
        return Result.success(couponService.myCoupons());
    }
}
