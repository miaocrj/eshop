package com.mall.service;

import com.mall.shopdb.*; // 导入所有模型
import java.util.*;
import java.util.stream.Collectors;

public class AdvancedAdminService {

    // --- 原有功能 ---
    public Map<String, List<ShopCartItem>> viewAllUserCarts() {
        return DataStore.getShoppingCarts();
    }

    public List<ShopCartItem> viewUserCartByUsername(String username) {
        return DataStore.getShoppingCarts().getOrDefault(username, new ArrayList<>());
    }

    public List<Order> viewUserOrderHistoryByUsername(String username) {
        return DataStore.getOrderList().stream()
                .filter(order -> order.getUsername().equals(username))
                .toList();
    }

    // ================= 🌟 新增功能区域 =================

    /**
     * 【功能 1：销售数据分析仪表盘】
     * 统计总销售额、订单数、热销商品，并给出智能评价。
     */
    public void generateSalesAnalysisReport() {
        List<Order> orders = DataStore.getOrderList();

        System.out.println("\n========= 📊 商城经营数据分析报告 =========");

        // 1. 基础数据
        double totalRevenue = orders.stream().mapToDouble(Order::getFinalPrice).sum();
        int totalOrders = orders.size();

        System.out.printf("💰 总销售额: %.2f 元%n", totalRevenue);
        System.out.printf("🧾 总订单量: %d 单%n", totalOrders);

        // 2. 寻找销量冠军 (热销商品)
        // Map<商品名称, 销售数量>
        Map<String, Integer> productSales = new HashMap<>();
        for (Order order : orders) {
            for (ShopCartItem item : order.getItems()) {
                productSales.put(item.getName(), productSales.getOrDefault(item.getName(), 0) + item.getQuantity());
            }
        }

        if (productSales.isEmpty()) {
            System.out.println("📦 热销商品: 暂无数据");
        } else {
            // 找出 Map 中 Value 最大的 Entry
            Map.Entry<String, Integer> bestSeller = Collections.max(productSales.entrySet(), Map.Entry.comparingByValue());
            System.out.printf("🏆 销量冠军: [%s] (累计售出 %d 件)%n", bestSeller.getKey(), bestSeller.getValue());
        }

        // 3. 智能评价系统 (根据销售额给出评语)
        System.out.print("📝 经营评价: ");
        if (totalRevenue == 0) {
            System.out.println("😴 还没有开张，需要加大宣传力度！");
        } else if (totalRevenue < 1000) {
            System.out.println("🌱 起步阶段，表现尚可，继续加油！");
        } else if (totalRevenue < 10000) {
            System.out.println("🚀 业务蒸蒸日上，已经进入快速发展期！");
        } else {
            System.out.println("👑 商业帝国雏形已现，您就是电商巨头！");
        }
        System.out.println("===========================================");
    }

    /**
     * 【功能 2：自定义创建优惠券】
     * @param code 代码
     * @param isDiscount 是否折扣
     * @param value 值
     * @param minSpend 门槛
     */
    public boolean createCustomCoupon(String code, boolean isDiscount, double value, double minSpend) {
        List<Coupon> templates = DataStore.getAvailableCouponTypes();
        // 检查代码是否重复
        boolean exists = templates.stream().anyMatch(c -> c.getCode().equalsIgnoreCase(code));
        if (exists) return false;

        templates.add(new Coupon(code, isDiscount, value, minSpend));
        return true;
    }

    /**
     * 【功能 3：批量发放优惠券】
     * 给系统内所有已注册用户发放指定优惠券。
     * @param templateCode 优惠券模板代码
     * @return 成功发放的用户数量
     */
    public int batchDistributeCoupon(String templateCode) {
        // 1. 找到模板
        Coupon template = DataStore.getAvailableCouponTypes().stream()
                .filter(c -> c.getCode().equalsIgnoreCase(templateCode))
                .findFirst()
                .orElse(null);

        if (template == null) return -1; // 模板不存在

        // 2. 获取所有用户
        List<User> users = DataStore.getUserList();
        int count = 0;

        // 3. 遍历发放
        for (User user : users) {
            // 为每个用户创建独立的优惠券实例
            Coupon newCoupon = new Coupon(template);
            DataStore.getUserCoupons()
                    .computeIfAbsent(user.getUsername(), k -> new ArrayList<>())
                    .add(newCoupon);
            count++;
        }
        return count;
    }

    /**
     * 【创新功能 1：库存健康预警】
     * 扫描所有商品，找出库存低于阈值的商品，提醒管理员补货。
     */
    public void checkInventoryHealth() {
        int warningThreshold = 50; // 设定警戒线
        List<Good> lowStockGoods = DataStore.getGoodList().stream()
                .filter(g -> g.getNum() < warningThreshold)
                .toList();

        System.out.println("\n========= 🚨 库存健康预警报告 =========");
        if (lowStockGoods.isEmpty()) {
            System.out.println("✅ 所有商品库存充足，运营状况良好。");
        } else {
            System.out.println("⚠️ 以下商品库存告急 (低于 " + warningThreshold + " 件)，请尽快补货：");
            System.out.printf("%-5s | %-15s | %-10s%n", "ID", "商品名称", "当前库存");
            System.out.println("------|-----------------|----------");
            for (Good g : lowStockGoods) {
                System.out.printf("%-5d | %-15s | %-10d 🔴%n", g.getId(), g.getName(), g.getNum());
            }
        }
        System.out.println("=======================================");
    }

    /**
     * 【创新功能 2：用户价值分析 (VIP榜单)】
     * 根据历史订单总金额，对用户进行排名。
     */
    public void analyzeUserValue() {
        Map<String, Double> userSpendMap = new HashMap<>();

        // 1. 统计每个用户的总消费
        for (Order order : DataStore.getOrderList()) {
            userSpendMap.put(order.getUsername(),
                    userSpendMap.getOrDefault(order.getUsername(), 0.0) + order.getFinalPrice());
        }

        System.out.println("\n========= 💎 用户价值排行榜 (VIP) =========");
        if (userSpendMap.isEmpty()) {
            System.out.println("暂无用户消费数据。");
        } else {
            // 2. 排序
            userSpendMap.entrySet().stream()
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .forEach(entry -> {
                        String username = entry.getKey();
                        double total = entry.getValue();
                        String level = total > 5000 ? "👑 钻石会员" : (total > 1000 ? "🥇 金牌会员" : "🥈 普通会员");
                        System.out.printf("用户: %-15s | 消费总额: %-10.2f | %s%n", username, total, level);
                    });
        }
        System.out.println("===========================================");
    }
    // AdvancedAdminService.java (在其他高级功能方法后添加)

    // ================= 🌟 新增账户查看功能区域 =================

    /**
     * 【功能：查看所有用户账户和密码】 (新增方法)
     * 直接返回存储中的用户列表，用于高级管理员查看。
     * @return 完整的用户列表 (包括密码)
     */
    public List<User> viewAllUsersWithPasswords() {
        return DataStore.getUserList();
    }

    /**
     * 【功能：查看所有管理员账户和密码】 (新增方法)
     * 直接返回存储中的管理员列表，用于高级管理员查看。
     * @return 完整的管理员列表 (包括密码)
     */
    public List<Admin> viewAllAdminsWithPasswords() {
        return DataStore.getAdminList();
    }
}