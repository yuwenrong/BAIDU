package com.example.baidu.promotion.engine;

import com.example.baidu.promotion.enums.RuleType;

/**
 * 规则配置
 */
public class RuleConfig {
    
    private String ruleId;
    private String ruleName;
    private RuleType ruleType;
    private Integer priority = 0;
    private String conditionExpression;
    private String actionExpression;
    private String description;
    private boolean enabled = true;
    
    // 构造函数
    public RuleConfig() {}
    
    public RuleConfig(String ruleId, String ruleName, RuleType ruleType) {
        this.ruleId = ruleId;
        this.ruleName = ruleName;
        this.ruleType = ruleType;
    }
    
    // Getter和Setter方法
    public String getRuleId() {
        return ruleId;
    }
    
    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }
    
    public String getRuleName() {
        return ruleName;
    }
    
    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }
    
    public RuleType getRuleType() {
        return ruleType;
    }
    
    public void setRuleType(RuleType ruleType) {
        this.ruleType = ruleType;
    }
    
    public Integer getPriority() {
        return priority;
    }
    
    public void setPriority(Integer priority) {
        this.priority = priority;
    }
    
    public String getConditionExpression() {
        return conditionExpression;
    }
    
    public void setConditionExpression(String conditionExpression) {
        this.conditionExpression = conditionExpression;
    }
    
    public String getActionExpression() {
        return actionExpression;
    }
    
    public void setActionExpression(String actionExpression) {
        this.actionExpression = actionExpression;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    // 验证方法
    public boolean isValid() {
        return ruleId != null && ruleName != null && ruleType != null && 
               conditionExpression != null && actionExpression != null;
    }
    
    @Override
    public String toString() {
        return "RuleConfig{" +
                "ruleId='" + ruleId + '\'' +
                ", ruleName='" + ruleName + '\'' +
                ", ruleType=" + ruleType +
                ", priority=" + priority +
                ", enabled=" + enabled +
                '}';
    }
}