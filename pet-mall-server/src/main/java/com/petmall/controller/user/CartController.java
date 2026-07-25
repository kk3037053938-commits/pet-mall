package com.petmall.controller.user;

import com.petmall.common.Result;
import com.petmall.entity.CartItem;
import com.petmall.service.CartService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    public record AddReq(@NotNull(message = "商品ID不能为空") Long productId,
                         @NotNull @Min(value = 1, message = "数量至少为1") Integer quantity) {}

    @GetMapping("/list")
    public Result<List<CartItem>> list() {
        return Result.success(cartService.myList());
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody AddReq req) {
        cartService.add(req.productId(), req.quantity());
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        cartService.update(id, body.get("quantity"), body.get("checked"));
        return Result.success();
    }

    @PutMapping("/check-all")
    public Result<Void> checkAll(@RequestBody Map<String, Integer> body) {
        cartService.checkAll(body.getOrDefault("checked", 1));
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        cartService.delete(id);
        return Result.success();
    }
}
