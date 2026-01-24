package com.example.baidu.promotion.service.impl;

import com.example.baidu.promotion.entity.Coupon;
import com.example.baidu.promotion.entity.UserCoupon;
import com.example.baidu.promotion.enums.CouponStatus;
import com.example.baidu.promotion.exception.PromotionException;
import com.example.baidu.promotion.repository.CouponRepository;
import com.example.baidu.promotion.repository.UserCouponRepository;
import com.example.baidu.promotion.service.CouponService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 优惠券服务实现类
 */
@Service
@Transactional
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final UserCouponRepository userCouponRepository;

    public CouponServiceImpl(CouponRepository couponRepository, 
                           UserCouponRepository userCouponRepository) {
        this.couponRepository = couponRepository;
        this.userCouponRepository = userCouponRepository;
    }

    @Override
    public List<Coupon> getCouponsByActivity(Long activityId) {
        return couponRepository.findByActivityId(activityId);
    }

    @Override
    public Coupon getCouponByCode(String code) {
        return couponRepository.findByCode(code)
                .orElseThrow(() -> new PromotionException("优惠券不存在: " + code));
    }

    @Override
    public List<Coupon> generateCoupons(Long activityId, Integer quantity) {
        // 生成指定数量的优惠券
        // 这里简化实现，实际应该批量生成并保存
        for (int i = 0; i < quantity; i++) {
            Coupon coupon = new Coupon();
            coupon.setActivityId(activityId);
            coupon.setCode(generateCouponCode());
            coupon.setFaceValue(null); // 需要根据活动设置面值
            coupon.setValidFrom(LocalDateTime.now());
            coupon.setValidTo(LocalDateTime.now().plusDays(30));
            coupon.setStatus(CouponStatus.UNUSED);
            couponRepository.save(coupon);
        }
        return getCouponsByActivity(activityId);
    }

    @Override
    public Coupon updateCouponStatus(Long id, String status) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new PromotionException("优惠券不存在: " + id));
        coupon.setStatus(CouponStatus.valueOf(status.toUpperCase()));
        return couponRepository.save(coupon);
    }

    @Override
    public List<Coupon> getValidUserCoupons(Long userId) {
        // 这里简化实现，实际应该查询用户关联的有效优惠券
        return couponRepository.findValidCoupons(LocalDateTime.now());
    }

    @Override
    public Coupon assignCouponToUser(Long couponId, Long userId) {
        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new PromotionException("优惠券不存在: " + couponId));
        
        // 检查优惠券是否可分配
        if (coupon.getStatus() != CouponStatus.UNUSED) {
            throw new PromotionException("优惠券不可用: " + couponId);
        }

        // 创建用户优惠券关系
        UserCoupon userCoupon = new UserCoupon(userId, couponId);
        userCouponRepository.save(userCoupon);

        return coupon;
    }

    @Override
    public Coupon useCoupon(Long couponId, Long userId, Long orderId) {
        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new PromotionException("优惠券不存在: " + couponId));
        
        // 检查优惠券是否可用
        if (!coupon.canUse(null)) { // 这里简化金额检查
            throw new PromotionException("优惠券不可用: " + couponId);
        }

        // 标记优惠券为已使用
        coupon.markAsUsed();
        couponRepository.save(coupon);

        // 更新用户优惠券关系
        UserCoupon userCoupon = userCouponRepository.findByUserIdAndCouponId(userId, couponId)
                .orElseThrow(() -> new PromotionException("用户未领取该优惠券"));
        userCoupon.markAsUsed(orderId);
        userCouponRepository.save(userCoupon);

        return coupon;
    }

    @Override
    public void updateExpiredCoupons() {
        LocalDateTime now = LocalDateTime.now();
        List<Coupon> expiredCoupons = couponRepository.findExpiredCoupons(now);
        
        for (Coupon coupon : expiredCoupons) {
            coupon.markAsExpired();
            couponRepository.save(coupon);
        }
    }

    @Override
    public boolean isCouponValid(Long couponId, Long userId) {
        try {
            Coupon coupon = couponRepository.findById(couponId)
                    .orElseThrow(() -> new PromotionException("优惠券不存在"));
            
            // 检查用户是否拥有该优惠券
            boolean userHasCoupon = userCouponRepository.existsByUserIdAndCouponId(userId, couponId);
            
            return coupon.isValid() && userHasCoupon;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public List<Coupon> getUserCoupons(Long userId) {
        return userCouponRepository.findByUserId(userId).stream()
                .map(userCoupon -> couponRepository.findById(userCoupon.getCouponId())
                        .orElse(null))
                .filter(coupon -> coupon != null)
                .toList();
    }

    @Override
    public List<Coupon> getUserUnusedCoupons(Long userId) {
        return getUserCoupons(userId).stream()
                .filter(coupon -> coupon.getStatus() == CouponStatus.UNUSED)
                .filter(Coupon::isValid)
                .toList();
    }

    @Override
    public List<Coupon> getUserUsedCoupons(Long userId) {
        return getUserCoupons(userId).stream()
                .filter(coupon -> coupon.getStatus() == CouponStatus.USED)
                .toList();
    }

    @Override
    public boolean canUserClaimCoupon(Long userId, Long couponId) {
        // 检查用户是否已经领取过该优惠券
        if (userCouponRepository.existsByUserIdAndCouponId(userId, couponId)) {
            return false;
        }
        
        // 检查用户领取数量限制（这里简化实现）
        long userCouponCount = userCouponRepository.countByUserId(userId);
        return userCouponCount < 10; // 每个用户最多领取10张优惠券
    }

    @Override
    public List<Coupon> useCoupons(List<Long> couponIds, Long userId, Long orderId) {
        return couponIds.stream()
                .map(couponId -> useCoupon(couponId, userId, orderId))
                .toList();
    }

    @Override
    public Coupon revokeCouponUsage(Long couponId, Long userId) {
        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new PromotionException("优惠券不存在: " + couponId));
        
        // 撤销使用状态
        if (coupon.getStatus() == CouponStatus.USED) {
            coupon.setStatus(CouponStatus.UNUSED);
            coupon.setUsedQuantity(coupon.getUsedQuantity() - 1);
        }
        
        // 更新用户优惠券关系
        userCouponRepository.findByUserIdAndCouponId(userId, couponId)
                .ifPresent(userCoupon -> {
                    userCoupon.setStatus(CouponStatus.UNUSED);
                    userCoupon.setUseTime(null);
                    userCoupon.setOrderId(null);
                    userCouponRepository.save(userCoupon);
                });
        
        return couponRepository.save(coupon);
    }

    /**
     * 生成优惠券码
     */
    private String generateCouponCode() {
        return "CPN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}