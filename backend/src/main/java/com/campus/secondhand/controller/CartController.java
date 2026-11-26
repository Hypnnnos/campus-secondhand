package com.campus.secondhand.controller;

import com.campus.secondhand.common.Result;
import com.campus.secondhand.dto.CartAddDTO;
import com.campus.secondhand.security.RequireRole;
import com.campus.secondhand.service.CartService;
import com.campus.secondhand.vo.CartVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@RequireRole({"USER", "MERCHANT"})
public class CartController {

    private final CartService cartService;

    @GetMapping
    public Result<List<CartVO>> list() {
        return Result.ok(cartService.list());
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody CartAddDTO dto) {
        cartService.add(dto);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestParam Integer quantity) {
        cartService.updateQuantity(id, quantity);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        cartService.remove(id);
        return Result.ok();
    }

    @DeleteMapping
    public Result<Void> clear() {
        cartService.clear();
        return Result.ok();
    }

    @GetMapping("/count")
    public Result<Long> count() {
        return Result.ok(cartService.count());
    }
}
