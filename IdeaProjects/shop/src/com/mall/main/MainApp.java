package com.mall.main;

import com.mall.shopdb.Good;
import com.mall.shopdb.ShopCartItem;
import com.mall.shopdb.User;
import com.mall.service.AdminService;
import com.mall.service.DataStore;
import com.mall.service.UserService;
import com.mall.service.AdvancedAdminService; // 导入新服务
import com.mall.shopdb.Order;
import com.mall.shopdb.Coupon;
import com.mall.shopdb.Admin;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

// MainApp 类：控制台交互入口，负责显示菜单和处理用户输入
public class MainApp {

    // 引入服务层对象，用于调用业务逻辑
    private static final UserService userService = new UserService();
    private static final AdminService adminService = new AdminService();
    private static final AdvancedAdminService advancedAdminService = new AdvancedAdminService(); // 实例化新服务

    // 存储当前登录的用户，如果为null表示未登录
    private static User currentUser = null;

    // Scanner 对象用于接收控制台输入
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // 1. 程序启动时：读取文件
        DataStore.init();

        System.out.println("====== 欢迎来到控制台电子商城 ======");

        // 进入主菜单循环
        mainMenu();

        // 2. 这里的代码只有在 mainMenu() 中执行 return 后才会运行
        // 程序退出前：保存文件
        DataStore.saveAll();
    }

    /**
     * 显示主菜单，处理用户/管理员的登录注册操作
     */
    private static void mainMenu() {
        while (true) {
            System.out.println("\n----------------- 主菜单 -----------------");
            System.out.println("1. 用户注册");
            System.out.println("2. 用户登录");
            System.out.println("3. 查看商城 (游客模式)");
            System.out.println("4. 查看我购买的商品 (需登录)");
            System.out.println("5. 管理员登录");
            System.out.println("6. 退出系统");
            System.out.println("----------------------------------------");
            System.out.print("请选择操作 (输入1-6): ");

            String choice = scanner.next();

            // 使用 try-catch 避免输入非数字导致程序崩溃
            try {
                switch (choice) {
                    case "1":
                        handleRegister();
                        break;
                    case "2":
                        handleUserLogin();
                        // 登录成功后，进入用户子菜单
                        if (currentUser != null) {
                            userMenu();
                        }
                        break;
                    case "3":
                        handleViewMall(false); // 游客模式不能购买
                        break;
                    case "4":
                        // 强制登录
                        if (currentUser == null) {
                            System.out.println(">>> 抱歉，查看购物车需要先登录！");
                            break;
                        }
                        handleViewMyPurchases();
                        break;
                    case "5":
                        handleAdminLogin();
                        // 登录成功后，进入管理员子菜单
                        break;
                    case "6":
                        System.out.println("感谢使用，系统已退出。");
                        return; // 退出主循环和 main 方法
                    default:
                        System.out.println(">>> 无效的选择，请重新输入。");
                }
            } catch (Exception e) {
                System.out.println(">>> 输入错误，请确保输入的是有效选项。");
                scanner.nextLine(); // 清除错误的输入
            }
        }
    }

    // --- 注册/登录操作处理 ---

    private static void handleRegister() {
        System.out.println("\n--- 用户注册 ---");
        System.out.print("请输入用户名: ");
        String username = scanner.next();
        System.out.print("请输入密码: ");
        String password = scanner.next();


        if (userService.register(username, password)) {
            System.out.println(">>> 注册成功! 请返回主菜单登录。");
        } else {
            System.out.println(">>> 注册失败! 用户名 [" + username + "] 已存在。");
        }
    }

    private static void handleUserLogin() {
        System.out.println("\n--- 用户登录 ---");
        System.out.print("请输入用户名: ");
        String username = scanner.next();
        System.out.print("请输入密码: ");
        String password = scanner.next();

        User user = userService.login(username, password);
        if (user != null) {
            currentUser = user; // 设置当前登录用户
            System.out.println(">>> 登录成功! 欢迎您, " + user.getUsername() + "!");
        } else {
            System.out.println(">>> 登录失败! 用户名或密码错误。");
        }
    }

    private static void handleAdminLogin() {
        System.out.println("\n--- 管理员登录 ---");
        System.out.print("请输入管理员账号: ");
        String supername = scanner.next();
        System.out.print("请输入密码: ");
        String password = scanner.next();

        if (adminService.adminLogin(supername, password)) {
            System.out.println(">>> 管理员登录成功! 欢迎回来，" + supername + "!");
            adminMenu(); // 进入管理员子菜单
        } else {
            System.out.println(">>> 管理员登录失败! 账户或密码错误。");
        }
    }

    // --- 用户子菜单 ---

    private static void userMenu() {
        while (true) {
            System.out.println("\n========== 👤 用户个人中心 ==========");
            System.out.println("当前登录: " + currentUser.getUsername() + " | 等级: [" + currentUser.getLevel() + "]" +
                            " | 累计消费: " + currentUser.getTotalSpent() + "元");
            System.out.println("------------------------------------");
            System.out.println("1. 查看商城 & 购买商品");
            System.out.println("2. 查看我的购物车");
            System.out.println("3. 查看我的优惠券"); // <-- 新增
            System.out.println("4. 结账/提交订单");
            System.out.println("5. 查看历史订单记录");
            System.out.println("6. 返回主菜单");
            System.out.println("=========================================");
            System.out.print("请选择操作 (输入1-6): ");

            String choice = scanner.next();
            try {
                switch (choice) {
                    case "1":
                        handleViewMall(true);
                        break;
                    case "2":
                        handleViewMyPurchases();
                        break;
                    case "3": // <-- 新增
                        handleViewMyCoupons();
                        break;
                    case "4":
                        handleCheckout();
                        break;
                    case "5":
                        handleViewOrderHistory();
                        break;
                    case "6":
                        System.out.println(">>> " + currentUser.getUsername() + " 已退出账号。");
                        currentUser = null;
                        return;
                    default:
                        System.out.println(">>> 无效的选择，请重新输入。");
                }
            } catch (Exception e) {
                // ...
            }
        }
    }
    // --- 商城及购物车功能实现 ---

    private static void handleViewMall(boolean allowPurchase) {
        System.out.println("\n---------- 商品列表 ----------");
        List<Good> goods = userService.viewMall();
        if (goods.isEmpty()) {
            System.out.println(">>> 商城暂无商品。");
            return;
        }

        // 打印商品列表头部
        System.out.printf("%-5s | %-15s | %-10s | %-5s%n", "ID", "名称", "价格", "库存");
        System.out.println("------|-----------------|------------|------");

        // 遍历打印商品信息
        for (Good good : goods) {
            System.out.printf("%-5d | %-15s | %-10.2f | %-5d%n",
                    good.getId(), good.getName(), good.getPrice(), good.getNum());
        }
        System.out.println("------------------------------");

        if (allowPurchase) {
            System.out.print("请输入要购买的商品ID (输入 0 返回): ");
            if (scanner.hasNextInt()) {
                int id = scanner.nextInt();
                if (id == 0) return;

                System.out.print("请输入购买数量: ");
                if (scanner.hasNextInt()) {
                    int quantity = scanner.nextInt();

                    int result = userService.addToCart(currentUser.getUsername(), id, quantity);

                    switch (result) {
                        case 1:
                            System.out.println(">>> 恭喜! " + quantity + "件商品已成功添加到购物车!");
                            break;
                        case -1:
                            System.out.println(">>> 购买失败! 商品ID不存在。");
                            break;
                        case -2:
                            System.out.println(">>> 购买失败! 库存不足。");
                            break;
                        case -3:
                            System.out.println(">>> 购买失败! 购买数量必须大于0。");
                            break;
                    }
                } else {
                    System.out.println(">>> 数量输入无效。");
                    scanner.next(); // 清除输入
                }
            } else {
                System.out.println(">>> ID 输入无效。");
                scanner.next(); // 清除输入
            }
        }
    }

    private static void handleViewMyPurchases() {
        // 在主菜单已做登录判断，这里currentUser一定不为null
        List<ShopCartItem> cartItems = userService.viewMyPurchases(currentUser.getUsername());

        System.out.println("\n======= " + currentUser.getUsername() + " 的购物车 =======");
        if (cartItems.isEmpty()) {
            System.out.println(">>> 您的购物车是空的。快去商城逛逛吧！");
            System.out.println("=========================================");
            return;
        }

        double total = 0.0;
        System.out.printf("%-5s | %-15s | %-10s | %-5s | %-10s%n", "ID", "名称", "单价", "数量", "小计");
        System.out.println("------|-----------------|------------|------|------------");

        for (ShopCartItem item : cartItems) {
            double subtotal = item.getPrice() * item.getQuantity();
            total += subtotal;
            System.out.printf("%-5d | %-15s | %-10.2f | %-5d | %-10.2f%n",
                    item.getGoodId(), item.getName(), item.getPrice(), item.getQuantity(), subtotal);
        }

        System.out.println("---------------------------------------------------------");
        System.out.printf("总计：%.2f 元%n", total);
        System.out.println("=========================================================");
    }
    // MainApp.java 新增方法

    /**
     * 处理结账流程：确认、输入优惠券（目前跳过）、调用服务结账
     */
    /**
     * 处理结账流程：确认、输入优惠券、调用服务结账
     */
    // MainApp.java 中的 handleCheckout() 方法 (替换原有代码)

    /**
     * 处理结账流程：确认、输入优惠券、调用服务结账
     */
    private static void handleCheckout() {
        System.out.println("\n--- 购物车结账 ---");

        List<ShopCartItem> cartItems = userService.viewMyPurchases(currentUser.getUsername());
        if (cartItems.isEmpty()) {
            System.out.println(">>> 您的购物车是空的，无法结账。");
            return;
        }

        // 步骤 1: 打印当前购物车信息
        handleViewMyPurchases();

        System.out.print("是否确认提交订单并结账 (Y/N)? ");
        String confirm = scanner.next().trim().toUpperCase();

        if (!confirm.equals("Y")) {
            System.out.println(">>> 订单已取消提交。");
            return;
        }

        String couponCode = null;
        // 步骤 2: 优惠券交互 - 自动显示用户的优惠券库
        if(handleViewMyCoupons()) { // <-- 新增：自动调用此方法，显示用户的优惠券列表
            System.out.println("\n--- 优惠券选择 ---");

            System.out.print("\n请输入您优惠券库中的代码 (输入 0 或直接回车跳过): ");
            couponCode = scanner.next();

            if (couponCode.equals("0")) {
                couponCode = null;
            }
        }

        // 步骤 3: 调用服务进行结账
        double finalPrice = userService.checkout(currentUser.getUsername(), couponCode);

        if (finalPrice >= 0.0) {
            System.out.println("\n=========================================");
            System.out.printf(">>> 恭喜您! 订单提交成功，最终支付金额：%.2f 元%n", finalPrice);
            System.out.println(">>> 您的购物车已清空，感谢您的购买！");
            System.out.println("=========================================");
        } else {
            System.out.println(">>> 结账失败，发生未知错误。");
        }
    }
    /**
     * 查看用户的历史订单记录
     */
    private static void handleViewOrderHistory() {
        System.out.println("\n--- 历史订单记录 ---");

        List<Order> orders = userService.viewMyOrderHistory(currentUser.getUsername());

        if (orders.isEmpty()) {
            System.out.println(">>> 您目前还没有历史订单记录。");
            return;
        }

        System.out.printf("%-15s | %-10s | %-15s | %-10s%n", "订单ID", "总价", "时间", "商品数量");
        System.out.println("-----------------|------------|-----------------|------------");

        for (Order order : orders) {
            System.out.printf("%-15s | %-10.2f | %-15s | %-10d%n",
                    order.getOrderId(),
                    order.getFinalPrice(),
                    order.getCheckoutTime().toLocalTime().toString().substring(0, 8), // 只显示时间
                    order.getItems().size() // 订单中商品种类数
            );
        }
        System.out.println("---------------------------------------------------------");
    }

    // MainApp.java 新增方法

    /**
     * 查看当前用户的优惠券库
     */
    private static Boolean handleViewMyCoupons() {
        System.out.println("\n--- 我的专属优惠券库 ---");

        List<Coupon> coupons = userService.viewMyCoupons(currentUser.getUsername());

        if (coupons.isEmpty()) {
            System.out.println(">>> 您的优惠券库是空的。购物满 200 元可随机获得一张优惠券！");
            return false;
        }

        System.out.println("-----------------------------------------------------");
        coupons.forEach(coupon -> {
            System.out.println(" " + coupon.toString());
        });
        System.out.println("-----------------------------------------------------");
        return true;
    }
    // --- 管理员子菜单 ---

    private static void adminMenu() {
        while (true) {
            System.out.println("\n========== 管理员界面 ==========");
            System.out.println("1. 添加商品");
            System.out.println("2. 修改商品信息");
            System.out.println("3. 删除商品");
            System.out.println("4. 查看商品列表 (可排序)");
            System.out.println("5. 查看用户账号列表");
            System.out.println("6. 删除用户");
            System.out.println("7. 高级功能");
            System.out.println("8. 退出管理员系统");
            System.out.println("================================");
            System.out.print("请选择操作 (输入1-8): ");

            String choice = scanner.next();
            try {
                switch (choice) {
                    case "1":
                        handleAddGood();
                        break;
                    case "2":
                        handleUpdateGood();
                        break;
                    case "3":
                        handleDeleteGood();
                        break;
                    case "4":
                        handleViewGoodList();
                        break;
                    case "5":
                        handleViewUserList();
                        break;
                    case "6":
                        handleDeleteUser();
                        break;
                    case "7":
                        advancedAdminMenu(); // <-- 调用高级功能子菜单
                        break;
                    case "8":
                        System.out.println(">>> 已退出管理员系统，返回主菜单。");
                        return;
                    default:
                        System.out.println(">>> 无效的选择，请重新输入。");
                }
            } catch (Exception e) {
                System.out.println(">>> 输入错误，请确保输入的是有效选项。");
                scanner.nextLine();
            }
        }
    }
    // MainApp.java 新增方法

    /**
     * 显示并处理管理员的高级功能子菜单
     */
    private static void advancedAdminMenu() {
        while (true) {
            System.out.println("\n========== 🚀 高级运营管理中心 ==========");
            System.out.println("1. 查询指定用户记录 (订单&购物车)");
            System.out.println("2. 生成销售数据分析报告 (BI)");
            System.out.println("3. 创建新优惠券模板");
            System.out.println("4. 批量发放优惠券 (群发福利)");
            System.out.println("5. 库存健康预警 (实用)");
            System.out.println("6. 用户价值分析排行榜 (创新)");
            System.out.println("7. ⚡️ 注册新管理员 (权限操作)");
            System.out.println("8. ⚡️ 显示所有用户账户和密码 (敏感)");
            System.out.println("9. ⚡️ 显示所有管理员账户和密码 (敏感)");
            System.out.println("0. 返回管理员主菜单");
            System.out.println("=======================================");
            System.out.print("请选择操作: ");

            String choice = scanner.next();
            try {
                switch (choice) {
                    case "1": handleQueryUserOrdersAndCart(); break;
                    case "2": advancedAdminService.generateSalesAnalysisReport(); break;
                    case "3": handleCreateCustomCoupon(); break;
                    case "4": handleBatchDistributeCoupon(); break;
                    case "5": advancedAdminService.checkInventoryHealth(); break;
                    case "6": advancedAdminService.analyzeUserValue(); break;
                    case "7": handleAdminRegistration(); break; // <-- 调用新方法
                    case "8": handleViewUserAccounts(); break;   // <-- 调用新方法
                    case "9": handleViewAdminAccounts(); break; // <-- 调用新方法
                    case "0": return;
                    default: System.out.println(">>> 无效选择。");
                }
            } catch (Exception e) {
                System.out.println(">>> 输入错误。");
                scanner.nextLine();
            }
        }
    }
    /**
     * 【管理员功能实现：查询指定用户历史订单及购物车】
     * 引导管理员输入用户名，查询并显示其历史订单和当前购物车状态。
     */
    private static void handleQueryUserOrdersAndCart() {
        System.out.println("\n--- 查询用户历史订单及购物车 ---");

        System.out.print("请输入要查询的用户名 (输入 0 返回): ");
        String username = scanner.next();

        if (username.equals("0")) {
            return;
        }

        System.out.println("\n=============================================");
        System.out.println("   用户: [" + username + "] 详细记录");
        System.out.println("=============================================");

        // --- 1. 查询并显示历史订单 ---
        List<Order> orders = advancedAdminService.viewUserOrderHistoryByUsername(username);

        if (orders.isEmpty()) {
            System.out.println("\n>>> [历史订单]: 该用户尚无已完成的订单记录。");
        } else {
            System.out.println("\n--- 历史订单记录 (已完成) ---");

            System.out.printf("%-15s | %-10s | %-24s | %-5s%n", "订单ID", "总价", "时间", "种类"); // 调整表头
            System.out.println("-----------------|------------|--------------------------|------");

            for (Order order : orders) {
                // 打印格式优化：合并日期和时间
                String dateTime = order.getCheckoutTime().toLocalDate().toString() +
                        " " +
                        order.getCheckoutTime().toLocalTime().toString().substring(0, 8);

                System.out.printf("%-15s | %-10.2f | %-24s | %-5d%n",
                        order.getOrderId(),
                        order.getFinalPrice(),
                        dateTime,
                        order.getItems().size() // 订单中商品种类数
                );
            }
            System.out.println("----------------------------------------------------------");
        }


        // --- 2. 查询并显示当前购物车 --- <-- 确保这部分逻辑被包含
        List<ShopCartItem> cartItems = advancedAdminService.viewUserCartByUsername(username);

        if (cartItems.isEmpty()) {
            System.out.println("\n>>> [当前购物车]: 该用户购物车为空或用户不存在。");
        } else {
            System.out.println("\n--- 当前购物车 (未结账) ---");

            double userTotal = 0.0;
            System.out.printf("%-5s | %-15s | %-10s | %-5s | %-10s%n", "ID", "名称", "单价", "数量", "小计");
            System.out.println("------|-----------------|------------|------|------------");

            for (ShopCartItem item : cartItems) {
                double subtotal = item.getPrice() * item.getQuantity();
                userTotal += subtotal;
                System.out.printf("%-5d | %-15s | %-10.2f | %-5d | %-10.2f%n",
                        item.getGoodId(), item.getName(), item.getPrice(), item.getQuantity(), subtotal);
            }

            System.out.println("---------------------------------------------------------");
            System.out.printf("  当前购物车总金额：%.2f 元%n", userTotal);
        }

        System.out.println("\n--- 记录查询完毕 ---");
    }
    /**
     * 处理创建自定义优惠券
     */
    private static void handleCreateCustomCoupon() {
        System.out.println("\n--- 创建新优惠券 ---");
        System.out.print("请输入优惠券代码 (如 NEWYEAR): ");
        String code = scanner.next();

        System.out.print("请选择类型 (1.满减券 2.折扣券): ");
        int type = scanner.nextInt();
        boolean isDiscount = (type == 2);

        double value, minSpend;
        if (isDiscount) {
            System.out.print("请输入折扣率 (如 0.8 代表8折): ");
            value = scanner.nextDouble();
            minSpend = 0; // 折扣券通常无门槛，或者您可以自定义
        } else {
            System.out.print("请输入减免金额: ");
            value = scanner.nextDouble();
            System.out.print("请输入最低消费门槛: ");
            minSpend = scanner.nextDouble();
        }

        boolean success = advancedAdminService.createCustomCoupon(code, isDiscount, value, minSpend);
        if (success) {
            System.out.println(">>> ✅ 优惠券模板 [" + code + "] 创建成功！");
        } else {
            System.out.println(">>> ❌ 创建失败，该代码已存在。");
        }
    }

    /**
     * 处理批量发放优惠券
     */
    private static void handleBatchDistributeCoupon() {
        System.out.println("\n--- 批量发放优惠券 ---");
        // 先展示现有模板
        System.out.println("当前可用模板: ");
        com.mall.service.DataStore.getAvailableCouponTypes().forEach(c -> System.out.println(c));

        System.out.print("\n请输入要发放的优惠券代码: ");
        String code = scanner.next();

        System.out.println("正在发放中...");
        int count = advancedAdminService.batchDistributeCoupon(code);

        if (count == -1) {
            System.out.println(">>> ❌ 发放失败，优惠券模板不存在。");
        } else {
            System.out.println(">>> 🎉 成功向 " + count + " 位用户发放了福利！");
        }
    }
    // MainApp.java 新增方法

    /**
     * 【高级功能实现：注册新管理员】
     * 需要进行管理员用户名和密码验证才能执行。
     */
    private static void handleAdminRegistration() {
        System.out.println("\n--- 注册新管理员 (需权限验证) ---");

        System.out.print("请输入您的管理员用户名进行验证: ");
        String currentAdminUsername = scanner.next();
        System.out.print("请输入您的管理员密码进行验证: ");
        String currentAdminPassword = scanner.next();

        // 验证输入的账户是否是系统中的有效管理员
        if (!adminService.adminLogin(currentAdminUsername, currentAdminPassword)) {
            System.out.println(">>> ❌ 权限验证失败：用户名或密码错误。");
            return;
        }

        System.out.println(">>> ✅ 权限验证通过，请继续注册新管理员。");

        System.out.print("请输入新管理员用户名: ");
        String newUsername = scanner.next();
        System.out.print("请输入新管理员密码: ");
        String newPassword = scanner.next();

        if (adminService.registerAdmin(newUsername, newPassword)) {
            System.out.println(">>> 🎉 新管理员 [" + newUsername + "] 注册成功！");
        } else {
            System.out.println(">>> ❌ 注册失败，管理员用户名已存在。");
        }
    }

    /**
     * 【高级功能实现：显示所有用户账户和密码】
     * 需权限验证。
     */
    private static void handleViewUserAccounts() {
        System.out.println("\n--- 显示所有用户账户和密码 (需权限验证) ---");

        System.out.print("请输入您的管理员用户名进行验证: ");
        String adminUsername = scanner.next();
        System.out.print("请输入您的管理员密码进行验证: ");
        String adminPassword = scanner.next();

        if (!adminService.adminLogin(adminUsername, adminPassword)) {
            System.out.println(">>> ❌ 权限验证失败：用户名或密码错误。");
            return;
        }

        System.out.println(">>> ✅ 权限验证通过。");

        List<User> users = advancedAdminService.viewAllUsersWithPasswords();

        if (users.isEmpty()) {
            System.out.println(">>> 当前系统内没有用户。");
            return;
        }

        System.out.printf("%-15s | %-15s%n", "用户名", "密码");
        System.out.println("-----------------|-----------------");
        for (User user : users) {
            System.out.printf("%-15s | %-15s%n", user.getUsername(), user.getPassword());
        }
        System.out.println("-----------------------------------");
    }

    /**
     * 【高级功能实现：显示所有管理员账户和密码】
     * 需权限验证。
     */
    private static void handleViewAdminAccounts() {
        System.out.println("\n--- 显示所有管理员账户和密码 (需权限验证) ---");

        System.out.print("请输入您的管理员用户名进行验证: ");
        String adminUsername = scanner.next();
        System.out.print("请输入您的管理员密码进行验证: ");
        String adminPassword = scanner.next();

        // 验证用户输入的用户名和密码是否是系统中的管理员
        if (!adminService.adminLogin(adminUsername, adminPassword)) {
            System.out.println(">>> ❌ 权限验证失败：用户名或密码错误。");
            return;
        }

        System.out.println(">>> ✅ 权限验证通过。");

        List<Admin> admins = advancedAdminService.viewAllAdminsWithPasswords();

        System.out.printf("%-15s | %-15s%n", "管理员名", "密码");
        System.out.println("-----------------|-----------------");
        for (Admin admin : admins) {
            System.out.printf("%-15s | %-15s%n", admin.getSupername(), admin.getPassword());
        }
        System.out.println("-----------------------------------");
    }
    // --- 管理员功能实现 ---

    private static void handleAddGood() {
        System.out.println("\n--- 添加商品 ---");
        System.out.print("请输入商品ID: ");
        int id = scanner.nextInt();
        System.out.print("请输入商品名称: ");
        String name = scanner.next();
        System.out.print("请输入商品价格: ");
        double price = scanner.nextDouble();
        System.out.print("请输入商品库存: ");
        int num = scanner.nextInt();

        if (adminService.addGood(id, name, price, num)) {
            System.out.println(">>> 商品添加成功!");
        } else {
            System.out.println(">>> 添加失败! 商品ID [" + id + "] 已存在。");
        }
    }

    private static void handleUpdateGood() {
        System.out.println("\n--- 修改商品信息 ---");
        System.out.print("请输入要修改的商品ID: ");
        int id = scanner.nextInt();

        // 重新获取所有新信息
        System.out.print("请输入新的商品名称: ");
        String name = scanner.next();
        System.out.print("请输入新的商品价格: ");
        double price = scanner.nextDouble();
        System.out.print("请输入新的商品库存: ");
        int num = scanner.nextInt();

        if (adminService.updateGood(id, name, price, num)) {
            System.out.println(">>> 商品信息修改成功!");
        } else {
            System.out.println(">>> 修改失败! 商品ID [" + id + "] 不存在。");
        }
    }

    private static void handleDeleteGood() {
        System.out.println("\n--- 删除商品 ---");
        System.out.print("请输入要删除的商品ID: ");
        int id = scanner.nextInt();

        if (adminService.deleteGood(id)) {
            System.out.println(">>> 商品ID [" + id + "] 删除成功!");
        } else {
            System.out.println(">>> 删除失败! 商品ID不存在。");
        }
    }

    private static void handleViewGoodList() {
        System.out.println("\n--- 查看商品列表 ---");
        System.out.print("是否按价格升序排序 (Y/N)? ");
        String sortChoice = scanner.next().trim().toUpperCase();
        boolean sortByPrice = sortChoice.equals("Y");

        List<Good> goods = adminService.viewGoodList(sortByPrice);

        // 打印商品列表
        System.out.printf("%-5s | %-15s | %-10s | %-5s%n", "ID", "名称", "价格", "库存");
        System.out.println("------|-----------------|------------|------");
        for (Good good : goods) {
            System.out.printf("%-5d | %-15s | %-10.2f | %-5d%n",
                    good.getId(), good.getName(), good.getPrice(), good.getNum());
        }
        System.out.println("----------------------------------------");
    }

    private static void handleViewUserList() {
        System.out.println("\n--- 用户列表 ---");
        List<User> users = adminService.viewAllUsers();

        if (users.isEmpty()) {
            System.out.println(">>> 当前系统内没有用户。");
            return;
        }

        System.out.printf("%s \n", "用户名");
        for (User user : users) {
            // 注意：实际项目中密码不应直接显示，这里为了方便演示
            System.out.printf("%s \n", user.getUsername());
        }
    }
    private static void handleDeleteUser() {
        System.out.println("\n--- 删除用户 ---");
        System.out.print("请输入要删除的用户名: ");
        String username = scanner.next();

        if (adminService.deleteUser(username)) {
            System.out.println(">>> 用户 [" + username + "] 及其购物车信息删除成功!");
        } else {
            System.out.println(">>> 删除失败! 用户名不存在。");
        }
    }
}