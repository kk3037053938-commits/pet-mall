package com.petmall.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petmall.common.BizException;
import com.petmall.common.Result;
import com.petmall.common.UserContext;
import com.petmall.entity.Comment;
import com.petmall.entity.OrderItem;
import com.petmall.entity.OrderInfo;
import com.petmall.entity.User;
import com.petmall.mapper.CommentMapper;
import com.petmall.mapper.OrderInfoMapper;
import com.petmall.mapper.OrderItemMapper;
import com.petmall.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentMapper commentMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderInfoMapper orderInfoMapper;
    private final UserMapper userMapper;

    /** 对已完成订单的订单项评价 */
    @PostMapping
    public Result<Void> add(@RequestBody Comment comment) {
        Long userId = UserContext.getUserId();
        if (comment.getOrderItemId() == null || comment.getContent() == null || comment.getContent().isBlank()) {
            throw new BizException("评价内容不能为空");
        }
        if (comment.getScore() == null || comment.getScore() < 1 || comment.getScore() > 5) {
            throw new BizException("评分必须为1-5星");
        }
        OrderItem item = orderItemMapper.selectById(comment.getOrderItemId());
        if (item == null) {
            throw new BizException("订单项不存在");
        }
        OrderInfo order = orderInfoMapper.selectById(item.getOrderId());
        if (order == null || !order.getUserId().equals(userId) || order.getStatus() != 3) {
            throw new BizException("仅已完成订单可以评价");
        }
        if (item.getCommented() == 1) {
            throw new BizException("该商品已评价过");
        }
        comment.setId(null);
        comment.setUserId(userId);
        comment.setProductId(item.getProductId());
        commentMapper.insert(comment);
        item.setCommented(1);
        orderItemMapper.updateById(item);
        return Result.success();
    }

    /** 商品评价列表（公开） */
    @GetMapping("/product/{productId}")
    public Result<Page<Comment>> byProduct(@PathVariable Long productId,
                                           @RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        Page<Comment> result = commentMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getProductId, productId)
                        .orderByDesc(Comment::getCreateTime));
        fillUser(result.getRecords());
        return Result.success(result);
    }

    private void fillUser(List<Comment> list) {
        for (Comment c : list) {
            User u = userMapper.selectById(c.getUserId());
            if (u != null) {
                c.setNickname(u.getNickname());
                c.setAvatar(u.getAvatar());
            }
        }
    }
}
