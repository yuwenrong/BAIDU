package com.example.baidu.promotion.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单请求DTO
 */
public class OrderRequest {
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @NotNull(message = "订单金额不能为空")
    @Positive(message = "订单金额必须大于0")
    private BigDecimal orderAmount;
    
    private Integer itemQuantity = 1;
    
    private List<Long> couponIds;
    
    private String promoCode;
    
    // 构造函数
    public OrderRequest() {}
    
    public OrderRequest(Long userId, BigDecimal orderAmount) {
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
    
    public List<Long> getCouponIds() {
        return couponIds;
    }
    
    public void setCouponIds(List<Long> couponIds) {
        this.couponIds = couponIds;
    }
    
    public String getPromoCode() {
        return promoCode;
    }
    
    public void setPromoCode(String promoCode) {
        this.promoCode = promoCode;
    }
    
    // 业务方法
    public boolean hasCoupons() {
        return couponIds != null && !couponIds.isEmpty();
    }
    
    public int getCouponCount() {
        return couponIds != null ? couponIds.size() : 0;
    }
    
    @Override
    public String toString() {
        return "OrderRequest{" +
                "userId=" + userId +
                ", orderAmount=" + orderAmount +
                ", itemQuantity=" + itemQuantity +
                ", couponCount=" + getCouponCount() +
                '}';
    }
}