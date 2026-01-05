package com.mall.shopdb;
 // 确认包名是正确的
import java.io.Serializable; // 1. 引入这个包

// 这个类用来表示用户购物车里的一件商品，因为它需要记录用户买了多少件。
public class ShopCartItem implements Serializable{
    private int goodId;      // 商品ID
    private String name;     // 商品名称
    private double price;    // 商品单价
    private int quantity;    // 购买数量
    private static final long serialVersionUID = 1L;

    public ShopCartItem(int goodId, String name, double price, int quantity) {
        this.goodId = goodId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    // Getters and Setters (省略，因为和上面结构类似，您可以让Idea自动生成)
    // ...

    public double getPrice() {
        return price;
    }

    public String getName() {
        return name;
    }

    public int getGoodId() {
        return goodId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setGoodId(int goodId) {
        this.goodId = goodId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}