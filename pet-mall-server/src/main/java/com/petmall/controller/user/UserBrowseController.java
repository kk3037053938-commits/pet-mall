package com.petmall.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petmall.common.Result;
import com.petmall.entity.*;
import com.petmall.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户端公开浏览：分类、商品、轮播、公告
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserBrowseController {

    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final BannerMapper bannerMapper;
    private final NoticeMapper noticeMapper;

    @GetMapping("/category/list")
    public Result<List<Category>> categories() {
        return Result.success(categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1).orderByAsc(Category::getSort)));
    }

    @GetMapping("/product/page")
    public Result<Page<Product>> productPage(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "12") int size,
                                             @RequestParam(required = false) Long categoryId,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false, defaultValue = "default") String sort) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .eq(categoryId != null, Product::getCategoryId, categoryId)
                .and(keyword != null && !keyword.isBlank(),
                        w -> w.like(Product::getName, keyword).or().like(Product::getSubtitle, keyword));
        switch (sort) {
            case "sales" -> wrapper.orderByDesc(Product::getSales);
            case "priceAsc" -> wrapper.orderByAsc(Product::getPrice);
            case "priceDesc" -> wrapper.orderByDesc(Product::getPrice);
            default -> wrapper.orderByDesc(Product::getCreateTime);
        }
        Page<Product> result = productMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.success(result);
    }

    @GetMapping("/product/hot")
    public Result<List<Product>> hot() {
        return Result.success(productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1).orderByDesc(Product::getSales).last("LIMIT 8")));
    }

    @GetMapping("/product/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        Product product = productMapper.selectById(id);
        if (product != null) {
            Category c = categoryMapper.selectById(product.getCategoryId());
            product.setCategoryName(c != null ? c.getName() : "");
        }
        return Result.success(product);
    }

    @GetMapping("/banner/list")
    public Result<List<Banner>> banners() {
        return Result.success(bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1).orderByAsc(Banner::getSort)));
    }

    @GetMapping("/notice/list")
    public Result<List<Notice>> notices() {
        return Result.success(noticeMapper.selectList(new LambdaQueryWrapper<Notice>()
                .eq(Notice::getStatus, 1).orderByDesc(Notice::getCreateTime)));
    }
}
