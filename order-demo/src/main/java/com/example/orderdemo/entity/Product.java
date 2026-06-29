package com.example.orderdemo.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("product")
public class Product {
    public Long id;
    public String name;
    public BigDecimal price;
    public Integer stock;
    public LocalDateTime createTime;
}
