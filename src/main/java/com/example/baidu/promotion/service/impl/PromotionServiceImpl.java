package com.example.baidu.promotion.service.impl;

import com.example.baidu.promotion.dto.PromotionRequest;
import com.example.baidu.promotion.entity.PromotionActivity;
import com.example.baidu.promotion.enums.PromotionStatus;
import com.example.baidu.promotion.exception.PromotionException;
import com.example.baidu.promotion.repository.PromotionRepository;
import com.example.baidu.promotion.service.PromotionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 促销活动服务实现类
 */
@Service
@Transactional
public class PromotionServiceImpl implements PromotionService {

    private final PromotionRepository promotionRepository;

    public PromotionServiceImpl(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    @Override
    public PromotionActivity createPromotion(PromotionRequest request) {
        // 验证请求参数
        validatePromotionRequest(request);

        // 检查名称是否已存在
        if (promotionRepository.existsByName(request.getName())) {
            throw new PromotionException("活动名称已存在: " + request.getName());
        }

        // 创建促销活动
        PromotionActivity activity = new PromotionActivity(
                request.getName(),
                request.getDescription(),
                request.getStartTime(),
                request.getEndTime(),
                request.getRuleType(),
                request.getRuleConfig()
        );

        return promotionRepository.save(activity);
    }

    @Override
    public PromotionActivity updatePromotion(Long id, PromotionRequest request) {
        // 验证请求参数
        validatePromotionRequest(request);

        // 获取现有活动
        PromotionActivity existingActivity = getPromotionById(id);

        // 检查状态是否允许修改
        if (existingActivity.getStatus() != PromotionStatus.DRAFT) {
            throw new PromotionException("只有草稿状态的活动可以修改");
        }

        // 检查名称是否已存在（排除当前活动）
        if (promotionRepository.existsByNameAndIdNot(request.getName(), id)) {
            throw new PromotionException("活动名称已存在: " + request.getName());
        }

        // 更新活动信息
        existingActivity.setName(request.getName());
        existingActivity.setDescription(request.getDescription());
        existingActivity.setStartTime(request.getStartTime());
        existingActivity.setEndTime(request.getEndTime());
        existingActivity.setRuleType(request.getRuleType());
        existingActivity.setRuleConfig(request.getRuleConfig());

        return promotionRepository.save(existingActivity);
    }

    @Override
    public void deletePromotion(Long id) {
        PromotionActivity activity = getPromotionById(id);
        
        // 检查状态是否允许删除
        if (activity.getStatus() != PromotionStatus.DRAFT && 
            activity.getStatus() != PromotionStatus.ENDED) {
            throw new PromotionException("只有草稿或已结束状态的活动可以删除");
        }

        promotionRepository.deleteById(id);
    }

    @Override
    public PromotionActivity getPromotionById(Long id) {
        return promotionRepository.findById(id)
                .orElseThrow(() -> new PromotionException("促销活动不存在: " + id));
    }

    @Override
    public List<PromotionActivity> getAllPromotions() {
        return promotionRepository.findAll();
    }

    @Override
    public Page<PromotionActivity> getPromotions(Pageable pageable) {
        return promotionRepository.findAll(pageable);
    }

    @Override
    public List<PromotionActivity> getPromotionsByStatus(PromotionStatus status) {
        return promotionRepository.findByStatus(status);
    }

    @Override
    public List<PromotionActivity> searchPromotions(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllPromotions();
        }
        return promotionRepository.findByNameContainingIgnoreCase(keyword.trim());
    }

    @Override
    public List<PromotionActivity> getActivePromotions() {
        return promotionRepository.findActivePromotions(LocalDateTime.now());
    }

    @Override
    public PromotionActivity publishPromotion(Long id) {
        PromotionActivity activity = getPromotionById(id);
        
        // 检查状态是否允许发布
        if (!activity.canPublish()) {
            throw new PromotionException("只有草稿状态的活动可以发布");
        }

        // 验证活动时间
        if (activity.getEndTime().isBefore(LocalDateTime.now())) {
            throw new PromotionException("活动结束时间不能早于当前时间");
        }

        activity.setStatus(PromotionStatus.PUBLISHED);
        return promotionRepository.save(activity);
    }

    @Override
    public PromotionActivity cancelPromotion(Long id) {
        PromotionActivity activity = getPromotionById(id);
        
        // 检查状态是否允许取消
        if (!activity.canCancel()) {
            throw new PromotionException("只有已发布或进行中的活动可以取消");
        }

        activity.setStatus(PromotionStatus.CANCELLED);
        return promotionRepository.save(activity);
    }

    @Override
    public boolean existsByName(String name) {
        return promotionRepository.existsByName(name);
    }

    @Override
    public boolean existsByNameAndIdNot(String name, Long excludeId) {
        return promotionRepository.existsByNameAndIdNot(name, excludeId);
    }

    @Override
    public void updatePromotionStatuses() {
        LocalDateTime now = LocalDateTime.now();
        List<PromotionActivity> activitiesToUpdate = promotionRepository
                .findPromotionsNeedStatusUpdate(now);

        for (PromotionActivity activity : activitiesToUpdate) {
            if (activity.getStartTime().isBefore(now) && 
                activity.getStatus() == PromotionStatus.PUBLISHED) {
                // 活动开始时间已到，状态更新为进行中
                activity.setStatus(PromotionStatus.ACTIVE);
            } else if (activity.getEndTime().isBefore(now) && 
                       activity.getStatus() == PromotionStatus.ACTIVE) {
                // 活动结束时间已到，状态更新为已结束
                activity.setStatus(PromotionStatus.ENDED);
            }
            promotionRepository.save(activity);
        }
    }

    @Override
    public long countPromotions() {
        return promotionRepository.count();
    }

    @Override
    public long countPromotionsByStatus(PromotionStatus status) {
        return promotionRepository.findByStatus(status).size();
    }

    // 私有方法
    private void validatePromotionRequest(PromotionRequest request) {
        if (request == null) {
            throw new PromotionException("请求参数不能为空");
        }

        if (!request.isValid()) {
            throw new PromotionException("活动时间设置无效，结束时间必须晚于开始时间");
        }

        if (request.getStartTime().isBefore(LocalDateTime.now())) {
            throw new PromotionException("活动开始时间不能早于当前时间");
        }
    }
}