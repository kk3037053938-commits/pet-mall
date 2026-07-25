package com.petmall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_coupon")
public class UserCoupon {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long couponId;
    /** 0未使用 1已使用 2已过期 */
    private Integer status;
    private Long orderId;
    private LocalDateTime receiveTime;
    private LocalDateTime useTime;

    @TableField(exist = false)
    private Coupon coupon;
}
