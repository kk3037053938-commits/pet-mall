package com.petmall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("banner")
public class Banner {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String image;
    /** 点击跳转的商品ID，可为空 */
    private Long productId;
    private Integer sort;
    /** 0隐藏 1显示 */
    private Integer status;
    private LocalDateTime createTime;
}
