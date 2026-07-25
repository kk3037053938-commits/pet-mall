package com.petmall.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petmall.common.BizException;
import com.petmall.common.Result;
import com.petmall.common.UserContext;
import com.petmall.entity.Address;
import com.petmall.mapper.AddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressMapper addressMapper;

    @GetMapping("/list")
    public Result<List<Address>> list() {
        return Result.success(addressMapper.selectList(new LambdaQueryWrapper<Address>()
                .eq(Address::getUserId, UserContext.getUserId())
                .orderByDesc(Address::getIsDefault).orderByDesc(Address::getCreateTime)));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Address address) {
        validate(address);
        address.setId(null);
        address.setUserId(UserContext.getUserId());
        handleDefault(address);
        addressMapper.insert(address);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Address address) {
        validate(address);
        Address exist = getOwn(id);
        address.setId(exist.getId());
        address.setUserId(exist.getUserId());
        handleDefault(address);
        addressMapper.updateById(address);
        return Result.success();
    }

    @PutMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable Long id) {
        Address exist = getOwn(id);
        clearDefault();
        exist.setIsDefault(1);
        addressMapper.updateById(exist);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        getOwn(id);
        addressMapper.deleteById(id);
        return Result.success();
    }

    private void validate(Address a) {
        if (a.getReceiver() == null || a.getReceiver().isBlank()) {
            throw new BizException("收货人不能为空");
        }
        if (a.getPhone() == null || !a.getPhone().matches("^1\\d{10}$")) {
            throw new BizException("手机号格式不正确");
        }
        if (a.getProvince() == null || a.getCity() == null || a.getDistrict() == null || a.getDetail() == null
                || a.getDetail().isBlank()) {
            throw new BizException("请填写完整的收货地址");
        }
    }

    private void handleDefault(Address address) {
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefault();
        } else {
            // 若是该用户第一条地址，自动设为默认
            Long count = addressMapper.selectCount(new LambdaQueryWrapper<Address>()
                    .eq(Address::getUserId, UserContext.getUserId()));
            address.setIsDefault(count == 0 ? 1 : 0);
        }
    }

    private void clearDefault() {
        List<Address> list = addressMapper.selectList(new LambdaQueryWrapper<Address>()
                .eq(Address::getUserId, UserContext.getUserId()).eq(Address::getIsDefault, 1));
        for (Address a : list) {
            a.setIsDefault(0);
            addressMapper.updateById(a);
        }
    }

    private Address getOwn(Long id) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(UserContext.getUserId())) {
            throw new BizException("地址不存在");
        }
        return address;
    }
}
