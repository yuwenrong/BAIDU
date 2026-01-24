-- 创建促销平台数据库表结构

CREATE DATABASE IF NOT EXISTS promotion_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE promotion_db;

-- 促销活动表
CREATE TABLE IF NOT EXISTS promotion_activities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL COMMENT '活动名称',
    description TEXT COMMENT '活动描述',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '活动状态: DRAFT,PUBLISHED,ACTIVE,ENDED,CANCELLED',
    rule_type VARCHAR(50) NOT NULL COMMENT '规则类型: FULL_REDUCTION,DISCOUNT,BUY_GIFT,COMPOSITE',
    rule_config JSON COMMENT '规则配置JSON',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_time_range (start_time, end_time)
) COMMENT '促销活动表';

-- 优惠券表
CREATE TABLE IF NOT EXISTS coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_id BIGINT NOT NULL COMMENT '关联活动ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '优惠券码',
    face_value DECIMAL(10,2) NOT NULL COMMENT '面值',
    min_order_amount DECIMAL(10,2) DEFAULT 0 COMMENT '最低订单金额',
    valid_from DATETIME NOT NULL COMMENT '有效期开始',
    valid_to DATETIME NOT NULL COMMENT '有效期结束',
    status VARCHAR(20) NOT NULL DEFAULT 'UNUSED' COMMENT '状态: UNUSED,USED,EXPIRED,INVALID',
    total_quantity INT DEFAULT 0 COMMENT '总数量',
    used_quantity INT DEFAULT 0 COMMENT '已使用数量',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_activity_id (activity_id),
    INDEX idx_code (code),
    INDEX idx_validity (valid_from, valid_to),
    FOREIGN KEY (activity_id) REFERENCES promotion_activities(id) ON DELETE CASCADE
) COMMENT '优惠券表';

-- 用户优惠券表
CREATE TABLE IF NOT EXISTS user_coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    coupon_id BIGINT NOT NULL COMMENT '优惠券ID',
    receive_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
    use_time DATETIME COMMENT '使用时间',
    order_id BIGINT COMMENT '订单ID',
    status VARCHAR(20) NOT NULL DEFAULT 'UNUSED' COMMENT '状态: UNUSED,USED,EXPIRED',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_coupon_id (coupon_id),
    INDEX idx_user_coupon (user_id, coupon_id),
    FOREIGN KEY (coupon_id) REFERENCES coupons(id) ON DELETE CASCADE
) COMMENT '用户优惠券关系表';

-- 使用记录表
CREATE TABLE IF NOT EXISTS usage_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    coupon_id BIGINT COMMENT '优惠券ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '优惠金额',
    usage_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '使用时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_activity (user_id, activity_id),
    INDEX idx_order_id (order_id),
    FOREIGN KEY (activity_id) REFERENCES promotion_activities(id) ON DELETE CASCADE,
    FOREIGN KEY (coupon_id) REFERENCES coupons(id) ON DELETE SET NULL
) COMMENT '使用记录表';