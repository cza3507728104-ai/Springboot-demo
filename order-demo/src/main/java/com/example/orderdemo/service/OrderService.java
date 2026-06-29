package com.example.orderdemo.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.orderdemo.entity.Order;
import com.example.orderdemo.entity.Product;
import com.example.orderdemo.mapper.OrderMapper;
import com.example.orderdemo.mapper.ProductMapper;
import com.example.orderdemo.mq.OrderProducer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class OrderService {
    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final StringRedisTemplate redisTemplate;
    private final OrderProducer orderProducer;

    public OrderService(OrderMapper orderMapper, ProductMapper productMapper, StringRedisTemplate redisTemplate, OrderProducer orderProducer) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
        this.redisTemplate = redisTemplate;
        this.orderProducer = orderProducer;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(Long userId, Long productId, Integer quantity) {
        String lockKey = "lock:product:" + productId;
        String lockValue = UUID.randomUUID().toString();
        // 使用 Redis SETNX 思想加锁，避免同一商品并发下单导致超卖。
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, 10, TimeUnit.SECONDS);
        if (!Boolean.TRUE.equals(locked)) {
            throw new IllegalStateException("商品正在下单，请稍后再试");
        }

        try {
            Product product = productMapper.selectById(productId);
            if (product == null || quantity == null || quantity <= 0) {
                throw new IllegalArgumentException("商品或数量错误");
            }
            // 扣库存和创建订单在同一个事务中，失败会一起回滚。
            int updated = productMapper.deductStock(productId, quantity);
            if (updated == 0) {
                throw new IllegalStateException("库存不足");
            }

            Order order = new Order();
            order.userId = userId;
            order.productId = productId;
            order.quantity = quantity;
            order.totalPrice = product.price.multiply(BigDecimal.valueOf(quantity));
            order.status = "CREATED";
            orderMapper.insert(order);

            // 库存变化后删除商品缓存，下次查询再从数据库刷新。
            redisTemplate.delete("product:detail:" + productId);
            // 事务提交后再发消息，避免数据库回滚但消息已经发出的情况。
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    orderProducer.sendOrderCreated(order.id);
                }
            });
            return order.id;
        } finally {
            String value = redisTemplate.opsForValue().get(lockKey);
            // 只删除自己加的锁，避免误删其他请求的锁。
            if (lockValue.equals(value)) {
                redisTemplate.delete(lockKey);
            }
        }
    }

    public Order getById(Long id) {
        return orderMapper.selectById(id);
    }

    public List<Order> listByUserId(Long userId) {
        return orderMapper.selectList(new QueryWrapper<Order>().eq("user_id", userId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null || !"CREATED".equals(order.status)) {
            throw new IllegalArgumentException("订单不可取消");
        }
        order.status = "CANCELED";
        orderMapper.updateById(order);
    }
}
