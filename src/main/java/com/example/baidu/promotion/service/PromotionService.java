package com.example.baidu.promotion.service;

import com.example.baidu.promotion.dto.PromotionRequest;
import com.example.baidu.promotion.dto.PromotionResponse;
import com.example.baidu.promotion.entity.PromotionActivity;
import com.example.baidu.promotion.enums.PromotionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 促销活动服务接口
 */
public interface PromotionService {

    /**
     * 创建促销活动
     */
    PromotionActivity createPromotion(PromotionRequest request);

    /**
     * 更新促销活动
     */
    PromotionActivity updatePromotion(Long id, PromotionRequest request);

    /**
     * 删除促销活动
     */
    void deletePromotion(Long id);

    /**
     * 根据ID获取促销活动
     */
    PromotionActivity getPromotionById(Long id);

    /**
     * 获取所有促销活动
     */
    List<PromotionActivity> getAllPromotions();

    /**
     * 分页查询促销活动
     */
    Page<PromotionActivity> getPromotions(Pageable pageable);

    /**
     * 根据状态查询促销活动
     */
    List<PromotionActivity> getPromotionsByStatus(PromotionStatus status);

    /**
     * 根据名称搜索促销活动
     */
    List<PromotionActivity> searchPromotions(String keyword);

    /**
     * 获取当前有效的促销活动
     */
    List<PromotionActivity> getActivePromotions();

    /**
     * 发布促销活动
     */
    PromotionActivity publishPromotion(Long id);

    /**
     * 取消促销活动
     */
    PromotionActivity cancelPromotion(Long id);

    /**
     * 检查活动名称是否已存在
     */
    boolean existsByName(String name);

    /**
     * 检查活动名称是否已存在（排除指定ID）
     */
    boolean existsByNameAndIdNot(String name, Long excludeId);

    /**
     * 更新活动状态（根据时间自动更新）
     */
    void updatePromotionStatuses();

    /**
     * 统计活动数量
     */
    long countPromotions();

    /**
     * 统计指定状态的活动数量
     */
    long countPromotionsByStatus(PromotionStatus status);
}