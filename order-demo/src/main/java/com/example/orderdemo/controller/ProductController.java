package com.example.orderdemo.controller;

import com.example.orderdemo.common.ApiResult;
import com.example.orderdemo.entity.Product;
import com.example.orderdemo.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/product")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/list")
    public ApiResult<List<Product>> list() {
        return ApiResult.ok(productService.list());
    }

    @GetMapping("/{id}")
    public ApiResult<Product> detail(@PathVariable Long id) {
        return ApiResult.ok(productService.detail(id));
    }

    @GetMapping("/{id}/stock")
    public ApiResult<Integer> stock(@PathVariable Long id) {
        return ApiResult.ok(productService.stock(id));
    }
}
