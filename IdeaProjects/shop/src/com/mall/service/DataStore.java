package com.mall.service;

import com.mall.shopdb.*;
import java.io.Serializable;
import java.util.*;

public class DataStore {

    // 定义文件名常量
    private static final String FILE_USERS = "users.dat";        // 用户 + 购物车 + 优惠券 (这次我们将它们分开存或者组合存)
    private static final String FILE_ADMINS = "admins.dat";
    private static final String FILE_GOODS = "goods.dat";
    private static final String FILE_ORDERS = "orders.dat";
    private static final String FILE_COUPONS = "coupons.dat";    // 优惠券模板
    private static final String FILE_USER_COUPONS = "user_coupons.dat"; // 用户持有的优惠券
    private static final String FILE_CARTS = "carts.dat"; // 购物车

    private static List<User> userList = new ArrayList<>();
    private static List<Good> goodList = new ArrayList<>();
    private static List<Admin> adminList = new ArrayList<>();
    private static List<Order> orderList = new ArrayList<>();
    private static List<Coupon> availableCouponTypes = new ArrayList<>();
    private static Map<String, List<Coupon>> userCoupons = new HashMap<>();
    private static Map<String, List<ShopCartItem>> shoppingCarts = new HashMap<>();

    // 【核心改动 1：初始化数据 - 读档】
    // 每次程序启动时调用。如果文件存在就读文件，不存在就加载默认初始数据。
    // DataStore.java 中的 init() 方法 (替换加载逻辑部分)
    static {
        // ... 原有的优惠券模板 ...

        // 【新增】会员专属折扣券模板 (这些券不主动发放，只在抽奖或特定条件下出现)
        availableCouponTypes.add(new Coupon("HY_SV", true, 0.95, 0.0)); // 白银 95折
        availableCouponTypes.add(new Coupon("HY_GD", true, 0.90, 0.0)); // 黄金 9折
        availableCouponTypes.add(new Coupon("HY_PL", true, 0.85, 0.0)); // 铂金 85折
        availableCouponTypes.add(new Coupon("HY_DM", true, 0.80, 0.0)); // 钻石 8折
    }

    @SuppressWarnings("unchecked")
    public static void init() {
        System.out.println(">>> 正在加载系统数据...");

        // 1. 加载管理员
        Object loadedAdmins = FileManager.load(FILE_ADMINS);
        if (loadedAdmins != null) {
            // **关键修复：清空旧列表，添加新数据**
            adminList.clear();
            adminList.addAll((List<Admin>) loadedAdmins);
        } else {
            // 第一次运行，添加默认管理员
            adminList.add(new Admin("john", "123"));
        }

        // 2. 加载商品 (Goods)
        Object loadedGoods = FileManager.load(FILE_GOODS);
        if (loadedGoods != null) {
            // **关键修复：清空旧列表，添加新数据**
            goodList.clear();

            goodList.addAll((List<Good>) loadedGoods);
        } else {
            // 第一次运行，添加默认商品
            goodList.add(new Good(1, "手机", 5000.0, 2000));
            goodList.add(new Good(2, "鼠标", 50.0, 976));
            goodList.add(new Good(3, "键盘", 150.0, 198));
            goodList.add(new Good(4, "耳机", 100.0, 95));
            goodList.add(new Good(5, "cod", 12.0, 20));
            goodList.add(new Good(6, "ps4", 2000.0, 10));
            // ... (其他默认商品保留) ...
        }

        // 3. 加载优惠券模板 (availableCouponTypes)
        Object loadedTemplates = FileManager.load(FILE_COUPONS);
        if (loadedTemplates != null) {
            // **关键修复：清空旧列表，添加新数据**
            availableCouponTypes.clear();
            availableCouponTypes.addAll((List<Coupon>) loadedTemplates);
        } else {
            // 默认优惠券模板
            availableCouponTypes.add(new Coupon("MJ10", false, 10.0, 100.0));
            availableCouponTypes.add(new Coupon("ZK90", true, 0.9, 0.0));
            availableCouponTypes.add(new Coupon("MJ50", false, 50.0, 500.0));
        }

        // 4. 加载用户 (UserList)
        Object loadedUsers = FileManager.load(FILE_USERS);
        if (loadedUsers != null) {
            userList.clear();
            userList.addAll((List<User>) loadedUsers);
        }

        // 5. 加载订单 (OrderList)
        Object loadedOrders = FileManager.load(FILE_ORDERS);
        if (loadedOrders != null) {
            orderList.clear();
            orderList.addAll((List<Order>) loadedOrders);
        }

        // 6. 加载用户优惠券 (userCoupons Map)
        // Map 的加载也需要类似的思路，但 Map 没有 clearAll/addAll 的标准组合方法，
        // 我们用 putAll 来代替，并确保加载对象是 Map 类型。
        Object loadedUserCoupons = FileManager.load(FILE_USER_COUPONS);
        if (loadedUserCoupons != null) {
            userCoupons.clear();
            userCoupons.putAll((Map<String, List<Coupon>>) loadedUserCoupons);
        }

        // 7. 加载购物车 (shoppingCarts Map)
        Object loadedCarts = FileManager.load(FILE_CARTS);
        if (loadedCarts != null) {
            shoppingCarts.clear();
            shoppingCarts.putAll((Map<String, List<ShopCartItem>>) loadedCarts);
        }

        System.out.println(">>> 数据加载完成！");
    }

    // 【核心改动 2：保存所有数据 - 存档】
    // 程序退出时调用
    public static void saveAll() {
        System.out.println(">>> 正在保存系统数据...");
        FileManager.save(adminList, FILE_ADMINS);
        FileManager.save(goodList, FILE_GOODS);
        FileManager.save(availableCouponTypes, FILE_COUPONS);
        FileManager.save(userList, FILE_USERS);
        FileManager.save(orderList, FILE_ORDERS);
        FileManager.save(userCoupons, FILE_USER_COUPONS);
        FileManager.save(shoppingCarts, FILE_CARTS);
        System.out.println(">>> 数据保存完毕，安全退出！");
    }

    // Getters 保持不变
    public static List<User> getUserList() { return userList; }
    public static List<Good> getGoodList() { return goodList; }
    public static List<Admin> getAdminList() { return adminList; }
    public static List<Order> getOrderList() { return orderList; }
    public static List<Coupon> getAvailableCouponTypes() { return availableCouponTypes; }
    public static Map<String, List<Coupon>> getUserCoupons() { return userCoupons; }
    public static Map<String, List<ShopCartItem>> getShoppingCarts() { return shoppingCarts; }
}