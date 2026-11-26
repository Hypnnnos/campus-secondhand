package com.campus.secondhand.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.secondhand.common.Result;
import com.campus.secondhand.dto.ProductDTO;
import com.campus.secondhand.dto.ProductQuery;
import com.campus.secondhand.entity.Product;
import com.campus.secondhand.entity.Review;
import com.campus.secondhand.security.RequireRole;
import com.campus.secondhand.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/products")
    public Result<IPage<Product>> page(ProductQuery query) {
        return Result.ok(productService.page(query));
    }

    @GetMapping("/products/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        return Result.ok(productService.detail(id));
    }

    @GetMapping("/products/{id}/reviews")
    public Result<List<Review>> reviews(@PathVariable Long id) {
        return Result.ok(productService.productReviews(id));
    }

    @GetMapping("/shops/{merchantId}")
    public Result<Map<String, Object>> shop(@PathVariable Long merchantId) {
        return Result.ok(productService.shop(merchantId));
    }

    @GetMapping("/merchant/products")
    @RequireRole("MERCHANT")
    public Result<IPage<Product>> merchantProducts(ProductQuery query) {
        return Result.ok(productService.merchantPage(query));
    }

    @PostMapping("/merchant/products")
    @RequireRole("MERCHANT")
    public Result<Long> create(@Valid @RequestBody ProductDTO dto) {
        return Result.ok(productService.save(dto));
    }

    @PutMapping("/merchant/products")
    @RequireRole("MERCHANT")
    public Result<Void> update(@Valid @RequestBody ProductDTO dto) {
        productService.update(dto);
        return Result.ok();
    }

    @DeleteMapping("/merchant/products/{id}")
    @RequireRole("MERCHANT")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.ok();
    }

    @PutMapping("/merchant/products/{id}/off")
    @RequireRole("MERCHANT")
    public Result<Void> offShelf(@PathVariable Long id) {
        productService.offShelf(id);
        return Result.ok();
    }

    @PutMapping("/merchant/products/{id}/on")
    @RequireRole("MERCHANT")
    public Result<Void> onShelf(@PathVariable Long id) {
        productService.onShelf(id);
        return Result.ok();
    }
}
