package com.petmall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petmall.common.BizException;
import com.petmall.common.Result;
import com.petmall.entity.Category;
import com.petmall.entity.Product;
import com.petmall.mapper.CategoryMapper;
import com.petmall.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/product")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;

    @GetMapping("/page")
    public Result<Page<Product>> page(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(required = false) Long categoryId,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Integer status) {
        Page<Product> result = productMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Product>()
                        .eq(categoryId != null, Product::getCategoryId, categoryId)
                        .eq(status != null, Product::getStatus, status)
                        .like(keyword != null && !keyword.isBlank(), Product::getName, keyword)
                        .orderByDesc(Product::getCreateTime));
        Map<Long, String> catMap = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        for (Product p : result.getRecords()) {
            p.setCategoryName(catMap.getOrDefault(p.getCategoryId(), ""));
        }
        return Result.success(result);
    }

    @PostMapping
    public Result<Void> add(@RequestBody Product product) {
        validate(product);
        product.setId(null);
        product.setSales(0);
        product.setStatus(product.getStatus() == null ? 1 : product.getStatus());
        productMapper.insert(product);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Product product) {
        validate(product);
        Product exist = productMapper.selectById(id);
        if (exist == null) {
            throw new BizException("商品不存在");
        }
        product.setId(id);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.updateById(product);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException("商品不存在");
        }
        product.setStatus(body.getOrDefault("status", product.getStatus() == 1 ? 0 : 1));
        product.setUpdateTime(LocalDateTime.now());
        productMapper.updateById(product);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        productMapper.deleteById(id);
        return Result.success();
    }

    private void validate(Product p) {
        if (p.getName() == null || p.getName().isBlank()) {
            throw new BizException("商品名称不能为空");
        }
        if (p.getCategoryId() == null) {
            throw new BizException("请选择商品分类");
        }
        if (p.getPrice() == null || p.getPrice().signum() < 0) {
            throw new BizException("价格不正确");
        }
        if (p.getStock() == null || p.getStock() < 0) {
            throw new BizException("库存不正确");
        }
        if (p.getMainImage() == null || p.getMainImage().isBlank()) {
            throw new BizException("请上传商品主图");
        }
    }
}
