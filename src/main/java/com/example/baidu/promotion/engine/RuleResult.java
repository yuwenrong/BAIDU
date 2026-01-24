package com.example.baidu.promotion.engine;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 规则执行结果
 */
public class RuleResult {
    
    private BigDecimal originalAmount;
    private BigDecimal discountAmount = BigDecimal.ZERO;
    private BigDecimal finalAmount;
    private List<AppliedRule> appliedRules = new ArrayList<>();
    private boolean applied = false;
    private String message;
    
    // 构造函数
    public RuleResult(BigDecimal originalAmount) {
        this.originalAmount = originalAmount;
        this.finalAmount = originalAmount;
    }
    
    // Getter和Setter方法
    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }
    
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }
    
    public BigDecimal getFinalAmount() {
        return finalAmount;
    }
    
    public List<AppliedRule> getAppliedRules() {
        return appliedRules;
    }
    
    public boolean isApplied() {
        return applied;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    // 业务方法
    public void applyDiscount(BigDecimal discount, String ruleName, String description) {
        this.discountAmount = this.discountAmount.add(discount);
        this.finalAmount = this.originalAmount.subtract(this.discountAmount);
        this.applied = true;
        
        AppliedRule appliedRule = new AppliedRule(ruleName, description, discount);
        appliedRules.add(appliedRule);
    }
    
    public void addAppliedRule(AppliedRule rule) {
        this.appliedRules.add(rule);
        this.discountAmount = this.discountAmount.add(rule.getDiscountAmount());
        this.finalAmount = this.originalAmount.subtract(this.discountAmount);
        this.applied = true;
    }
    
    public BigDecimal getDiscountRate() {
        if (originalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return discountAmount.divide(originalAmount, 4, BigDecimal.ROUND_HALF_UP);
    }
    
    // 应用的规则记录
    public static class AppliedRule {
        private String ruleName;
        private String description;
        private BigDecimal discountAmount;
        
        public AppliedRule(String ruleName, String description, BigDecimal discountAmount) {
            this.ruleName = ruleName;
            this.description = description;
            this.discountAmount = discountAmount;
        }
        
        // Getter方法
        public String getRuleName() {
            return ruleName;
        }
        
        public String getDescription() {
            return description;
        }
        
        public BigDecimal getDiscountAmount() {
            return discountAmount;
        }
        
        @Override
        public String toString() {
            return "AppliedRule{" +
                    "ruleName='" + ruleName + '\'' +
                    ", discountAmount=" + discountAmount +
                    '}';
        }
    }
    
    @Override
    public String toString() {
        return "RuleResult{" +
                "originalAmount=" + originalAmount +
                ", discountAmount=" + discountAmount +
                ", finalAmount=" + finalAmount +
                ", appliedRules=" + appliedRules +
                ", applied=" + applied +
                '}';
    }
}