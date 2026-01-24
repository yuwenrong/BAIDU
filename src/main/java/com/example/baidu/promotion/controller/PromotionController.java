package com.example.baidu.promotion.controller;

import com.example.baidu.promotion.dto.PromotionRequest;
import com.example.baidu.promotion.dto.PromotionResponse;
import com.example.baidu.promotion.entity.PromotionActivity;
import com.example.baidu.promotion.enums.PromotionStatus;
import com.example.baidu.promotion.service.PromotionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 促销活动REST控制器
 */
@RestController
@RequestMapping("/api/promotions")
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    /**
     * 创建促销活动
     */
    @PostMapping
    public ResponseEntity<PromotionResponse> createPromotion(
            @Valid @RequestBody PromotionRequest request) {
        PromotionActivity activity = promotionService.createPromotion(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertToResponse(activity));
    }

    /**
     * 获取所有促销活动
     */
    @GetMapping
    public ResponseEntity<List<PromotionResponse>> getAllPromotions(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {

        if (status != null || keyword != null) {
            // 条件查询
            List<PromotionActivity> activities;
            if (status != null && keyword != null) {
                // 状态和关键词组合查询
                activities = promotionService.searchPromotions(keyword).stream()
                        .filter(activity -> activity.getStatus().name().equalsIgnoreCase(status))
                        .collect(Collectors.toList());
            } else if (status != null) {
                // 按状态查询
                activities = promotionService.getPromotionsByStatus(
                        PromotionStatus.valueOf(status.toUpperCase()));
            } else {
                // 按关键词查询
                activities = promotionService.searchPromotions(keyword);
            }
            return ResponseEntity.ok(activities.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList()));
        } else {
            // 分页查询
            Pageable pageable = PageRequest.of(page, size, 
                    Sort.Direction.fromString(sortDirection), sortBy);
            Page<PromotionActivity> activityPage = promotionService.getPromotions(pageable);
            return ResponseEntity.ok(activityPage.getContent().stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList()));
        }
    }

    /**
     * 根据ID获取促销活动
     */
    @GetMapping("/{id}")
    public ResponseEntity<PromotionResponse> getPromotionById(@PathVariable Long id) {
        PromotionActivity activity = promotionService.getPromotionById(id);
        return ResponseEntity.ok(convertToResponse(activity));
    }

    /**
     * 更新促销活动
     */
    @PutMapping("/{id}")
    public ResponseEntity<PromotionResponse> updatePromotion(
            @PathVariable Long id, 
            @Valid @RequestBody PromotionRequest request) {
        PromotionActivity activity = promotionService.updatePromotion(id, request);
        return ResponseEntity.ok(convertToResponse(activity));
    }

    /**
     * 删除促销活动
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePromotion(@PathVariable Long id) {
        promotionService.deletePromotion(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 发布促销活动
     */
    @PostMapping("/{id}/publish")
    public ResponseEntity<PromotionResponse> publishPromotion(@PathVariable Long id) {
        PromotionActivity activity = promotionService.publishPromotion(id);
        return ResponseEntity.ok(convertToResponse(activity));
    }

    /**
     * 取消促销活动
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<PromotionResponse> cancelPromotion(@PathVariable Long id) {
        PromotionActivity activity = promotionService.cancelPromotion(id);
        return ResponseEntity.ok(convertToResponse(activity));
    }

    /**
     * 获取当前有效的促销活动
     */
    @GetMapping("/active")
    public ResponseEntity<List<PromotionResponse>> getActivePromotions() {
        List<PromotionActivity> activities = promotionService.getActivePromotions();
        return ResponseEntity.ok(activities.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList()));
    }

    /**
     * 检查活动名称是否已存在
     */
    @GetMapping("/check-name")
    public ResponseEntity<Boolean> checkNameExists(
            @RequestParam String name,
            @RequestParam(required = false) Long excludeId) {
        boolean exists;
        if (excludeId != null) {
            exists = promotionService.existsByNameAndIdNot(name, excludeId);
        } else {
            exists = promotionService.existsByName(name);
        }
        return ResponseEntity.ok(exists);
    }

    /**
     * 统计活动数量
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countPromotions(
            @RequestParam(required = false) String status) {
        long count;
        if (status != null) {
            count = promotionService.countPromotionsByStatus(
                    PromotionStatus.valueOf(status.toUpperCase()));
        } else {
            count = promotionService.countPromotions();
        }
        return ResponseEntity.ok(count);
    }

    /**
     * 转换实体为响应DTO
     */
    private PromotionResponse convertToResponse(PromotionActivity activity) {
        return new PromotionResponse(
                activity.getId(),
                activity.getName(),
                activity.getDescription(),
                activity.getStartTime(),
                activity.getEndTime(),
                activity.getStatus(),
                activity.getRuleType(),
                activity.getRuleConfig(),
                activity.getCreatedAt(),
                activity.getUpdatedAt()
        );
    }
}