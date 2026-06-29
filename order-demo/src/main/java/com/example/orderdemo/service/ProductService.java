package com.example.orderdemo.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.orderdemo.entity.Product;
import com.example.orderdemo.mapper.ProductMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ProductService {
    private final ProductMapper productMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public ProductService(ProductMapper productMapper, StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.productMapper = productMapper;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public List<Product> list() {
        return productMapper.selectList(null);
    }

    public Product detail(Long id) {
        String key = "product:detail:" + id;
        // 先查 Redis 缓存，命中则不访问 MySQL。
        String json = redisTemplate.opsForValue().get(key);
        if (json != null) {
            return read(json);
        }
        Product product = productMapper.selectById(id);
        if (product != null) {
            // 缓存未命中时回源 MySQL，并把结果写回 Redis。
            redisTemplate.opsForValue().set(key, write(product), 10, TimeUnit.MINUTES);
        }
        return product;
    }

    public Integer stock(Long id) {
        Product product = productMapper.selectById(id);
        return product == null ? 0 : product.stock;
    }

    private Product read(String json) {
        try {
            return objectMapper.readValue(json, Product.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("商品缓存解析失败", e);
        }
    }

    private String write(Product product) {
        try {
            return objectMapper.writeValueAsString(product);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("商品缓存写入失败", e);
        }
    }
}
