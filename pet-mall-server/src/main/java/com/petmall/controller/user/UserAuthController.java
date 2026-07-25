package com.petmall.controller.user;

import com.petmall.common.Result;
import com.petmall.entity.User;
import com.petmall.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user/auth")
@RequiredArgsConstructor
public class UserAuthController {

    private final UserService userService;

    public record RegisterReq(@NotBlank(message = "用户名不能为空") @Size(min = 3, max = 20, message = "用户名长度3-20位") String username,
                              @NotBlank(message = "密码不能为空") @Size(min = 6, max = 20, message = "密码长度6-20位") String password,
                              String nickname) {}

    public record LoginReq(@NotBlank(message = "用户名不能为空") String username,
                           @NotBlank(message = "密码不能为空") String password) {}

    public record PasswordReq(@NotBlank(message = "原密码不能为空") String oldPassword,
                              @NotBlank(message = "新密码不能为空") @Size(min = 6, max = 20, message = "新密码长度6-20位") String newPassword) {}

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterReq req) {
        userService.register(req.username(), req.password(), req.nickname());
        return Result.success();
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginReq req) {
        return Result.success(userService.login(req.username(), req.password(), false));
    }

    @GetMapping("/profile")
    public Result<User> profile() {
        return Result.success(userService.current());
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody User user) {
        userService.updateProfile(user);
        return Result.success();
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordReq req) {
        userService.changePassword(req.oldPassword(), req.newPassword());
        return Result.success();
    }
}
