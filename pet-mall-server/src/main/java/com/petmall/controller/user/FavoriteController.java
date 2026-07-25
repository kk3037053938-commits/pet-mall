package com.petmall.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petmall.common.Result;
import com.petmall.common.UserContext;
import com.petmall.entity.Favorite;
import com.petmall.mapper.FavoriteMapper;
import com.petmall.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteMapper favoriteMapper;
    private final ProductMapper productMapper;

    /** 收藏/取消收藏切换，返回当前是否已收藏 */
    @PostMapping("/toggle/{productId}")
    public Result<Boolean> toggle(@PathVariable Long productId) {
        Long userId = UserContext.getUserId();
        Favorite exist = favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).eq(Favorite::getProductId, productId));
        if (exist != null) {
            favoriteMapper.deleteById(exist.getId());
            return Result.success(false);
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favoriteMapper.insert(favorite);
        return Result.success(true);
    }

    @GetMapping("/check/{productId}")
    public Result<Boolean> check(@PathVariable Long productId) {
        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, UserContext.getUserId())
                .eq(Favorite::getProductId, productId));
        return Result.success(count > 0);
    }

    @GetMapping("/page")
    public Result<Page<Favorite>> page(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "12") int size) {
        Page<Favorite> result = favoriteMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, UserContext.getUserId())
                        .orderByDesc(Favorite::getCreateTime));
        for (Favorite f : result.getRecords()) {
            f.setProduct(productMapper.selectById(f.getProductId()));
        }
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getId, id).eq(Favorite::getUserId, UserContext.getUserId()));
        return Result.success();
    }
}
