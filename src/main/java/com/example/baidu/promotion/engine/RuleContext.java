package com.example.baidu.promotion.engine;

import com.example.baidu.promotion.entity.Coupon;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 规则执行上下文
 */
public class RuleContext {
    
    private Long userId;
    private BigDecimal orderAmount;
    private Integer itemQuantity;
    private List<Coupon> availableCoupons;
    private Map<String, Object> customData;
    
    // 构造函数
    public RuleContext() {}
    
    public RuleContext(Long userId, BigDecimal orderAmount) {
        this.userId = userId;
        this.orderAmount = orderAmount;
    }
    
    // Getter和Setter方法
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public BigDecimal getOrderAmount() {
        return orderAmount;
    }
    
    public void setOrderAmount(BigDecimal orderAmount) {
        this.orderAmount = orderAmount;
    }
    
    public Integer getItemQuantity() {
        return itemQuantity;
    }
    
    public void setItemQuantity(Integer itemQuantity) {
        this.itemQuantity = itemQuantity;
    }
    
    public List<Coupon> getAvailableCoupons() {
        return availableCoupons;
    }
    
    public void setAvailableCoupons(List<Coupon> availableCoupons) {
        this.availableCoupons = availableCoupons;
    }
    
    public Map<String, Object> getCustomData() {
        return customData;
    }
    
    public void setCustomData(Map<String, Object> customData) {
        this.customData = customData;
    }
    
    // 工具方法
    public void addCustomData(String key, Object value) {
        if (this.customData == null) {
            this.customData = new java.util.HashMap<>();
        }
        this.customData.put(key, value);
    }
    
    public Object getCustomData(String key) {
        return this.customData != null ? this.customData.get(key) : null;
    }
    
    public boolean hasCoupons() {
        return availableCoupons != null && !availableCoupons.isEmpty();
    }
    
    public int getCouponCount() {
        return availableCoupons != null ? availableCoupons.size() : 0;
    }
    
    @Override
    public String toString() {
        return "RuleContext{" +
                "userId=" + userId +
                ", orderAmount=" + orderAmount +
                ", itemQuantity=" + itemQuantity +
                ", couponCount=" + getCouponCount() +
                '}';
    }
}