package com.example.baidu.promotion.controller;

import com.example.baidu.promotion.entity.Coupon;
import com.example.baidu.promotion.service.CouponService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 优惠券REST控制器
 */
@RestController
@RequestMapping("/api/coupons")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    /**
     * 根据活动ID获取优惠券列表
     */
    @GetMapping("/activity/{activityId}")
    public ResponseEntity<List<Coupon>> getCouponsByActivity(@PathVariable Long activityId) {
        List<Coupon> coupons = couponService.getCouponsByActivity(activityId);
        return ResponseEntity.ok(coupons);
    }

    /**
     * 根据券码获取优惠券详情
     */
    @GetMapping("/code/{code}")
    public ResponseEntity<Coupon> getCouponByCode(@PathVariable String code) {
        Coupon coupon = couponService.getCouponByCode(code);
        return ResponseEntity.ok(coupon);
    }

    /**
     * 生成优惠券
     */
    @PostMapping("/generate")
    public ResponseEntity<List<Coupon>> generateCoupons(
            @RequestParam Long activityId,
            @RequestParam Integer quantity) {
        List<Coupon> coupons = couponService.generateCoupons(activityId, quantity);
        return ResponseEntity.ok(coupons);
    }

    /**
     * 更新优惠券状态
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Coupon> updateCouponStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        Coupon coupon = couponService.updateCouponStatus(id, status);
        return ResponseEntity.ok(coupon);
    }

    /**
     * 获取用户可用优惠券
     */
    @GetMapping("/user/{userId}/valid")
    public ResponseEntity<List<Coupon>> getValidUserCoupons(@PathVariable Long userId) {
        List<Coupon> coupons = couponService.getValidUserCoupons(userId);
        return ResponseEntity.ok(coupons);
    }

    /**
     * 分配优惠券给用户
     */
    @PostMapping("/assign")
    public ResponseEntity<Coupon> assignCouponToUser(
            @RequestParam Long couponId,
            @RequestParam Long userId) {
        Coupon coupon = couponService.assignCouponToUser(couponId, userId);
        return ResponseEntity.ok(coupon);
    }
}