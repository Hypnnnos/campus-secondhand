package com.campus.secondhand.controller;

import com.campus.secondhand.common.Result;
import com.campus.secondhand.dto.ReviewDTO;
import com.campus.secondhand.entity.Review;
import com.campus.secondhand.security.RequireRole;
import com.campus.secondhand.security.UserContext;
import com.campus.secondhand.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/reviews")
    @RequireRole({"USER", "MERCHANT"})
    public Result<Void> create(@Valid @RequestBody ReviewDTO dto) {
        reviewService.create(dto);
        return Result.ok();
    }

    @GetMapping("/merchant/reviews")
    @RequireRole("MERCHANT")
    public Result<List<Review>> merchantReviews() {
        return Result.ok(reviewService.merchantReviews(UserContext.userId()));
    }

    @GetMapping("/users/{id}/reviews")
    public Result<List<Review>> userReviews(@PathVariable Long id) {
        return Result.ok(reviewService.toUserReviews(id));
    }
}
