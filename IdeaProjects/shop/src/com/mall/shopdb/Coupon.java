package com.mall.shopdb;
import java.io.Serializable; // 1. 引入这个包
// Coupon.java：代表不同类型的优惠券
public class Coupon implements Serializable{
    private String code;          // 优惠券代码（用户输入的）
    private boolean isDiscount;   // 优惠券类型：true = 折扣券；false = 满减券
    private double value;         // 优惠值
    private double minSpend;      // 满减门槛
    private boolean isUsed;       // <-- 新增字段：是否已使用
    private static final long serialVersionUID = 1L;

    // 构造函数 - 用于定义可派发优惠券的“模板”
    public Coupon(String code, boolean isDiscount, double value, double minSpend) {
        this.code = code;
        this.isDiscount = isDiscount;
        this.value = value;
        this.minSpend = minSpend;
        this.isUsed = false; // 默认未使用
    }

    // 构造函数 - 用于派发给用户时，赋予唯一的实例ID
    public Coupon(Coupon template) {
        this.code = template.getCode();
        this.isDiscount = template.isDiscount();
        this.value = template.getValue();
        this.minSpend = template.getMinSpend();
        this.isUsed = false; // 派发给用户时，默认是未使用
    }

    // Getters
    public String getCode() {
        return code;
    }

    public boolean isDiscount() {
        return isDiscount;
    }

    public double getValue() {
        return value;
    }

    public double getMinSpend() {
        return minSpend;
    }

    public boolean isUsed() { // <-- 新增 Getter
        return isUsed;
    }

    // Setter (仅用于设置使用状态)
    public void setUsed(boolean used) { // <-- 新增 Setter
        isUsed = used;
    }

    // 方便显示优惠券信息
    @Override
    public String toString() {
        String type = isDiscount ? "折扣券" : "满减券";
        String status = isUsed ? "【已使用】" : "【未使用】";
        if (isDiscount) {
            return String.format("[%s] %s (%.0f折) %s", code, type, value * 10, status);
        } else {
            return String.format("[%s] %s (满%.2f减%.2f) %s", code, type, minSpend, value, status);
        }
    }
}