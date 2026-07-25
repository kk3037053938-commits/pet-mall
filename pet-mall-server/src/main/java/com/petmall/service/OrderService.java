package com.petmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petmall.common.BizException;
import com.petmall.common.UserContext;
import com.petmall.entity.*;
import com.petmall.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderInfoMapper orderInfoMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;
    private final AddressMapper addressMapper;
    private final UserCouponMapper userCouponMapper;
    private final CouponMapper couponMapper;

    /** 从购物车选中项创建订单 */
    @Transactional
    public OrderInfo create(Long addressId, Long userCouponId, String remark) {
        Long userId = UserContext.getUserId();
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BizException("收货地址无效");
        }
        List<CartItem> cartItems = cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId).eq(CartItem::getChecked, 1));
        if (cartItems.isEmpty()) {
            throw new BizException("请先勾选要结算的商品");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cartItems) {
            Product p = productMapper.selectById(ci.getProductId());
            if (p == null || p.getStatus() != 1) {
                throw new BizException("存在已下架商品，请移除后再结算");
            }
            if (p.getStock() < ci.getQuantity()) {
                throw new BizException("商品【" + p.getName() + "】库存不足");
            }
            ci.setProduct(p);
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
        }

        // 优惠券校验
        BigDecimal discount = BigDecimal.ZERO;
        UserCoupon userCoupon = null;
        if (userCouponId != null) {
            userCoupon = userCouponMapper.selectById(userCouponId);
            if (userCoupon == null || !userCoupon.getUserId().equals(userId) || userCoupon.getStatus() != 0) {
                throw new BizException("优惠券不可用");
            }
            Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
            LocalDateTime now = LocalDateTime.now();
            if (coupon == null || now.isBefore(coupon.getValidStart()) || now.isAfter(coupon.getValidEnd())) {
                throw new BizException("优惠券不在有效期内");
            }
            if (total.compareTo(coupon.getThresholdAmount()) < 0) {
                throw new BizException("未满足优惠券使用门槛");
            }
            discount = coupon.getDiscountAmount();
            userCoupon.setCoupon(coupon);
        }

        BigDecimal payAmount = total.subtract(discount);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            payAmount = BigDecimal.ZERO;
        }

        OrderInfo order = new OrderInfo();
        order.setOrderNo(genOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setDiscountAmount(discount);
        order.setPayAmount(payAmount);
        order.setStatus(0);
        order.setReceiverName(address.getReceiver());
        order.setReceiverPhone(address.getPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
        order.setUserCouponId(userCouponId);
        order.setRemark(remark);
        orderInfoMapper.insert(order);

        for (CartItem ci : cartItems) {
            Product p = ci.getProduct();
            OrderItem oi = new OrderItem();
            oi.setOrderId(order.getId());
            oi.setProductId(p.getId());
            oi.setProductName(p.getName());
            oi.setProductImage(p.getMainImage());
            oi.setPrice(p.getPrice());
            oi.setQuantity(ci.getQuantity());
            oi.setTotalPrice(p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
            oi.setCommented(0);
            orderItemMapper.insert(oi);
            // 扣库存、加销量
            p.setStock(p.getStock() - ci.getQuantity());
            p.setSales(p.getSales() + ci.getQuantity());
            productMapper.updateById(p);
            // 移除购物车
            cartItemMapper.deleteById(ci.getId());
        }

        // 标记优惠券已使用
        if (userCoupon != null) {
            userCoupon.setStatus(1);
            userCoupon.setUseTime(LocalDateTime.now());
            userCoupon.setOrderId(order.getId());
            userCouponMapper.updateById(userCoupon);
        }
        order.setItems(orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())));
        return order;
    }

    @Transactional
    public void pay(String orderNo) {
        OrderInfo order = getOwnByNo(orderNo);
        if (order.getStatus() != 0) {
            throw new BizException("订单状态不正确");
        }
        order.setStatus(1);
        order.setPayType("模拟支付");
        order.setPayTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
    }

    @Transactional
    public void cancel(String orderNo) {
        OrderInfo order = getOwnByNo(orderNo);
        if (order.getStatus() != 0) {
            throw new BizException("仅待付款订单可以取消");
        }
        order.setStatus(4);
        order.setUpdateTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
        restoreStockAndCoupon(order);
    }

    @Transactional
    public void confirm(String orderNo) {
        OrderInfo order = getOwnByNo(orderNo);
        if (order.getStatus() != 2) {
            throw new BizException("订单状态不正确");
        }
        order.setStatus(3);
        order.setUpdateTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
    }

    @Transactional
    public void ship(Long orderId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BizException("仅待发货订单可以发货");
        }
        order.setStatus(2);
        order.setUpdateTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
    }

    /** 取消订单回补库存、销量与优惠券 */
    private void restoreStockAndCoupon(OrderInfo order) {
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
        for (OrderItem oi : items) {
            Product p = productMapper.selectById(oi.getProductId());
            if (p != null) {
                p.setStock(p.getStock() + oi.getQuantity());
                p.setSales(Math.max(0, p.getSales() - oi.getQuantity()));
                productMapper.updateById(p);
            }
        }
        if (order.getUserCouponId() != null) {
            UserCoupon uc = userCouponMapper.selectById(order.getUserCouponId());
            if (uc != null && uc.getStatus() == 1) {
                uc.setStatus(0);
                uc.setUseTime(null);
                uc.setOrderId(null);
                userCouponMapper.updateById(uc);
            }
        }
    }

    public Page<OrderInfo> myPage(int page, int size, Integer status) {
        Page<OrderInfo> p = new Page<>(page, size);
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getUserId, UserContext.getUserId())
                .eq(status != null, OrderInfo::getStatus, status)
                .orderByDesc(OrderInfo::getCreateTime);
        Page<OrderInfo> result = orderInfoMapper.selectPage(p, wrapper);
        for (OrderInfo order : result.getRecords()) {
            order.setItems(orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())));
        }
        return result;
    }

    public OrderInfo myDetail(String orderNo) {
        OrderInfo order = getOwnByNo(orderNo);
        order.setItems(orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())));
        return order;
    }

    private OrderInfo getOwnByNo(String orderNo) {
        OrderInfo order = orderInfoMapper.selectOne(
                new LambdaQueryWrapper<OrderInfo>().eq(OrderInfo::getOrderNo, orderNo));
        if (order == null || !order.getUserId().equals(UserContext.getUserId())) {
            throw new BizException("订单不存在");
        }
        return order;
    }

    private String genOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return time + String.format("%06d", ThreadLocalRandom.current().nextInt(1000000));
    }
}
