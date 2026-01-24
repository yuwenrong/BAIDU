package com.example.baidu.promotion.controller;

import com.example.baidu.promotion.dto.OrderRequest;
import com.example.baidu.promotion.dto.OrderResponse;
import com.example.baidu.promotion.service.CouponService;
import com.example.baidu.promotion.service.PromotionCalculationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * C端客户控制器
 */
@RestController
@RequestMapping("/api/customer")
public class CustomerController {
    
    private final PromotionCalculationService calculationService;
    private final CouponService couponService;
    
    public CustomerController(PromotionCalculationService calculationService,
                            CouponService couponService) {
        this.calculationService = calculationService;
        this.couponService = couponService;
    }
    
    /**
     * 计算订单优惠
     */
    @PostMapping("/orders/calculate")
    public ResponseEntity<OrderResponse> calculateOrder(
            @Valid @RequestBody OrderRequest request) {
        OrderResponse response = calculationService.calculateOrder(request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 领取优惠券
     */
    @PostMapping("/coupons/{couponId}/claim")
    public ResponseEntity<String> claimCoupon(
            @PathVariable Long couponId,
            @RequestParam Long userId) {
        try {
            couponService.assignCouponToUser(couponId, userId);
            return ResponseEntity.ok("优惠券领取成功");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("优惠券领取失败: " + e.getMessage());
        }
    }
    
    /**
     * 使用优惠券
     */
    @PostMapping("/coupons/{couponId}/use")
    public ResponseEntity<OrderResponse> useCoupon(
            @PathVariable Long couponId,
            @RequestParam Long userId,
            @RequestParam Long orderId) {
        try {
            couponService.useCoupon(couponId, userId, orderId);
            OrderResponse response = calculationService.recalculateOrder(orderId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(createErrorResponse("优惠券使用失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取用户可用优惠券
     */
    @GetMapping("/users/{userId}/coupons")
    public ResponseEntity<?> getUserCoupons(@PathVariable Long userId) {
        try {
            return ResponseEntity.ok(couponService.getValidUserCoupons(userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("获取优惠券失败: " + e.getMessage());
        }
    }
    
    /**
     * 应用优惠券到订单
     */
    @PostMapping("/orders/{orderId}/apply-coupon")
    public ResponseEntity<OrderResponse> applyCouponToOrder(
            @PathVariable Long orderId,
            @RequestParam Long couponId) {
        try {
            OrderResponse response = calculationService.applyCoupon(orderId, couponId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(createErrorResponse("应用优惠券失败: " + e.getMessage()));
        }
    }
    
    /**
     * 移除订单优惠券
     */
    @PostMapping("/orders/{orderId}/remove-coupon")
    public ResponseEntity<OrderResponse> removeCouponFromOrder(
            @PathVariable Long orderId,
            @RequestParam Long couponId) {
        try {
            OrderResponse response = calculationService.removeCoupon(orderId, couponId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(createErrorResponse("移除优惠券失败: " + e.getMessage()));
        }
    }
    
    /**
     * 创建错误响应
     */
    private OrderResponse createErrorResponse(String message) {
        OrderResponse response = new OrderResponse();
        response.setMessage(message);
        return response;
    }
}