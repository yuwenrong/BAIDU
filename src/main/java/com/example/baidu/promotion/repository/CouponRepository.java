package com.example.baidu.promotion.repository;

import com.example.baidu.promotion.entity.Coupon;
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
 * 优惠券数据访问接口
 */
@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {

    /**
     * 根据活动ID查询优惠券
     */
    List<Coupon> findByActivityId(Long activityId);
    
    /**
     * 根据活动ID分页查询优惠券
     */
    Page<Coupon> findByActivityId(Long activityId, Pageable pageable);
    
    /**
     * 根据券码查询优惠券
     */
    Optional<Coupon> findByCode(String code);
    
    /**
     * 根据状态查询优惠券
     */
    List<Coupon> findByStatus(CouponStatus status);
    
    /**
     * 查询指定活动下指定状态的优惠券
     */
    List<Coupon> findByActivityIdAndStatus(Long activityId, CouponStatus status);
    
    /**
     * 查询有效期内的优惠券
     */
    @Query("SELECT c FROM Coupon c WHERE " +
           "c.validFrom <= :now AND c.validTo >= :now AND " +
           "c.status = com.example.baidu.promotion.enums.CouponStatus.UNUSED")
    List<Coupon> findValidCoupons(@Param("now") LocalDateTime now);
    
    /**
     * 查询已过期的优惠券
     */
    @Query("SELECT c FROM Coupon c WHERE " +
           "c.validTo < :now AND " +
           "c.status = com.example.baidu.promotion.enums.CouponStatus.UNUSED")
    List<Coupon> findExpiredCoupons(@Param("now") LocalDateTime now);
    
    /**
     * 查询需要状态更新的优惠券（已过期但状态未更新）
     */
    @Query("SELECT c FROM Coupon c WHERE " +
           "c.validTo < :now AND " +
           "c.status = com.example.baidu.promotion.enums.CouponStatus.UNUSED")
    List<Coupon> findCouponsNeedStatusUpdate(@Param("now") LocalDateTime now);
    
    /**
     * 统计优惠券使用情况
     */
    @Query("SELECT c.status, COUNT(c) FROM Coupon c WHERE c.activityId = :activityId GROUP BY c.status")
    List<Object[]> countByStatusGroup(@Param("activityId") Long activityId);
    
    /**
     * 统计活动优惠券总数
     */
    @Query("SELECT COUNT(c) FROM Coupon c WHERE c.activityId = :activityId")
    Long countByActivityId(@Param("activityId") Long activityId);
    
    /**
     * 统计活动已使用优惠券数量
     */
    @Query("SELECT COALESCE(SUM(c.usedQuantity), 0) FROM Coupon c WHERE c.activityId = :activityId")
    Long sumUsedQuantityByActivityId(@Param("activityId") Long activityId);
    
    /**
     * 批量查询优惠券
     */
    List<Coupon> findByCodeIn(List<String> codes);
    
    /**
     * 检查券码是否已存在
     */
    boolean existsByCode(String code);
    
    /**
     * 查询剩余数量大于0的优惠券
     */
    @Query("SELECT c FROM Coupon c WHERE " +
           "c.totalQuantity > c.usedQuantity AND " +
           "c.status = com.example.baidu.promotion.enums.CouponStatus.UNUSED")
    List<Coupon> findAvailableCoupons();
}