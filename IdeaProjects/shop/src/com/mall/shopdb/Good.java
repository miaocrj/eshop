package com.mall.shopdb;
import java.io.Serializable; // 1. 引入这个包
public class Good implements Serializable{
    // 属性 (对应商品表字段)
    private int id;       // 商品ID (商品编号)
    private String name;  // 商品名称
    private double price; // 商品价格
    private int num;      // 商品数量 (库存)
    private static final long serialVersionUID = 1L;

    // 构造函数
    public Good(int id, String name, double price, int num) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.num = num;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }
}