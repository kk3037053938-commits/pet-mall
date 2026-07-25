package com.petmall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petmall.entity.Category;
import com.petmall.entity.OrderInfo;
import com.petmall.entity.Product;
import com.petmall.entity.User;
import com.petmall.mapper.CategoryMapper;
import com.petmall.mapper.OrderInfoMapper;
import com.petmall.mapper.ProductMapper;
import com.petmall.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final OrderInfoMapper orderInfoMapper;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;

    /** 已付款的订单状态：1待发货 2待收货 3已完成 */
    private List<OrderInfo> paidOrders() {
        return orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .in(OrderInfo::getStatus, 1, 2, 3));
    }

    public Map<String, Object> overview() {
        List<OrderInfo> paid = paidOrders();
        BigDecimal totalSales = paid.stream().map(OrderInfo::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        LocalDate today = LocalDate.now();
        List<OrderInfo> todayOrders = paid.stream()
                .filter(o -> o.getPayTime() != null && o.getPayTime().toLocalDate().equals(today))
                .collect(Collectors.toList());
        BigDecimal todaySales = todayOrders.stream().map(OrderInfo::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> map = new HashMap<>();
        map.put("totalSales", totalSales);
        map.put("totalOrders", paid.size());
        map.put("todaySales", todaySales);
        map.put("todayOrders", todayOrders.size());
        map.put("userCount", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, 0)));
        map.put("productCount", productMapper.selectCount(null));
        map.put("pendingShip", orderInfoMapper.selectCount(new LambdaQueryWrapper<OrderInfo>().eq(OrderInfo::getStatus, 1)));
        return map;
    }

    /** 近N天销售额趋势 */
    public Map<String, Object> salesTrend(int days) {
        LocalDate start = LocalDate.now().minusDays(days - 1L);
        LocalDateTime startTime = start.atStartOfDay();
        List<OrderInfo> paid = paidOrders().stream()
                .filter(o -> o.getPayTime() != null && !o.getPayTime().isBefore(startTime))
                .collect(Collectors.toList());
        Map<LocalDate, BigDecimal> byDay = paid.stream().collect(Collectors.groupingBy(
                o -> o.getPayTime().toLocalDate(),
                Collectors.reducing(BigDecimal.ZERO, OrderInfo::getPayAmount, BigDecimal::add)));

        List<String> dates = new ArrayList<>();
        List<BigDecimal> amounts = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 0; i < days; i++) {
            LocalDate d = start.plusDays(i);
            dates.add(d.format(fmt));
            amounts.add(byDay.getOrDefault(d, BigDecimal.ZERO));
        }
        Map<String, Object> map = new HashMap<>();
        map.put("dates", dates);
        map.put("amounts", amounts);
        return map;
    }

    /** 热销商品 TOP5 */
    public List<Product> hotProducts() {
        return productMapper.selectList(new LambdaQueryWrapper<Product>()
                .orderByDesc(Product::getSales).last("LIMIT 5"));
    }

    /** 各分类销量占比 */
    public List<Map<String, Object>> categoryRatio() {
        List<Category> categories = categoryMapper.selectList(null);
        List<Product> products = productMapper.selectList(null);
        Map<Long, Integer> salesByCat = products.stream().collect(Collectors.groupingBy(
                Product::getCategoryId,
                Collectors.summingInt(p -> p.getSales() == null ? 0 : p.getSales())));
        List<Map<String, Object>> list = new ArrayList<>();
        for (Category c : categories) {
            int sales = salesByCat.getOrDefault(c.getId(), 0);
            if (sales > 0) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", c.getName());
                item.put("value", sales);
                list.add(item);
            }
        }
        return list;
    }
}
