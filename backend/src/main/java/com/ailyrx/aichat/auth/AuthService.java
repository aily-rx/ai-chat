package com.ailyrx.aichat.auth;

import com.ailyrx.aichat.common.ErrorCodes;
import com.ailyrx.aichat.user.User;
import com.ailyrx.aichat.user.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserMapper userMapper,
            BCryptPasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResult login(String username, String password) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null
                || !Boolean.TRUE.equals(user.getEnabled())
                || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new AuthException(
                    ErrorCodes.AUTH_INVALID_CREDENTIALS,
                    HttpStatus.UNAUTHORIZED.value(),
                    "用户名或密码错误");
        }
        String token = jwtService.issue(user.getId(), user.getUsername(), user.getRole());
        return new LoginResult(token, user.getUsername(), user.getDisplayName(), user.getRole());
    }

    public record LoginResult(String token, String username, String displayName, String role) {
    }
}
