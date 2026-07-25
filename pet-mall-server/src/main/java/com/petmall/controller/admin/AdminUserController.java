package com.petmall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petmall.common.BizException;
import com.petmall.common.Result;
import com.petmall.entity.User;
import com.petmall.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserMapper userMapper;

    @GetMapping("/page")
    public Result<Page<User>> page(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) String keyword) {
        return Result.success(userMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<User>()
                        .eq(User::getRole, 0)
                        .and(keyword != null && !keyword.isBlank(),
                                w -> w.like(User::getUsername, keyword).or().like(User::getNickname, keyword))
                        .orderByDesc(User::getCreateTime)));
    }

    /** 启用/禁用 */
    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        User user = userMapper.selectById(id);
        if (user == null || user.getRole() != 0) {
            throw new BizException("用户不存在");
        }
        Integer status = body.get("status");
        user.setStatus(status != null ? status : (user.getStatus() == 0 ? 1 : 0));
        userMapper.updateById(user);
        return Result.success();
    }
}
