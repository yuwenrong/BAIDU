package com.example.baidu.promotion.dto;

import com.example.baidu.promotion.enums.RuleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * 促销活动请求DTO
 */
public class PromotionRequest {

    @NotBlank(message = "活动名称不能为空")
    @Size(max = 255, message = "活动名称长度不能超过255个字符")
    private String name;

    @Size(max = 1000, message = "活动描述长度不能超过1000个字符")
    private String description;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    @NotNull(message = "规则类型不能为空")
    private RuleType ruleType;

    private String ruleConfig;

    // 构造函数
    public PromotionRequest() {
    }

    public PromotionRequest(String name, String description, LocalDateTime startTime, 
                          LocalDateTime endTime, RuleType ruleType, String ruleConfig) {
        this.name = name;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.ruleType = ruleType;
        this.ruleConfig = ruleConfig;
    }

    // Getter和Setter方法
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public RuleType getRuleType() {
        return ruleType;
    }

    public void setRuleType(RuleType ruleType) {
        this.ruleType = ruleType;
    }

    public String getRuleConfig() {
        return ruleConfig;
    }

    public void setRuleConfig(String ruleConfig) {
        this.ruleConfig = ruleConfig;
    }

    // 业务验证方法
    public boolean isValid() {
        return startTime != null && endTime != null && endTime.isAfter(startTime);
    }
}