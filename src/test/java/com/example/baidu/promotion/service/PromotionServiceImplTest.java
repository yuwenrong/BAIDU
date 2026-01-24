package com.example.baidu.promotion.service;

import com.example.baidu.promotion.dto.PromotionRequest;
import com.example.baidu.promotion.entity.PromotionActivity;
import com.example.baidu.promotion.enums.PromotionStatus;
import com.example.baidu.promotion.enums.RuleType;
import com.example.baidu.promotion.exception.PromotionException;
import com.example.baidu.promotion.repository.PromotionRepository;
import com.example.baidu.promotion.service.impl.PromotionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PromotionServiceImplTest {

    @Mock
    private PromotionRepository promotionRepository;

    @InjectMocks
    private PromotionServiceImpl promotionService;

    private PromotionRequest validRequest;
    private PromotionActivity sampleActivity;

    @BeforeEach
    void setUp() {
        validRequest = new PromotionRequest(
                "夏季大促销",
                "夏季商品优惠活动",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(30),
                RuleType.DISCOUNT,
                "{\"discount\": 0.8}"
        );

        sampleActivity = new PromotionActivity(
                "夏季大促销",
                "夏季商品优惠活动",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(30),
                RuleType.DISCOUNT,
                "{\"discount\": 0.8}"
        );
        sampleActivity.setId(1L);
    }

    @Test
    void createPromotion_ShouldReturnCreatedActivity() {
        when(promotionRepository.existsByName(any())).thenReturn(false);
        when(promotionRepository.save(any())).thenReturn(sampleActivity);

        PromotionActivity result = promotionService.createPromotion(validRequest);

        assertNotNull(result);
        assertEquals("夏季大促销", result.getName());
        verify(promotionRepository).save(any());
    }

    @Test
    void createPromotion_ShouldThrowException_WhenNameExists() {
        when(promotionRepository.existsByName(any())).thenReturn(true);

        assertThrows(PromotionException.class, () -> {
            promotionService.createPromotion(validRequest);
        });
    }

    @Test
    void createPromotion_ShouldThrowException_WhenInvalidTime() {
        PromotionRequest invalidRequest = new PromotionRequest(
                "无效活动",
                "无效时间活动",
                LocalDateTime.now().plusDays(10),
                LocalDateTime.now().plusDays(5), // 结束时间早于开始时间
                RuleType.DISCOUNT,
                "{\"discount\": 0.8}"
        );

        assertThrows(PromotionException.class, () -> {
            promotionService.createPromotion(invalidRequest);
        });
    }

    @Test
    void getPromotionById_ShouldReturnActivity_WhenExists() {
        when(promotionRepository.findById(1L)).thenReturn(Optional.of(sampleActivity));

        PromotionActivity result = promotionService.getPromotionById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getPromotionById_ShouldThrowException_WhenNotExists() {
        when(promotionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(PromotionException.class, () -> {
            promotionService.getPromotionById(999L);
        });
    }

    @Test
    void publishPromotion_ShouldUpdateStatus_WhenDraft() {
        sampleActivity.setStatus(PromotionStatus.DRAFT);
        when(promotionRepository.findById(1L)).thenReturn(Optional.of(sampleActivity));
        when(promotionRepository.save(any())).thenReturn(sampleActivity);

        PromotionActivity result = promotionService.publishPromotion(1L);

        assertEquals(PromotionStatus.PUBLISHED, result.getStatus());
    }

    @Test
    void publishPromotion_ShouldThrowException_WhenNotDraft() {
        sampleActivity.setStatus(PromotionStatus.ACTIVE);
        when(promotionRepository.findById(1L)).thenReturn(Optional.of(sampleActivity));

        assertThrows(PromotionException.class, () -> {
            promotionService.publishPromotion(1L);
        });
    }

    @Test
    void deletePromotion_ShouldDelete_WhenDraftOrEnded() {
        sampleActivity.setStatus(PromotionStatus.DRAFT);
        when(promotionRepository.findById(1L)).thenReturn(Optional.of(sampleActivity));

        assertDoesNotThrow(() -> promotionService.deletePromotion(1L));
        verify(promotionRepository).deleteById(1L);
    }

    @Test
    void deletePromotion_ShouldThrowException_WhenActive() {
        sampleActivity.setStatus(PromotionStatus.ACTIVE);
        when(promotionRepository.findById(1L)).thenReturn(Optional.of(sampleActivity));

        assertThrows(PromotionException.class, () -> {
            promotionService.deletePromotion(1L);
        });
    }
}