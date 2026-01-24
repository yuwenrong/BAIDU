package com.example.baidu.promotion.dto;

import java.math.BigDecimal;

/**
 * 已应用优惠记录
 */
public class AppliedPromotion {
    
    private String promotionName;
    private String description;
    private BigDecimal discountAmount;
    private String ruleType;
    
    // 构造函数
    public AppliedPromotion() {}
    
    public AppliedPromotion(String promotionName, String description, BigDecimal discountAmount) {
        this.promotionName = promotionName;
        this.description = description;
        this.discountAmount = discountAmount;
    }
    
    public AppliedPromotion(String promotionName, String description, 
                          BigDecimal discountAmount, String ruleType) {
        this.promotionName = promotionName;
        this.description = description;
        this.discountAmount = discountAmount;
        this.ruleType = ruleType;
    }
    
    // Getter和Setter方法
    public String getPromotionName() {
        return promotionName;
    }
    
    public void setPromotionName(String promotionName) {
        this.promotionName = promotionName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }
    
    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }
    
    public String getRuleType() {
        return ruleType;
    }
    
    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }
    
    // 业务方法
    public boolean isDiscount() {
        return discountAmount != null && discountAmount.compareTo(BigDecimal.ZERO) > 0;
    }
    
    @Override
    public String toString() {
        return "AppliedPromotion{" +
                "promotionName='" + promotionName + '\'' +
                ", discountAmount=" + discountAmount +
                ", ruleType='" + ruleType + '\'' +
                '}';
    }
}