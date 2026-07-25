package com.petmall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("coupon")
public class Coupon {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    /** 满减门槛金额 */
    private BigDecimal thresholdAmount;
    /** 立减金额 */
    private BigDecimal discountAmount;
    /** 发放总量，-1 不限量 */
    private Integer totalCount;
    private Integer receivedCount;
    private LocalDateTime validStart;
    private LocalDateTime validEnd;
    /** 0停用 1启用 */
    private Integer status;
    private LocalDateTime createTime;
}
