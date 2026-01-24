package com.example.baidu.promotion.repository;

import com.example.baidu.promotion.entity.UserCoupon;
import com.example.baidu.promotion.enums.CouponStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 用户优惠券关系数据访问接口
 */
@Repository
public interface UserCouponRepository extends JpaRepository<UserCoupon, Long> {

    /**
     * 根据用户ID查询用户优惠券
     */
    List<UserCoupon> findByUserId(Long userId);
    
    /**
     * 根据用户ID分页查询用户优惠券
     */
    Page<UserCoupon> findByUserId(Long userId, Pageable pageable);
    
    /**
     * 根据用户ID和状态查询用户优惠券
     */
    List<UserCoupon> findByUserIdAndStatus(Long userId, CouponStatus status);
    
    /**
     * 根据用户ID和优惠券ID查询
     */
    Optional<UserCoupon> findByUserIdAndCouponId(Long userId, Long couponId);
    
    /**
     * 根据优惠券ID查询用户优惠券关系
     */
    List<UserCoupon> findByCouponId(Long couponId);
    
    /**
     * 查询用户可用的优惠券
     */
    @Query("SELECT uc FROM UserCoupon uc WHERE " +
           "uc.userId = :userId AND " +
           "uc.status = com.example.baidu.promotion.enums.CouponStatus.UNUSED AND " +
           "EXISTS (SELECT c FROM Coupon c WHERE " +
           "c.id = uc.couponId AND " +
           "c.validFrom <= :now AND c.validTo >= :now)")
    List<UserCoupon> findValidUserCoupons(
            @Param("userId") Long userId, 
            @Param("now") LocalDateTime now);
    
    /**
     * 查询已过期的用户优惠券
     */
    @Query("SELECT uc FROM UserCoupon uc WHERE " +
           "uc.userId = :userId AND " +
           "uc.status = com.example.baidu.promotion.enums.CouponStatus.UNUSED AND " +
           "EXISTS (SELECT c FROM Coupon c WHERE " +
           "c.id = uc.couponId AND " +
           "c.validTo < :now)")
    List<UserCoupon> findExpiredUserCoupons(
            @Param("userId") Long userId, 
            @Param("now") LocalDateTime now);
    
    /**
     * 统计用户优惠券使用情况
     */
    @Query("SELECT uc.status, COUNT(uc) FROM UserCoupon uc WHERE uc.userId = :userId GROUP BY uc.status")
    List<Object[]> countByStatusGroup(@Param("userId") Long userId);
    
    /**
     * 查询指定订单使用的优惠券
     */
    Optional<UserCoupon> findByOrderId(Long orderId);
    
    /**
     * 批量查询用户优惠券
     */
    List<UserCoupon> findByUserIdAndCouponIdIn(Long userId, List<Long> couponIds);
    
    /**
     * 检查用户是否已经领取过某个优惠券
     */
    boolean existsByUserIdAndCouponId(Long userId, Long couponId);
    
    /**
     * 统计用户领取的优惠券数量
     */
    Long countByUserId(Long userId);
    
    /**
     * 统计用户使用的优惠券数量
     */
    Long countByUserIdAndStatus(Long userId, CouponStatus status);
    
    /**
     * 查询需要状态更新的用户优惠券（关联的优惠券已过期）
     */
    @Query("SELECT uc FROM UserCoupon uc WHERE " +
           "uc.status = com.example.baidu.promotion.enums.CouponStatus.UNUSED AND " +
           "EXISTS (SELECT c FROM Coupon c WHERE " +
           "c.id = uc.couponId AND " +
           "c.validTo < :now)")
    List<UserCoupon> findUserCouponsNeedStatusUpdate(@Param("now") LocalDateTime now);
}