package com.suitime.kitchen.service;

import com.suitime.kitchen.common.BusinessException;
import com.suitime.kitchen.dto.AuthDtos;
import com.suitime.kitchen.entity.User;
import com.suitime.kitchen.mapper.AuthMapper;
import jakarta.annotation.PostConstruct;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String DEFAULT_PHONE = "13800000000";
    private static final String DEFAULT_PASSWORD = "suitime123";
    private static final String WECHAT_PROVIDER = "wechat";

    private final AuthMapper authMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final Map<String, Long> tokenIndex = new ConcurrentHashMap<>();

    public AuthService(AuthMapper authMapper) {
        this.authMapper = authMapper;
    }

    @PostConstruct
    public void initDefaultUser() {
        if (authMapper.selectUserByPhone(DEFAULT_PHONE) != null) {
            return;
        }
        User user = new User();
        user.setPhone(DEFAULT_PHONE);
        user.setNickname("岁时主厨");
        user.setAvatarUrl("");
        user.setPasswordHash(passwordEncoder.encode(DEFAULT_PASSWORD));
        authMapper.insertUser(user);
    }

    @Transactional
    public AuthDtos.AuthResp register(AuthDtos.RegisterReq req) {
        String phone = clean(req.getPhone());
        if (authMapper.selectUserByPhone(phone) != null) {
            throw new BusinessException("手机号已注册");
        }
        User user = new User();
        user.setPhone(phone);
        user.setNickname(limit(clean(req.getNickname()), 30, "岁时用户"));
        user.setAvatarUrl("");
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        authMapper.insertUser(user);
        return issueToken(user);
    }

    public AuthDtos.AuthResp login(AuthDtos.LoginReq req) {
        User user = authMapper.selectUserByPhone(clean(req.getPhone()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("账号或密码不正确");
        }
        return issueToken(user);
    }

    public User currentUser(String token) {
        Long id = tokenIndex.get(cleanToken(token));
        if (id == null) {
            throw new BusinessException("请先登录");
        }
        User user = authMapper.selectUserById(id);
        if (user == null) {
            throw new BusinessException("请先登录");
        }
        return user;
    }

    public User getUser(Long id) {
        return authMapper.selectUserById(id);
    }

    @Transactional
    public User bindWechat(String token, String openid) {
        User user = currentUser(token);
        String value = clean(openid);
        if (value.isBlank()) {
            throw new BusinessException("OpenID 不能为空");
        }
        Long boundUserId = authMapper.selectIdentityUserId(WECHAT_PROVIDER, value);
        if (boundUserId != null && !boundUserId.equals(user.getId())) {
            throw new BusinessException("该微信已绑定其他账号");
        }
        authMapper.insertIdentity(user.getId(), WECHAT_PROVIDER, value);
        return user;
    }

    public User resolveByOpenid(String openid) {
        Long userId = authMapper.selectIdentityUserId(WECHAT_PROVIDER, clean(openid));
        return userId == null ? null : authMapper.selectUserById(userId);
    }

    public void updateCurrentKitchen(Long userId, Long kitchenId) {
        authMapper.updateCurrentKitchen(userId, kitchenId);
    }

    private AuthDtos.AuthResp issueToken(User user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenIndex.put(token, user.getId());
        return new AuthDtos.AuthResp(token, user);
    }

    private String cleanToken(String token) {
        String value = clean(token);
        if (value.startsWith("Bearer ")) {
            return value.substring(7).trim();
        }
        return value;
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private String limit(String value, int maxLength, String fallback) {
        String text = value.isBlank() ? fallback : value;
        return text.length() > maxLength ? text.substring(0, maxLength) : text;
    }
}
