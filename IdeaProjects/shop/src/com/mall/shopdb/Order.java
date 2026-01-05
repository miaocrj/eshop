package com.mall.shopdb;
import java.io.Serializable; // 1. 引入这个包
import java.util.List;
import java.time.LocalDateTime; // 引入时间类

// Order.java：代表一个已完成的交易订单
public class Order implements Serializable{
    private String orderId;                          // 订单ID
    private String username;                         // 购买用户
    private List<ShopCartItem> items;                // 订单包含的商品列表
    private double originalTotal;                    // 原始总价
    private double finalPrice;                       // 最终支付价格 (扣除优惠后)
    private LocalDateTime checkoutTime;              // 结账时间
    private static final long serialVersionUID = 1L;

    public Order(String orderId, String username, List<ShopCartItem> items, double originalTotal, double finalPrice) {
        this.orderId = orderId;
        this.username = username;
        this.items = items;
        this.originalTotal = originalTotal;
        this.finalPrice = finalPrice;
        this.checkoutTime = LocalDateTime.now(); // 记录当前时间
    }

    public String getOrderId() {
        return orderId;
    }

    public LocalDateTime getCheckoutTime() {
        return checkoutTime;
    }

    public String getUsername() {
        return username;
    }

    public List<ShopCartItem> getItems() {
        return items;
    }

    public double getOriginalTotal() {
        return originalTotal;
    }

    public double getFinalPrice() {
        return finalPrice;
    }
    // ... 请让 IDEA 自动生成所有 Getters (获取方法) ...
    // ... 由于订单是不可修改的，通常不需要 Setters ...

    // 简单展示订单信息
    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", username='" + username + '\'' +
                ", finalPrice=" + finalPrice +
                ", checkoutTime=" + checkoutTime +
                '}';
    }
}