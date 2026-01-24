# 促销平台需求文档

## 1. 需求概述
构建一个企业级的促销管理平台，支持多种促销活动的创建、管理和统计分析，为电商平台提供灵活的营销工具。

## 2. 核心功能模块

### 2.1 促销活动管理
- 活动创建：支持设置活动名称、描述、时间范围、适用商品范围、促销规则类型
- 活动状态管理：草稿、已发布、进行中、已结束、已取消五种状态流转
- 活动编辑和删除：支持修改活动参数，软删除无效活动
- 活动查询：按状态、时间范围、关键词等多维度筛选

### 2.2 促销规则引擎
- 满减规则：满X元减Y元，支持多阶梯满减
- 折扣规则：按百分比折扣（如8折）或固定金额折扣
- 买赠规则：买X送Y，支持赠品库存管理
- 组合优惠：支持多种规则组合使用，优先级配置
- 规则校验：冲突检测、重复校验、边界条件处理

### 2.3 优惠券管理
- 优惠券生成：批量生成唯一优惠券码，支持模板配置
- 券规则配置：使用门槛金额、有效期、适用商品类别限制
- 券状态管理：未领取、未使用、已使用、已过期、已作废
- 券发放管理：支持用户主动领取和系统自动发放

### 2.4 用户参与管理
- 用户领取记录：记录用户ID、领取时间、券状态
- 使用记录：使用时间、订单号、优惠金额、使用状态
- 参与限制：用户参与次数限制、防刷机制

### 2.5 数据统计分析
- 活动效果分析：参与人数、使用率、销售额提升幅度
- 优惠券统计：发放量、使用量、转化率、ROI分析
- 实时看板：活动进行中的实时数据监控

## 3. 技术架构方案

### 3.1 后端架构
- 基础框架：Spring Boot 4.0.2 + Spring Web + Spring Data JPA
- 数据存储：MySQL 8.0 关系型数据库
- 缓存层：Redis 7.0 缓存热点数据和优惠券码
- 分层架构：Controller层(API入口) → Service层(业务逻辑) → Repository层(数据访问)
- 异常处理：全局异常处理器统一返回格式

### 3.2 数据库设计
核心表结构：
- promotion_activities（促销活动表）：id, name, description, start_time, end_time, status, rule_type, rule_config
- promotion_rules（促销规则表）：id, activity_id, rule_type, condition_value, discount_value, priority
- coupons（优惠券表）：id, code, activity_id, face_value, min_order_amount, valid_from, valid_to, status
- user_coupons（用户券表）：id, user_id, coupon_id, receive_time, use_time, order_id, status
- usage_records（使用记录表）：id, user_id, activity_id, coupon_id, order_id, discount_amount, usage_time

### 3.3 API设计
RESTful API规范：
- GET /api/promotions - 获取促销活动列表
- POST /api/promotions - 创建新活动
- GET /api/promotions/{id} - 获取活动详情
- PUT /api/promotions/{id} - 更新活动
- DELETE /api/promotions/{id} - 删除活动
- GET /api/coupons - 优惠券管理接口
- POST /api/coupons/generate - 批量生成优惠券
- GET /api/statistics/activities - 活动统计数据

## 4. 影响文件

### 4.1 新增文件
- src/main/java/com/example/baidu/promotion/controller/PromotionController.java
- src/main/java/com/example/baidu/promotion/service/PromotionService.java
- src/main/java/com/example/baidu/promotion/service/impl/PromotionServiceImpl.java
- src/main/java/com/example/baidu/promotion/repository/PromotionRepository.java
- src/main/java/com/example/baidu/promotion/entity/PromotionActivity.java
- src/main/java/com/example/baidu/promotion/entity/Coupon.java
- src/main/java/com/example/baidu/promotion/entity/UserCoupon.java
- src/main/java/com/example/baidu/promotion/dto/PromotionRequest.java
- src/main/java/com/example/baidu/promotion/dto/PromotionResponse.java
- src/main/java/com/example/baidu/promotion/exception/PromotionException.java
- src/main/resources/application-prod.properties
- src/main/resources/schema.sql

### 4.2 修改文件
- pom.xml - 添加Spring Data JPA、MySQL Connector、Redis依赖
- src/main/resources/application.properties - 添加数据库和Redis配置

## 5. 实现细节

### 5.1 促销活动实体类
```java
@Entity
@Table(name = "promotion_activities")
public class PromotionActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Enumerated(EnumType.STRING)
    private PromotionStatus status;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type")
    private RuleType ruleType;
    
    @Column(name = "rule_config", columnDefinition = "JSON")
    private String ruleConfig;
    
    // getters, setters, constructors
}

public enum PromotionStatus {
    DRAFT, PUBLISHED, ACTIVE, ENDED, CANCELLED
}

public enum RuleType {
    FULL_REDUCTION, DISCOUNT, BUY_GIFT, COMPOSITE
}
```

### 5.2 促销服务接口
```java
public interface PromotionService {
    PromotionActivity createPromotion(PromotionRequest request);
    PromotionActivity updatePromotion(Long id, PromotionRequest request);
    void deletePromotion(Long id);
    List<PromotionActivity> getActivePromotions();
    PromotionActivity getPromotionById(Long id);
    List<PromotionActivity> searchPromotions(String keyword, PromotionStatus status);
    
    Coupon generateCoupon(Long activityId, Integer quantity);
    UserCoupon assignCouponToUser(Long couponId, Long userId);
    PromotionResult applyPromotion(Order order, Long userId);
}
```

### 5.3 REST控制器
```java
@RestController
@RequestMapping("/api/promotions")
public class PromotionController {
    
    private final PromotionService promotionService;
    
    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }
    
    @PostMapping
    public ResponseEntity<PromotionResponse> createPromotion(
            @Valid @RequestBody PromotionRequest request) {
        PromotionActivity activity = promotionService.createPromotion(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertToResponse(activity));
    }
    
    @GetMapping
    public ResponseEntity<List<PromotionResponse>> getPromotions(
            @RequestParam(required = false) String status) {
        List<PromotionActivity> activities = promotionService.searchPromotions(null, 
            status != null ? PromotionStatus.valueOf(status.toUpperCase()) : null);
        return ResponseEntity.ok(activities.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList()));
    }
    
    private PromotionResponse convertToResponse(PromotionActivity activity) {
        // 转换逻辑
    }
}
```

## 6. 边界条件与异常处理

### 6.1 业务校验
- 时间冲突：同一商品在同一时间段只能参与一个活动
- 库存限制：优惠券发放数量不能超过预设上限
- 状态流转：只能从草稿→发布→进行中→结束的正常流程
- 金额校验：满减门槛金额必须大于0，折扣必须在0-1之间

### 6.2 异常处理
```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(PromotionException.class)
    public ResponseEntity<ErrorResponse> handlePromotionException(PromotionException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(ex.getMessage(), ex.getErrorCode()));
    }
    
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("参数校验失败", "VALIDATION_ERROR"));
    }
}
```

## 7. 数据流动路径
1. 客户端发起HTTP请求 → 
2. Controller层接收并验证参数 → 
3. Service层执行业务逻辑和校验 → 
4. Repository层进行数据库操作 → 
5. 数据库持久化数据 → 
6. 返回处理结果给客户端

## 8. 预期成果
- 完整的RESTful API接口，支持前后端分离
- 灵活的促销规则配置系统
- 高性能的优惠券管理和发放机制
- 实时数据统计和监控能力
- 可扩展的架构设计，支持未来功能扩展