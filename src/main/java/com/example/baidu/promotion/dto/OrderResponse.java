package com.example.baidu.promotion.dto;

import com.example.baidu.promotion.engine.RuleResult;
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单响应DTO
 */
public class OrderResponse {
    
    private Long orderId;
    private Long userId;
    private BigDecimal originalAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private List<AppliedPromotion> appliedPromotions;
    private boolean discountApplied;
    private String message;
    
    // 构造函数
    public OrderResponse() {}
    
    public OrderResponse(BigDecimal originalAmount, BigDecimal finalAmount) {
        this.originalAmount = originalAmount;
        this.finalAmount = finalAmount;
        this.discountAmount = originalAmount.subtract(finalAmount);
        this.discountApplied = discountAmount.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public OrderResponse(RuleResult ruleResult) {
        this.originalAmount = ruleResult.getOriginalAmount();
        this.discountAmount = ruleResult.getDiscountAmount();
        this.finalAmount = ruleResult.getFinalAmount();
        this.discountApplied = ruleResult.isApplied();
        
        if (ruleResult.getAppliedRules() != null) {
            this.appliedPromotions = ruleResult.getAppliedRules().stream()
                    .map(rule -> new AppliedPromotion(
                            rule.getRuleName(),
                            rule.getDescription(),
                            rule.getDiscountAmount()
                    ))
                    .toList();
        }
    }
    
    // Getter和Setter方法
    public Long getOrderId() {
        return orderId;
    }
    
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }
    
    public void setOriginalAmount(BigDecimal originalAmount) {
        this.originalAmount = originalAmount;
    }
    
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }
    
    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }
    
    public BigDecimal getFinalAmount() {
        return finalAmount;
    }
    
    public void setFinalAmount(BigDecimal finalAmount) {
        this.finalAmount = finalAmount;
    }
    
    public List<AppliedPromotion> getAppliedPromotions() {
        return appliedPromotions;
    }
    
    public void setAppliedPromotions(List<AppliedPromotion> appliedPromotions) {
        this.appliedPromotions = appliedPromotions;
    }
    
    public boolean isDiscountApplied() {
        return discountApplied;
    }
    
    public void setDiscountApplied(boolean discountApplied) {
        this.discountApplied = discountApplied;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    // 业务方法
    public BigDecimal getDiscountRate() {
        if (originalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return discountAmount.divide(originalAmount, 4, BigDecimal.ROUND_HALF_UP);
    }
    
    public int getAppliedPromotionCount() {
        return appliedPromotions != null ? appliedPromotions.size() : 0;
    }
    
    @Override
    public String toString() {
        return "OrderResponse{" +
                "originalAmount=" + originalAmount +
                ", discountAmount=" + discountAmount +
                ", finalAmount=" + finalAmount +
                ", discountRate=" + getDiscountRate() +
                ", appliedCount=" + getAppliedPromotionCount() +
                '}';
    }
}