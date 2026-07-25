package com.petmall.controller.admin;

import com.petmall.common.Result;
import com.petmall.entity.Product;
import com.petmall.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {

    private final StatsService statsService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.success(statsService.overview());
    }

    @GetMapping("/sales-trend")
    public Result<Map<String, Object>> salesTrend(@RequestParam(defaultValue = "7") int days) {
        return Result.success(statsService.salesTrend(days));
    }

    @GetMapping("/hot-products")
    public Result<List<Product>> hotProducts() {
        return Result.success(statsService.hotProducts());
    }

    @GetMapping("/category-ratio")
    public Result<List<Map<String, Object>>> categoryRatio() {
        return Result.success(statsService.categoryRatio());
    }
}
