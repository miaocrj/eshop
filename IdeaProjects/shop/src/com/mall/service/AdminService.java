package com.mall.service;

import com.mall.shopdb.Admin;
import com.mall.shopdb.Good;
import com.mall.shopdb.User;
import com.mall.shopdb.ShopCartItem;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// 管理员服务类：处理所有与管理员权限相关的业务逻辑
public class AdminService {

    // 获取内存数据列表的引用
    private List<Admin> adminList = DataStore.getAdminList();
    private List<Good> goodList = DataStore.getGoodList();
    private List<User> userList = DataStore.getUserList();
    /**
     * 【功能：管理员登录】
     * 验证输入的管理员账户和密码是否匹配 DataStore 中的预设账户。
     * @param supername 管理员用户名
     * @param password 密码
     * @return 登录成功返回 true，失败返回 false
     */
    public boolean adminLogin(String supername, String password) {
        // 遍历管理员列表进行匹配
        for (Admin admin : adminList) {
            if (admin.getSupername().equals(supername) && admin.getPassword().equals(password)) {
                return true; // 登录成功
            }
        }
        return false; // 登录失败
    }

    // --- 商品管理功能 ---

    /**
     * 【功能：添加商品】
     * @param id 商品ID
     * @param name 商品名称
     * @param price 价格
     * @param num 库存
     * @return 添加成功返回 true，商品ID已存在返回 false
     */
    public boolean addGood(int id, String name, double price, int num) {
        // 检查商品ID是否已存在
        boolean idExists = goodList.stream().anyMatch(g -> g.getId() == id);
        if (idExists) {
            return false;
        }

        Good newGood = new Good(id, name, price, num);
        goodList.add(newGood); // 直接操作 DataStore 中的列表，即时保存
        return true;
    }

    /**
     * 【功能：修改商品】
     * @param id 要修改的商品ID
     * @param name 新名称
     * @param price 新价格
     * @param num 新库存
     * @return 修改成功返回 true，商品不存在返回 false
     */
    public boolean updateGood(int id, String name, double price, int num) {
        // 查找商品
        Optional<Good> goodOpt = goodList.stream().filter(g -> g.getId() == id).findFirst();

        if (goodOpt.isPresent()) {
            Good goodToUpdate = goodOpt.get();
            // 更新属性
            goodToUpdate.setName(name);
            goodToUpdate.setPrice(price);
            goodToUpdate.setNum(num);
            return true; // 修改成功
        }
        return false; // 商品不存在
    }

    /**
     * 【功能：删除商品】
     * @param id 要删除的商品ID
     * @return 删除成功返回 true，商品不存在返回 false
     */
    public boolean deleteGood(int id) {
        // 使用 removeIf 方法进行高效删除
        // 它是 List 接口提供的方法，可以根据条件删除元素
        return goodList.removeIf(good -> good.getId() == id);
    }

    /**
     * 【功能：查看商品列表】
     * @param sortByPrice 是否按价格排序 (true: 升序，false: 不排序)
     * @return 商品列表
     */
    public List<Good> viewGoodList(boolean sortByPrice) {
        if (sortByPrice) {
            // 使用 Comparator 接口对列表进行排序
            goodList.sort(Comparator.comparingDouble(Good::getPrice));
        }
        return goodList;
    }

    // --- 用户管理功能 ---

    /**
     * 【功能：查看所有用户】
     * @return 用户列表
     */
    public List<User> viewAllUsers() {
        return userList;
    }

    /**
     * 【功能：删除用户】
     * @param username 要删除的用户名
     * @return 删除成功返回 true，用户不存在返回 false
     */
    public boolean deleteUser(String username) {
        // 同时删除用户账户和他们的购物车信息
        DataStore.getShoppingCarts().remove(username); // 删除购物车信息
        return userList.removeIf(user -> user.getUsername().equals(username)); // 删除用户账户
    }
    // AdminService.java (在其他管理功能方法后添加)

    /**
     * 【功能：注册新管理员】 (新增方法)
     * @param supername 管理员用户名
     * @param password 密码
     * @return 注册成功返回 true，用户名已存在返回 false
     */
    public boolean registerAdmin(String supername, String password) {
        // 检查用户名是否已存在
        boolean exists = adminList.stream().anyMatch(a -> a.getSupername().equals(supername));
        if (exists) {
            return false; // 用户名已存在
        }
        // 添加新管理员到列表中
        adminList.add(new Admin(supername, password));
        return true; // 注册成功
    }
}