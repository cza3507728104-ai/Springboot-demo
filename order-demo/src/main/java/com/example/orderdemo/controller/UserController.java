package com.example.orderdemo.controller;

import com.example.orderdemo.common.ApiResult;
import com.example.orderdemo.common.CurrentUser;
import com.example.orderdemo.entity.User;
import com.example.orderdemo.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ApiResult<Long> register(@RequestBody User user) {
        return ApiResult.ok(userService.register(user.username, user.password));
    }

    @PostMapping("/login")
    public ApiResult<String> login(@RequestBody User user) {
        return ApiResult.ok(userService.login(user.username, user.password));
    }

    @GetMapping("/info")
    public ApiResult<User> info() {
        return ApiResult.ok(userService.getById(CurrentUser.id()));
    }
}
