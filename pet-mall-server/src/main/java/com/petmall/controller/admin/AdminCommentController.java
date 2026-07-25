package com.petmall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petmall.common.Result;
import com.petmall.entity.Comment;
import com.petmall.entity.Product;
import com.petmall.entity.User;
import com.petmall.mapper.CommentMapper;
import com.petmall.mapper.ProductMapper;
import com.petmall.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/comment")
@RequiredArgsConstructor
public class AdminCommentController {

    private final CommentMapper commentMapper;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;

    @GetMapping("/page")
    public Result<Page<Comment>> page(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(required = false) Long productId) {
        Page<Comment> result = commentMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Comment>()
                        .eq(productId != null, Comment::getProductId, productId)
                        .orderByDesc(Comment::getCreateTime));
        for (Comment c : result.getRecords()) {
            User u = userMapper.selectById(c.getUserId());
            if (u != null) {
                c.setNickname(u.getNickname());
                c.setAvatar(u.getAvatar());
            }
            Product p = productMapper.selectById(c.getProductId());
            if (p != null) {
                c.setProductName(p.getName());
            }
        }
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        commentMapper.deleteById(id);
        return Result.success();
    }
}
