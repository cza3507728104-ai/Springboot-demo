package com.example.orderdemo.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("orders")
public class Order {
    public Long id;
    public Long userId;
    public Long productId;
    public Integer quantity;
    public BigDecimal totalPrice;
    public String status;
    public LocalDateTime createTime;
}
