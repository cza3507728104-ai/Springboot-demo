package com.example.orderdemo.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.orderdemo.entity.User;
import com.example.orderdemo.mapper.UserMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class UserService {
    private final UserMapper userMapper;
    private final StringRedisTemplate redisTemplate;

    public UserService(UserMapper userMapper, StringRedisTemplate redisTemplate) {
        this.userMapper = userMapper;
        this.redisTemplate = redisTemplate;
    }

    public Long register(String username, String password) {
        User old = findByUsername(username);
        if (old != null) {
            throw new IllegalArgumentException("用户名已存在");
        }
        User user = new User();
        user.username = username;
        user.password = password;
        userMapper.insert(user);
        return user.id;
    }

    public String login(String username, String password) {
        User user = findByUsername(username);
        if (user == null || !user.password.equals(password)) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        String token = UUID.randomUUID().toString();
        // 登录成功后把 token 写入 Redis，后续请求由拦截器校验。
        redisTemplate.opsForValue().set("token:" + token, String.valueOf(user.id), 2, TimeUnit.HOURS);
        return token;
    }

    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    private User findByUsername(String username) {
        // username 有唯一索引，适合登录时按用户名快速查询。
        return userMapper.selectOne(new QueryWrapper<User>().eq("username", username));
    }
}
