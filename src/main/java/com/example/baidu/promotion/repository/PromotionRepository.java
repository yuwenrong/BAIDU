package com.example.baidu.promotion.repository;

import com.example.baidu.promotion.entity.PromotionActivity;
import com.example.baidu.promotion.enums.PromotionStatus;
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
 * 促销活动数据访问接口
 */
@Repository
public interface PromotionRepository extends JpaRepository<PromotionActivity, Long> {

    /**
     * 根据状态查询促销活动
     */
    List<PromotionActivity> findByStatus(PromotionStatus status);
    
    /**
     * 根据状态分页查询促销活动
     */
    Page<PromotionActivity> findByStatus(PromotionStatus status, Pageable pageable);
    
    /**
     * 根据名称模糊查询
     */
    List<PromotionActivity> findByNameContainingIgnoreCase(String name);
    
    /**
     * 查询指定时间段内的活动
     */
    @Query("SELECT p FROM PromotionActivity p WHERE " +
           "(p.startTime BETWEEN :start AND :end OR " +
           "p.endTime BETWEEN :start AND :end OR " +
           "(p.startTime <= :start AND p.endTime >= :end))")
    List<PromotionActivity> findActivitiesInTimeRange(
            @Param("start") LocalDateTime start, 
            @Param("end") LocalDateTime end);
    
    /**
     * 查询当前有效的活动（进行中且未结束）
     */
    @Query("SELECT p FROM PromotionActivity p WHERE " +
           "p.status = com.example.baidu.promotion.enums.PromotionStatus.ACTIVE AND " +
           "p.startTime <= :now AND p.endTime >= :now")
    List<PromotionActivity> findActivePromotions(@Param("now") LocalDateTime now);
    
    /**
     * 查询需要状态更新的活动（时间到了但状态未更新）
     */
    @Query("SELECT p FROM PromotionActivity p WHERE " +
           "((p.startTime <= :now AND p.status = com.example.baidu.promotion.enums.PromotionStatus.PUBLISHED) OR " +
           "(p.endTime <= :now AND p.status = com.example.baidu.promotion.enums.PromotionStatus.ACTIVE))")
    List<PromotionActivity> findPromotionsNeedStatusUpdate(@Param("now") LocalDateTime now);
    
    /**
     * 根据规则类型查询活动
     */
    List<PromotionActivity> findByRuleType(String ruleType);
    
    /**
     * 统计不同状态的活动数量
     */
    @Query("SELECT p.status, COUNT(p) FROM PromotionActivity p GROUP BY p.status")
    List<Object[]> countByStatusGroup();
    
    /**
     * 检查名称是否已存在（排除当前ID）
     */
    @Query("SELECT COUNT(p) > 0 FROM PromotionActivity p WHERE p.name = :name AND p.id <> :excludeId")
    boolean existsByNameAndIdNot(@Param("name") String name, @Param("excludeId") Long excludeId);
    
    /**
     * 检查名称是否已存在
     */
    boolean existsByName(String name);
    
    /**
     * 根据ID列表查询活动
     */
    List<PromotionActivity> findByIdIn(List<Long> ids);
}