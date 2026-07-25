package com.petmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petmall.common.BizException;
import com.petmall.common.UserContext;
import com.petmall.entity.Coupon;
import com.petmall.entity.UserCoupon;
import com.petmall.mapper.CouponMapper;
import com.petmall.mapper.UserCouponMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    /** 领取优惠券 */
    @Transactional
    public void receive(Long couponId) {
        Long userId = UserContext.getUserId();
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            throw new BizException("优惠券不存在或已停用");
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(coupon.getValidEnd())) {
            throw new BizException("优惠券已过有效期");
        }
        if (coupon.getTotalCount() != -1 && coupon.getReceivedCount() >= coupon.getTotalCount()) {
            throw new BizException("优惠券已被领完");
        }
        Long received = userCouponMapper.selectCount(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId).eq(UserCoupon::getCouponId, couponId));
        if (received > 0) {
            throw new BizException("您已领取过该优惠券");
        }
        UserCoupon uc = new UserCoupon();
        uc.setUserId(userId);
        uc.setCouponId(couponId);
        uc.setStatus(0);
        uc.setReceiveTime(now);
        userCouponMapper.insert(uc);
        coupon.setReceivedCount(coupon.getReceivedCount() + 1);
        couponMapper.updateById(coupon);
    }

    /** 我的优惠券，autoExpire 把过期未用的置为已过期 */
    public List<UserCoupon> myCoupons() {
        Long userId = UserContext.getUserId();
        List<UserCoupon> list = userCouponMapper.selectList(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId).orderByDesc(UserCoupon::getReceiveTime));
        LocalDateTime now = LocalDateTime.now();
        for (UserCoupon uc : list) {
            Coupon coupon = couponMapper.selectById(uc.getCouponId());
            uc.setCoupon(coupon);
            if (uc.getStatus() == 0 && coupon != null && now.isAfter(coupon.getValidEnd())) {
                uc.setStatus(2);
                userCouponMapper.updateById(uc);
            }
        }
        return list;
    }
}
