package com.petmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petmall.common.BizException;
import com.petmall.common.UserContext;
import com.petmall.entity.CartItem;
import com.petmall.entity.Product;
import com.petmall.mapper.CartItemMapper;
import com.petmall.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;

    public List<CartItem> myList() {
        List<CartItem> list = cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, UserContext.getUserId())
                .orderByDesc(CartItem::getCreateTime));
        for (CartItem item : list) {
            item.setProduct(productMapper.selectById(item.getProductId()));
        }
        return list;
    }

    public void add(Long productId, Integer quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null || product.getStatus() != 1) {
            throw new BizException("商品不存在或已下架");
        }
        if (product.getStock() < quantity) {
            throw new BizException("库存不足");
        }
        Long userId = UserContext.getUserId();
        CartItem exist = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId).eq(CartItem::getProductId, productId));
        if (exist != null) {
            int newQty = exist.getQuantity() + quantity;
            if (newQty > product.getStock()) {
                throw new BizException("库存不足");
            }
            exist.setQuantity(newQty);
            exist.setUpdateTime(LocalDateTime.now());
            cartItemMapper.updateById(exist);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setQuantity(quantity);
            item.setChecked(1);
            cartItemMapper.insert(item);
        }
    }

    public void update(Long id, Integer quantity, Integer checked) {
        CartItem item = getOwn(id);
        if (quantity != null) {
            if (quantity < 1) {
                throw new BizException("数量至少为1");
            }
            Product product = productMapper.selectById(item.getProductId());
            if (product != null && quantity > product.getStock()) {
                throw new BizException("库存不足");
            }
            item.setQuantity(quantity);
        }
        if (checked != null) {
            item.setChecked(checked);
        }
        item.setUpdateTime(LocalDateTime.now());
        cartItemMapper.updateById(item);
    }

    public void checkAll(Integer checked) {
        List<CartItem> list = cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, UserContext.getUserId()));
        for (CartItem item : list) {
            item.setChecked(checked);
            cartItemMapper.updateById(item);
        }
    }

    public void delete(Long id) {
        getOwn(id);
        cartItemMapper.deleteById(id);
    }

    public CartItem getOwn(Long id) {
        CartItem item = cartItemMapper.selectById(id);
        if (item == null || !item.getUserId().equals(UserContext.getUserId())) {
            throw new BizException("购物车记录不存在");
        }
        return item;
    }
}
