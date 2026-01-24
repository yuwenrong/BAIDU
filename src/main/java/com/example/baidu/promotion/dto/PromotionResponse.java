package com.example.baidu.promotion.dto;

import com.example.baidu.promotion.enums.PromotionStatus;
import com.example.baidu.promotion.enums.RuleType;

import java.time.LocalDateTime;

/**
 * 促销活动响应DTO
 */
public class PromotionResponse {

    private Long id;
    private String name;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private PromotionStatus status;
    private RuleType ruleType;
    private String ruleConfig;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean active;

    // 构造函数
    public PromotionResponse() {
    }
    public PromotionResponse(Long id, String name, String description, LocalDateTime startTime, 
                           LocalDateTime endTime, PromotionStatus status, RuleType ruleType, 
                           String ruleConfig, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.ruleType = ruleType;
        this.ruleConfig = ruleConfig;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.active = calculateActiveStatus();
    }

    // Getter和Setter方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public PromotionStatus getStatus() {
        return status;
    }

    public void setStatus(PromotionStatus status) {
        this.status = status;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    // 业务方法
    private boolean calculateActiveStatus() {
        if (status != PromotionStatus.ACTIVE) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(startTime) && now.isBefore(endTime);
    }

    public boolean isExpired() {
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(endTime);
    }

    public boolean isUpcoming() {
        LocalDateTime now = LocalDateTime.now();
        return now.isBefore(startTime) && status == PromotionStatus.PUBLISHED;
    }

    @Override
    public String toString() {
        return "PromotionResponse{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", status=" + status +
                ", active=" + active +
                '}';
    }
}