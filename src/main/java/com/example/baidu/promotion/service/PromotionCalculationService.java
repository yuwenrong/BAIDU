package com.example.baidu.promotion.service;

import com.example.baidu.promotion.dto.OrderRequest;
import com.example.baidu.promotion.dto.OrderResponse;

/**
 * 促销计算服务接口
 */
public interface PromotionCalculationService {
    
    /**
     * 计算订单优惠
     */
    OrderResponse calculateOrder(OrderRequest request);
    
    /**
     * 应用优惠券到订单
     */
    OrderResponse applyCoupon(Long orderId, Long couponId);
    
    /**
     * 移除订单优惠券
     */
    OrderResponse removeCoupon(Long orderId, Long couponId);
    
    /**
     * 重新计算订单优惠
     */
    OrderResponse recalculateOrder(Long orderId);
}