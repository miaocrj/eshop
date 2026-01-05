package com.mall.service;

import com.mall.shopdb.User;
import com.mall.shopdb.Good;
import java.util.List;
import java.util.ArrayList;
import com.mall.shopdb.ShopCartItem;
import java.util.Map;
import java.util.Optional;
import com.mall.shopdb.Order;
import java.util.UUID; // 用于生成唯一的订单ID
import com.mall.shopdb.Coupon; // <-- 确保导入
import java.util.Random;       // <-- 确保导入


// 用户服务类：处理所有与普通用户相关的业务逻辑
public class UserService {

    // 1. 获取数据存储：方便访问内存中的用户列表
    private List<User> userList = DataStore.getUserList();
    private final PricingService pricingService = new PricingService(); // <-- 新增
    private List<Order> orderList = DataStore.getOrderList();          // <-- 新增

    private static final double COUPON_GRANT_THRESHOLD = 200.0; // 派发优惠券的最低消费门槛
    private final List<Coupon> couponTemplates = DataStore.getAvailableCouponTypes();
    private final Map<String, List<Coupon>> userCouponsMap = DataStore.getUserCoupons();
    /**
     * 【功能：注册】
     * 注册一个新的用户到系统中（内存中的 userList）。
     * @param username 用户名
     * @param password 密码
     * @return 注册成功返回 true，用户名已存在返回 false
     */
    public boolean register(String username, String password) {
        // (1) 检查用户名是否已存在
        for (User user : userList) {
            if (user.getUsername().equals(username)) {
                // 如果找到同名用户，注册失败
                return false;
            }
        }

        // (2) 创建新用户对象并添加到内存列表
        User newUser = new User(username, password);
        userList.add(newUser);

        // 注册成功
        return true;
    }

