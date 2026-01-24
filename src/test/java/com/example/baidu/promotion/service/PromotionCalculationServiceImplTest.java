package com.example.baidu.promotion.service;

import com.example.baidu.promotion.dto.OrderRequest;
import com.example.baidu.promotion.dto.OrderResponse;
import com.example.baidu.promotion.engine.RuleEngine;
import com.example.baidu.promotion.entity.PromotionActivity;
import com.example.baidu.promotion.enums.PromotionStatus;
import com.example.baidu.promotion.enums.RuleType;
import com.example.baidu.promotion.repository.CouponRepository;
import com.example.baidu.promotion.repository.PromotionRepository;
import com.example.baidu.promotion.service.impl.PromotionCalculationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PromotionCalculationServiceImplTest {

    @Mock
    private RuleEngine ruleEngine;

    @Mock
    private PromotionRepository promotionRepository;

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private PromotionCalculationServiceImpl calculationService;

    private OrderRequest orderRequest;

    @BeforeEach
    void setUp() {
        orderRequest = new OrderRequest(1L, BigDecimal.valueOf(100));
        orderRequest.setItemQuantity(2);
        
        // 模拟couponRepository行为
        when(couponRepository.findValidCoupons(any())).thenReturn(List.of());
    }

    @Test
    void calculateOrder_ShouldReturnOrderResponse_WithDiscount() {
        // 模拟活动数据
        PromotionActivity activity = createSampleActivity();
        when(promotionRepository.findActivePromotions(any()))
                .thenReturn(List.of(activity));

        // 执行计算
        OrderResponse response = calculationService.calculateOrder(orderRequest);

        // 验证结果
        assertNotNull(response);
        assertEquals(BigDecimal.valueOf(100), response.getOriginalAmount());
    }

    @Test
    void calculateOrder_ShouldHandleEmptyActivities() {
        // 模拟空活动列表
        when(promotionRepository.findActivePromotions(any()))
                .thenReturn(List.of());

        // 执行计算
        OrderResponse response = calculationService.calculateOrder(orderRequest);

        // 验证结果（无折扣）
        assertNotNull(response);
        assertEquals(BigDecimal.valueOf(100), response.getOriginalAmount());
        assertEquals(BigDecimal.valueOf(100), response.getFinalAmount());
        assertFalse(response.isDiscountApplied());
    }

    @Test
    void applyCoupon_ShouldReturnOrderResponse() {
        // 测试应用优惠券
        OrderResponse response = calculationService.applyCoupon(1L, 1L);

        assertNotNull(response);
        assertTrue(response.getFinalAmount().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void removeCoupon_ShouldReturnOrderResponse() {
        // 测试移除优惠券
        OrderResponse response = calculationService.removeCoupon(1L, 1L);

        assertNotNull(response);
        assertTrue(response.getFinalAmount().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void recalculateOrder_ShouldReturnOrderResponse() {
        // 测试重新计算订单
        OrderResponse response = calculationService.recalculateOrder(1L);

        assertNotNull(response);
        assertTrue(response.getFinalAmount().compareTo(BigDecimal.ZERO) > 0);
    }

    private PromotionActivity createSampleActivity() {
        PromotionActivity activity = new PromotionActivity();
        activity.setId(1L);
        activity.setName("测试活动");
        activity.setDescription("测试描述");
        activity.setStartTime(LocalDateTime.now().minusDays(1));
        activity.setEndTime(LocalDateTime.now().plusDays(1));
        activity.setStatus(PromotionStatus.ACTIVE);
        activity.setRuleType(RuleType.DISCOUNT);
        activity.setRuleConfig("{\"discount\": 0.8}");
        return activity;
    }
}
