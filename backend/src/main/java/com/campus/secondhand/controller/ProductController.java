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

/**
 * 【文件职责】商品接口：公开搜索/详情、商家商品发布/编辑/上下架
 * 【所在层】接口层（Controller）
 * 【学习提示】重点看类上的注解、构造器注入，以及方法内部的 // 注释。
 */
@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /** 公开商品搜索：关键词、分类、价格区间、排序、分页。 */
    @GetMapping("/products")
    public Result<IPage<Product>> page(ProductQuery query) {
        return Result.ok(productService.page(query));
    }

    /** 公开商品详情：返回商品、图片、店铺信息。 */
    @GetMapping("/products/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        return Result.ok(productService.detail(id));
    }

    /** 公开商品评价列表。 */
    @GetMapping("/products/{id}/reviews")
    public Result<List<Review>> reviews(@PathVariable Long id) {
        return Result.ok(productService.productReviews(id));
    }

    /** 公开店铺主页：商家信息、在售商品、服务评价。 */
    @GetMapping("/shops/{merchantId}")
    public Result<Map<String, Object>> shop(@PathVariable Long merchantId) {
        return Result.ok(productService.shop(merchantId));
    }

    /** 商家自己的商品列表，支持按状态筛选（status=-1 查全部）。 */
    @GetMapping("/merchant/products")
    @RequireRole("MERCHANT")
    public Result<IPage<Product>> merchantProducts(ProductQuery query) {
        return Result.ok(productService.merchantPage(query));
    }

    /** 商家发布商品：发布后状态为0待审核。 */
    @PostMapping("/merchant/products")
    @RequireRole("MERCHANT")
    public Result<Long> create(@Valid @RequestBody ProductDTO dto) {
        return Result.ok(productService.save(dto));
    }

    /** 商家编辑商品：只能改自己的，修改后重新进入待审核。 */
    @PutMapping("/merchant/products")
    @RequireRole("MERCHANT")
    public Result<Void> update(@Valid @RequestBody ProductDTO dto) {
        productService.update(dto);
        return Result.ok();
    }

    /** 商家删除商品：逻辑删除，数据库只是 deleted=1。 */
    @DeleteMapping("/merchant/products/{id}")
    @RequireRole("MERCHANT")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.ok();
    }

    /** 商品下架：状态改为4，商城不再展示。 */
    @PutMapping("/merchant/products/{id}/off")
    @RequireRole("MERCHANT")
    public Result<Void> offShelf(@PathVariable Long id) {
        productService.offShelf(id);
        return Result.ok();
    }

    /** 商品重新上架：只有已下架状态才能重新上架。 */
    @PutMapping("/merchant/products/{id}/on")
    @RequireRole("MERCHANT")
    public Result<Void> onShelf(@PathVariable Long id) {
        productService.onShelf(id);
        return Result.ok();
    }
}
