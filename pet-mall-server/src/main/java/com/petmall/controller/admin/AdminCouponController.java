package com.petmall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petmall.common.BizException;
import com.petmall.common.Result;
import com.petmall.entity.Coupon;
import com.petmall.mapper.CouponMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/coupon")
@RequiredArgsConstructor
public class AdminCouponController {

    private final CouponMapper couponMapper;

    @GetMapping("/page")
    public Result<Page<Coupon>> page(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size) {
        return Result.success(couponMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Coupon>().orderByDesc(Coupon::getCreateTime)));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Coupon coupon) {
        validate(coupon);
        coupon.setId(null);
        coupon.setReceivedCount(0);
        coupon.setStatus(coupon.getStatus() == null ? 1 : coupon.getStatus());
        couponMapper.insert(coupon);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Coupon coupon) {
        validate(coupon);
        coupon.setId(id);
        couponMapper.updateById(coupon);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        couponMapper.deleteById(id);
        return Result.success();
    }

    private void validate(Coupon c) {
        if (c.getName() == null || c.getName().isBlank()) {
            throw new BizException("优惠券名称不能为空");
        }
        if (c.getThresholdAmount() == null || c.getDiscountAmount() == null
                || c.getDiscountAmount().signum() <= 0) {
            throw new BizException("请设置正确的门槛与优惠金额");
        }
        if (c.getDiscountAmount().compareTo(c.getThresholdAmount()) >= 0) {
            throw new BizException("优惠金额不能大于等于门槛金额");
        }
        if (c.getValidStart() == null || c.getValidEnd() == null || !c.getValidStart().isBefore(c.getValidEnd())) {
            throw new BizException("有效期设置不正确");
        }
        if (c.getTotalCount() == null) {
            c.setTotalCount(-1);
        }
    }
}
