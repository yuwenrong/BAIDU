package com.example.baidu.promotion.service.impl;

import com.example.baidu.promotion.dto.OrderRequest;
import com.example.baidu.promotion.dto.OrderResponse;
import com.example.baidu.promotion.engine.RuleConfig;
import com.example.baidu.promotion.engine.RuleContext;
import com.example.baidu.promotion.engine.RuleEngine;
import com.example.baidu.promotion.engine.RuleResult;
import com.example.baidu.promotion.entity.Coupon;
import com.example.baidu.promotion.entity.PromotionActivity;
import com.example.baidu.promotion.enums.RuleType;
import com.example.baidu.promotion.repository.CouponRepository;
import com.example.baidu.promotion.repository.PromotionRepository;
import com.example.baidu.promotion.service.PromotionCalculationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 促销计算服务实现
 */
@Service
@Transactional
public class PromotionCalculationServiceImpl implements PromotionCalculationService {
    
    private final RuleEngine ruleEngine;
    private final PromotionRepository promotionRepository;
    private final CouponRepository couponRepository;
    
    public PromotionCalculationServiceImpl(RuleEngine ruleEngine,
                                         PromotionRepository promotionRepository,
                                         CouponRepository couponRepository) {
        this.ruleEngine = ruleEngine;
        this.promotionRepository = promotionRepository;
        this.couponRepository = couponRepository;
    }
    
    @Override
    public OrderResponse calculateOrder(OrderRequest request) {
        // 创建规则上下文
        RuleContext context = createRuleContext(request);
        
        // 获取适用的规则配置
        List<RuleConfig> rules = getApplicableRules(request);
        
        // 执行规则计算
        RuleResult result = ruleEngine.execute(context, rules);
        
        return new OrderResponse(result);
    }
    
    @Override
    public OrderResponse applyCoupon(Long orderId, Long couponId) {
        // 这里简化实现，实际应该查询订单和优惠券信息
        // 然后重新计算订单优惠
        OrderRequest request = new OrderRequest(1L, BigDecimal.valueOf(100));
        return calculateOrder(request);
    }
    
    @Override
    public OrderResponse removeCoupon(Long orderId, Long couponId) {
        // 移除优惠券后重新计算
        OrderRequest request = new OrderRequest(1L, BigDecimal.valueOf(100));
        return calculateOrder(request);
    }
    
    @Override
    public OrderResponse recalculateOrder(Long orderId) {
        // 重新计算订单优惠
        OrderRequest request = new OrderRequest(1L, BigDecimal.valueOf(100));
        return calculateOrder(request);
    }
    
    /**
     * 创建规则执行上下文
     */
    private RuleContext createRuleContext(OrderRequest request) {
        RuleContext context = new RuleContext(request.getUserId(), request.getOrderAmount());
        context.setItemQuantity(request.getItemQuantity());
        
        // 获取用户可用优惠券
        if (request.hasCoupons()) {
            List<Coupon> coupons = couponRepository.findAllById(request.getCouponIds());
            context.setAvailableCoupons(coupons);
        } else {
            // 如果没有指定优惠券，获取用户所有可用优惠券
            List<Coupon> userCoupons = couponRepository.findValidCoupons(LocalDateTime.now());
            context.setAvailableCoupons(userCoupons);
        }
        
        // 添加自定义数据
        context.addCustomData("promoCode", request.getPromoCode());
        
        return context;
    }
    
    /**
     * 获取适用的规则配置
     */
    private List<RuleConfig> getApplicableRules(OrderRequest request) {
        List<RuleConfig> rules = new ArrayList<>();
        
        // 获取当前有效的促销活动
        List<PromotionActivity> activities = promotionRepository
                .findActivePromotions(LocalDateTime.now());
        
        // 转换活动为规则配置
        for (PromotionActivity activity : activities) {
            RuleConfig rule = convertToRuleConfig(activity);
            if (rule != null) {
                rules.add(rule);
            }
        }
        
        // 添加优惠券规则
        if (request.hasCoupons()) {
            List<Coupon> coupons = couponRepository.findAllById(request.getCouponIds());
            for (Coupon coupon : coupons) {
                RuleConfig rule = convertCouponToRuleConfig(coupon);
                if (rule != null) {
                    rules.add(rule);
                }
            }
        }
        
        return rules;
    }
    
    /**
     * 转换促销活动为规则配置
     */
    private RuleConfig convertToRuleConfig(PromotionActivity activity) {
        RuleConfig rule = new RuleConfig();
        rule.setRuleId("activity_" + activity.getId());
        rule.setRuleName(activity.getName());
        rule.setRuleType(activity.getRuleType());
        rule.setDescription(activity.getDescription());
        rule.setPriority(10); // 活动优先级较高
        
        // 根据规则类型设置表达式
        switch (activity.getRuleType()) {
            case DISCOUNT:
                rule.setConditionExpression("orderAmount >= 0");
                rule.setActionExpression("orderAmount * 0.2"); // 示例：8折
                break;
            case FULL_REDUCTION:
                rule.setConditionExpression("orderAmount >= 100");
                rule.setActionExpression("20"); // 满100减20
                break;
            case BUY_GIFT:
                rule.setConditionExpression("itemQuantity >= 2");
                rule.setActionExpression("0"); // 买赠不直接影响金额
                break;
            default:
                return null;
        }
        
        return rule;
    }
    
    /**
     * 转换优惠券为规则配置
     */
    private RuleConfig convertCouponToRuleConfig(Coupon coupon) {
        RuleConfig rule = new RuleConfig();
        rule.setRuleId("coupon_" + coupon.getId());
        rule.setRuleName("优惠券: " + coupon.getCode());
        rule.setRuleType(RuleType.DISCOUNT);
        rule.setDescription("优惠券折扣");
        rule.setPriority(5); // 优惠券优先级较低
        
        // 设置优惠券使用条件
        String condition = String.format("orderAmount >= %s && hasCoupons", 
                coupon.getMinOrderAmount());
        rule.setConditionExpression(condition);
        
        // 设置优惠券折扣动作
        rule.setActionExpression(coupon.getFaceValue().toString());
        
        return rule;
    }
}