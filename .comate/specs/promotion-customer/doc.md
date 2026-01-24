# C端促销功能需求文档

## 1. 需求概述
为促销平台添加C端用户功能，包括优惠券领取核销、多活动优惠叠加计算和自定义规则引擎。

## 2. 核心功能模块

### 2.1 优惠券领取与核销
- 用户优惠券领取接口
- 优惠券核销验证
- 使用记录和状态更新
- 防刷机制和领取限制

### 2.2 多活动优惠叠加计算
- 支持多个促销活动同时计算
- 优先级规则配置
- 优惠冲突处理
- 最终价格计算

### 2.3 自定义规则引擎
- 规则解析和执行引擎
- 支持多种规则类型组合
- 实时规则计算
- 扩展性设计

## 3. 技术架构方案

### 3.1 规则引擎设计
- 规则配置：JSON格式规则定义
- 执行引擎：基于Spring EL表达式
- 优先级管理：规则优先级配置
- 结果聚合：多规则结果合并

### 3.2 优惠计算流程
1. 获取用户可用优惠券
2. 获取适用促销活动
3. 按优先级执行规则计算
4. 合并优惠结果
5. 返回最终价格

### 3.3 API设计
- POST /api/customer/coupons/{couponId}/claim - 领取优惠券
- POST /api/customer/orders/calculate - 计算订单优惠
- POST /api/customer/coupons/{couponId}/use - 使用优惠券

## 4. 影响文件

### 4.1 新增文件
- src/main/java/com/example/baidu/promotion/engine/RuleEngine.java
- src/main/java/com/example/baidu/promotion/engine/RuleContext.java
- src/main/java/com/example/baidu/promotion/engine/RuleResult.java
- src/main/java/com/example/baidu/promotion/dto/OrderRequest.java
- src/main/java/com/example/baidu/promotion/dto/OrderResponse.java
- src/main/java/com/example/baidu/promotion/controller/CustomerController.java

### 4.2 修改文件
- src/main/java/com/example/baidu/promotion/service/CouponService.java
- src/main/java/com/example/baidu/promotion/service/impl/CouponServiceImpl.java
- src/main/java/com/example/baidu/promotion/service/PromotionService.java
- src/main/java/com/example/baidu/promotion/service/impl/PromotionServiceImpl.java

## 5. 实现细节

### 5.1 规则引擎核心类
```java
public class RuleEngine {
    public RuleResult execute(RuleContext context, List<RuleConfig> rules) {
        // 规则执行逻辑
    }
}

public class RuleContext {
    private Order order;
    private List<Coupon> coupons;
    private User user;
    // 上下文信息
}

public class RuleResult {
    private BigDecimal originalAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private List<AppliedPromotion> appliedPromotions;
}
```

### 5.2 优惠计算服务
```java
public interface PromotionCalculationService {
    OrderResponse calculateOrder(OrderRequest request);
    OrderResponse applyCoupon(Long orderId, Long couponId);
}
```

## 6. 预期成果
- 完整的C端优惠功能API
- 支持复杂规则计算的引擎
- 高性能的优惠计算服务
- 可扩展的架构设计