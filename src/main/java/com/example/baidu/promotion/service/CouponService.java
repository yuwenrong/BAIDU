package com.example.baidu.promotion.service;

import com.example.baidu.promotion.entity.Coupon;
import java.util.List;

/**
 * 优惠券服务接口
 */
public interface CouponService {

    /**
     * 根据活动ID获取优惠券列表
     */
    List<Coupon> getCouponsByActivity(Long activityId);

    /**
     * 根据券码获取优惠券详情
     */
    Coupon getCouponByCode(String code);

    /**
     * 生成优惠券
     */
    List<Coupon> generateCoupons(Long activityId, Integer quantity);

    /**
     * 更新优惠券状态
     */
    Coupon updateCouponStatus(Long id, String status);

    /**
     * 获取用户可用优惠券
     */
    List<Coupon> getValidUserCoupons(Long userId);

    /**
     * 分配优惠券给用户
     */
    Coupon assignCouponToUser(Long couponId, Long userId);

    /**
     * 使用优惠券
     */
    Coupon useCoupon(Long couponId, Long userId, Long orderId);

    /**
     * 更新过期优惠券状态
     */
    void updateExpiredCoupons();

    /**
     * 检查优惠券是否可用
     */
    boolean isCouponValid(Long couponId, Long userId);

    /**
     * 获取用户所有优惠券
     */
    List<Coupon> getUserCoupons(Long userId);

    /**
     * 获取用户未使用优惠券
     */
    List<Coupon> getUserUnusedCoupons(Long userId);

    /**
     * 获取用户已使用优惠券
     */
    List<Coupon> getUserUsedCoupons(Long userId);

    /**
     * 检查用户是否达到领取限制
     */
    boolean canUserClaimCoupon(Long userId, Long couponId);

    /**
     * 批量核销优惠券
     */
    List<Coupon> useCoupons(List<Long> couponIds, Long userId, Long orderId);

    /**
     * 撤销优惠券使用
     */
    Coupon revokeCouponUsage(Long couponId, Long userId);
}