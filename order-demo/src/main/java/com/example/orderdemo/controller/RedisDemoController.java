package com.example.orderdemo.controller;

import com.example.orderdemo.common.ApiResult;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/redis")
public class RedisDemoController {
    private final StringRedisTemplate redisTemplate;

    public RedisDemoController(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @PostMapping("/demo")
    public ApiResult<Map<String, Object>> demo() {
        // 演示 Redis 常见五种数据结构：String、Hash、List、Set、ZSet。
        redisTemplate.opsForValue().set("demo:string", "token-value");
        redisTemplate.opsForHash().put("demo:hash", "name", "product");
        redisTemplate.opsForList().leftPush("demo:list", "create-order");
        redisTemplate.opsForSet().add("demo:set", "favorite-product-1");
        redisTemplate.opsForZSet().add("demo:zset", "product-1", 99);

        Map<Object, Object> hash = redisTemplate.opsForHash().entries("demo:hash");
        Set<String> set = redisTemplate.opsForSet().members("demo:set");
        return ApiResult.ok(Map.of(
                "string", redisTemplate.opsForValue().get("demo:string"),
                "hash", hash,
                "list", redisTemplate.opsForList().range("demo:list", 0, -1),
                "set", set == null ? Set.of() : set,
                "zset", redisTemplate.opsForZSet().reverseRange("demo:zset", 0, -1)
        ));
    }
}