    /**
     * 【功能：登录】
     * 验证用户提供的用户名和密码是否匹配。
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回 User 对象，失败返回 null
     */
    public User login(String username, String password) {
        // 遍历内存中的所有用户，进行匹配
        for (User user : userList) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                // 找到匹配的用户，登录成功
                return user;
            }
        }
        // 未找到匹配用户，登录失败
        return null;
    }
    /**
     * 【功能：查看商城】
     * 获取内存中所有商品的列表，供用户查看和选择。
     * @return 包含所有 Good 对象的列表。
     */
    public List<Good> viewMall() {
        // 直接返回 DataStore 中存储的商品列表
        return DataStore.getGoodList();
    }

    // 访问购物车 Map
    private Map<String, List<ShopCartItem>> shoppingCarts = DataStore.getShoppingCarts();
    // 访问商品列表
    private List<Good> goodList = DataStore.getGoodList();

    /**
     * 【功能：添加到购物车/购买商品】
     * 允许用户购买指定数量的商品，并更新库存和购物车。
     * @param username 当前登录的用户名
     * @param goodId 购买的商品ID
     * @param quantity 购买数量
     * @return 状态码：1-购买成功；-1-商品不存在；-2-库存不足；-3-购买数量必须大于0。
     */
    public int addToCart(String username, int goodId, int quantity) {
        if (quantity <= 0) {
            return -3; // 购买数量无效
        }

        // 1. 查找商品：使用 Java 8 的 Stream API 查找商品 (更简洁高效)
        Optional<Good> targetGoodOpt = goodList.stream()
                .filter(g -> g.getId() == goodId)
                .findFirst();

        if (targetGoodOpt.isEmpty()) {
            return -1; // 商品不存在
        }

        Good targetGood = targetGoodOpt.get();

        // 2. 检查库存
        if (targetGood.getNum() < quantity) {
            return -2; // 库存不足
        }

        // 3. 更新库存
        targetGood.setNum(targetGood.getNum() - quantity);

        // 4. 更新购物车 (关键步骤)
        // a. 获取当前用户的购物车列表，如果不存在则创建新的列表
        shoppingCarts.computeIfAbsent(username, k -> new ArrayList<>())
                .add(new ShopCartItem(
                        goodId,
                        targetGood.getName(),
                        targetGood.getPrice(),
                        quantity
                ));

        return 1; // 购买成功
    }


    /**
     * 【功能：查看我购买的商品】
     * 获取当前用户购物车中的所有商品列表。
     * @param username 当前登录的用户名
     * @return 用户的购物车列表，如果用户从未添加商品，可能返回空列表或null (取决于实现)。
     */
    public List<ShopCartItem> viewMyPurchases(String username) {
        // 使用 getOrDefault 方法，如果用户购物车不存在，则返回一个空列表
        return shoppingCarts.getOrDefault(username, new ArrayList<>());
    }
    /**
     * 【新增功能：结账购物车】
     * 将购物车内容转为订单，并清空购物车。
     * @param username 当前登录用户
     * @param couponCode 优惠券代码 (目前未使用)
     * @return 最终支付价格，如果购物车为空则返回 0.0
     */
    public double checkout(String username, String couponCode) {
        // 1. 获取用户购物车
        List<ShopCartItem> cartItems = shoppingCarts.getOrDefault(username, null);

        if (cartItems == null || cartItems.isEmpty()) {
            return 0.0; // 购物车为空
        }

        // 2. 价格计算
        double originalTotal = pricingService.calculateOriginalTotal(cartItems);

        // 3. 验证优惠券
        Coupon usedCoupon = pricingService.validateAndFindUserCoupon(username, couponCode);

        // 4. 计算最终价格
        double finalPrice = pricingService.calculateFinalPrice(originalTotal, usedCoupon);

        // 5. 标记优惠券已使用 (如果使用了)
        if (usedCoupon != null) {
            usedCoupon.setUsed(true);
        }

        // 7. 创建订单对象并存储 (不变)
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        Order newOrder = new Order(orderId, username, cartItems, originalTotal, finalPrice);
        orderList.add(newOrder);
        // UserService.java -> checkout 方法内部


        // 【新增逻辑】
        User currentUser = userList.stream().filter(u -> u.getUsername().equals(username)).findFirst().orElse(null);
        if (currentUser != null) {
            currentUser.setTotalSpent(currentUser.getTotalSpent() + finalPrice); // 累加消费
            checkAndUpgradeLevel(currentUser); // 检查升级
        }

        // 随机派发逻辑（保持或微调）
        if (finalPrice >= COUPON_GRANT_THRESHOLD) {
            grantRandomCoupon(username, currentUser); // 传入用户对象以便判断等级
        }

        // 8. 清空用户的当前购物车 (不变)
        shoppingCarts.remove(username);

        return finalPrice;
    }
    /**
     * 【新增功能：查看我的订单历史】
     * 允许用户查看自己历史订单。
     * @param username 当前登录用户
     * @return 用户的历史订单列表
     */
    public List<Order> viewMyOrderHistory(String username) {
        // 使用 Stream 过滤出当前用户的所有订单
        return orderList.stream()
                .filter(order -> order.getUsername().equals(username))
                .toList();
    }
    /**
     * 【新增功能：查看我的优惠券】
     */
    public List<Coupon> viewMyCoupons(String username) {
        // 使用 computeIfAbsent 确保用户在 Map 中有列表，即使是空列表
        return userCouponsMap.computeIfAbsent(username, k -> new ArrayList<>());
    }

    /**
     * 【辅助功能：随机派发优惠券】
     */
    // UserService.java -> 修改 grantRandomCoupon

    private void grantRandomCoupon(String username, User user) {
        // 1. 原有的普通抽奖逻辑 (随机抽一张普通券)
        Random random = new Random();
        Coupon template = couponTemplates.get(random.nextInt(couponTemplates.size()));
        userCouponsMap.get(username).add(new Coupon(template));

        // 2. 【新增】会员专属抽奖逻辑
        String level = user.getLevel();
        Coupon memberCoupon = null;

        switch (level) {
            case "白银": if(random.nextDouble() < 0.2) memberCoupon = findTemplate("HY_SV"); break;
            case "黄金": if(random.nextDouble() < 0.3) memberCoupon = findTemplate("HY_GD"); break;
            case "铂金": if(random.nextDouble() < 0.4) memberCoupon = findTemplate("HY_PL"); break;
            case "钻石": if(random.nextDouble() < 0.5) memberCoupon = findTemplate("HY_DM"); break;
        }

        if (memberCoupon != null) {
            userCouponsMap.get(username).add(new Coupon(memberCoupon));
            System.out.println(">>> [🎉 额外惊喜]: 检测到您是 " + level + " 会员，抽奖时额外获得专属折扣券 [" + memberCoupon.getCode() + "]！");
        }
    }

    // 辅助查找模板
    private Coupon findTemplate(String code) {
        return couponTemplates.stream().filter(c -> c.getCode().equals(code)).findFirst().orElse(null);
    }
    // UserService.java

    /**
     * 【新增辅助方法：检查并更新会员等级】
     */
    private void checkAndUpgradeLevel(User user) {
        double spent = user.getTotalSpent();
        String oldLevel = user.getLevel();
        String newLevel = "青铜";

        if (spent >= 10000) newLevel = "钻石";
        else if (spent >= 5000) newLevel = "铂金";
        else if (spent >= 2000) newLevel = "黄金";
        else if (spent >= 500) newLevel = "白银";

        if (!newLevel.equals(oldLevel)) {
            user.setLevel(newLevel);
            System.out.println("\n[🏆 系统提示]: 恭喜！由于累计消费达到 " + spent + " 元，您的会员等级已从 [" + oldLevel + "] 晋升为 [" + newLevel + "]！");
        }
    }
}