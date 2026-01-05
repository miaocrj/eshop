package com.mall.shopdb;
import java.io.Serializable; // 1. 引入这个包

public class User implements Serializable{
    // 属性 (对应用户表字段)
    private String username; // 用户名
    private String password; // 密码
    private static final long serialVersionUID = 1L;
    private double totalSpent = 0.0;    // 【新增】累计消费总额
    private String level = "青铜";      // 【新增】初始等级

    // 构造函数
    // 方便在注册时直接创建User对象
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getters and Setters (获取和设置属性值的方法)
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public double getTotalSpent() { return totalSpent; }
    public void setTotalSpent(double totalSpent) { this.totalSpent = totalSpent; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    // 可选：方便打印用户信息进行调试
    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", password='" + password + '\'' +
                '}';
    }
}