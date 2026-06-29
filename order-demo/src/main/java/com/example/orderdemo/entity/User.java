package com.example.orderdemo.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("user")
public class User {
    public Long id;
    public String username;
    public String password;
    public LocalDateTime createTime;
}
