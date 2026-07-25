package com.petmall.controller.admin;

import com.petmall.common.Result;
import com.petmall.entity.User;
import com.petmall.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final UserService userService;

    public record LoginReq(@NotBlank(message = "用户名不能为空") String username,
                           @NotBlank(message = "密码不能为空") String password) {}

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginReq req) {
        return Result.success(userService.login(req.username(), req.password(), true));
    }

    @GetMapping("/profile")
    public Result<User> profile() {
        return Result.success(userService.current());
    }
}
