package com.petmall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("order_info")
public class OrderInfo {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    /** 商品总金额 */
    private BigDecimal totalAmount;
    /** 优惠金额 */
    private BigDecimal discountAmount;
    /** 实付金额 */
    private BigDecimal payAmount;
    /** 0待付款 1待发货 2待收货 3已完成 4已取消 */
    private Integer status;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private Long userCouponId;
    private String payType;
    private LocalDateTime payTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private List<OrderItem> items;
    @TableField(exist = false)
    private String username;
    @TableField(exist = false)
    private String nickname;
}
