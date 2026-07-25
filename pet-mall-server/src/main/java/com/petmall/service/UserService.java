package com.petmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petmall.common.BizException;
import com.petmall.common.JwtUtil;
import com.petmall.common.UserContext;
import com.petmall.entity.User;
import com.petmall.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public void register(String username, String password, String nickname) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (count > 0) {
            throw new BizException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));
        user.setNickname(nickname == null || nickname.isBlank() ? username : nickname);
        user.setAvatar("/uploads/seed/avatar-default.svg");
        user.setRole(UserContext.ROLE_USER);
        user.setStatus(0);
        user.setGender(0);
        userMapper.insert(user);
    }

    public Map<String, Object> login(String username, String password, boolean needAdmin) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null || !encoder.matches(password, user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new BizException("账号已被禁用，请联系管理员");
        }
        if (needAdmin && (user.getRole() == null || user.getRole() != UserContext.ROLE_ADMIN)) {
            throw new BizException("该账号不是管理员");
        }
        String token = jwtUtil.createToken(user.getId(), user.getRole());
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("user", user);
        return map;
    }

    public User current() {
        User user = userMapper.selectById(UserContext.getUserId());
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return user;
    }

    public void updateProfile(User dto) {
        User user = current();
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setGender(dto.getGender());
        if (dto.getAvatar() != null && !dto.getAvatar().isBlank()) {
            user.setAvatar(dto.getAvatar());
        }
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    public void changePassword(String oldPassword, String newPassword) {
        User user = current();
        if (!encoder.matches(oldPassword, user.getPassword())) {
            throw new BizException("原密码错误");
        }
        user.setPassword(encoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    public String encode(String raw) {
        return encoder.encode(raw);
    }
}
