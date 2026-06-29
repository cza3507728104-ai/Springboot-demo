package com.example.orderdemo.controller;

import com.example.orderdemo.common.ApiResult;
import com.example.orderdemo.common.CurrentUser;
import com.example.orderdemo.entity.Order;
import com.example.orderdemo.service.OrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/create")
    public ApiResult<Long> create(@RequestBody Order order) {
        return ApiResult.ok(orderService.create(CurrentUser.id(), order.productId, order.quantity));
    }

    @GetMapping("/{id}")
    public ApiResult<Order> detail(@PathVariable Long id) {
        return ApiResult.ok(orderService.getById(id));
    }

    @GetMapping("/user/{userId}")
    public ApiResult<List<Order>> userOrders(@PathVariable Long userId) {
        return ApiResult.ok(orderService.listByUserId(userId));
    }

    @PostMapping("/{id}/cancel")
    public ApiResult<Boolean> cancel(@PathVariable Long id) {
        orderService.cancel(id);
        return ApiResult.ok(true);
    }
}
