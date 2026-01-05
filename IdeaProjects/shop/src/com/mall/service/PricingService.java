package com.mall.service;

import com.mall.shopdb.Coupon;
import com.mall.shopdb.ShopCartItem;
import java.util.List;

// 定价服务类：负责所有价格计算和优惠券逻辑
public class PricingService {

    /**
     * 【核心功能：计算购物车原始总价】
     * 保持不变
     */
    public double calculateOriginalTotal(List<ShopCartItem> items) {
        double total = 0.0;
        for (ShopCartItem item : items) {
            total += item.getPrice() * item.getQuantity();
        }
        return total;
    }

    /**
     * 【核心功能：查找并验证优惠券】
     * @param username 当前用户
     * @param couponCode 用户输入的优惠券代码
     * @return 找到的且未使用的 Coupon 实例，否则返回 null
     */
    public Coupon validateAndFindUserCoupon(String username, String couponCode) {
        if (couponCode == null || couponCode.isEmpty()) {
            return null;
        }

        // 1. 获取该用户的优惠券列表
        List<Coupon> userCoupons = DataStore.getUserCoupons().get(username);

        if (userCoupons == null || userCoupons.isEmpty()) {
            return null;
        }

        // 2. 遍历查找匹配代码且未使用的优惠券
        for (Coupon coupon : userCoupons) {
            if (coupon.getCode().equalsIgnoreCase(couponCode)) {
                if (coupon.isUsed()) {
                    System.out.println(">>> [PricingService]: 优惠券 [" + couponCode + "] 已被使用。");
                    return null;
                }
                // 找到未使用的优惠券
                return coupon;
            }
        }

        System.out.println(">>> [PricingService]: 优惠券代码 [" + couponCode + "] 不在您的优惠券库中。");
        return null;
    }

    /**
     * 【核心功能：计算最终支付价格】
     * @param originalTotal 原始总价
     * @param coupon 已经验证可用的优惠券实例 (可能为 null)
     * @return 最终支付价格
     */
    public double calculateFinalPrice(double originalTotal, Coupon coupon) {
        if (originalTotal <= 0) {
            return 0.0;
        }

        double finalPrice = originalTotal;

        if (coupon == null) {
            return finalPrice;
        }

        // --- 应用优惠券逻辑 ---
        if (coupon.isDiscount()) {
            // 1. 折扣券 (isDiscount = true)
            finalPrice = originalTotal * coupon.getValue();
            System.out.printf(">>> [PricingService]: 应用折扣券 [%s] (%.0f折)，优惠金额：%.2f 元%n",
                    coupon.getCode(), coupon.getValue() * 10, originalTotal - finalPrice);

        } else {
            // 2. 满减券 (isDiscount = false)
            if (originalTotal >= coupon.getMinSpend()) {
                finalPrice = originalTotal - coupon.getValue();
                finalPrice = Math.max(0.1, finalPrice);
                System.out.printf(">>> [PricingService]: 应用满减券 [%s] (满 %.2f 减 %.2f)，成功减免：%.2f 元%n",
                        coupon.getCode(), coupon.getMinSpend(), coupon.getValue(), coupon.getValue());
            } else {
                System.out.printf(">>> [PricingService]: 满减券 [%s] 未达到门槛 (需 %.2f 元)，无法使用。%n",
                        coupon.getCode(), coupon.getMinSpend());
                // 优惠券无效，价格不变
            }
        }

        return Math.round(finalPrice * 100.0) / 100.0;
    }
}