package com.example.baidu.promotion.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RuleEngineTest {

    @InjectMocks
    private RuleEngine ruleEngine;

    private RuleContext context;

    @BeforeEach
    void setUp() {
        context = new RuleContext(1L, BigDecimal.valueOf(100));
        context.setItemQuantity(2);
    }

    @Test
    void execute_ShouldApplyDiscount_WhenConditionMet() {
        // 准备规则配置
        RuleConfig rule = new RuleConfig();
        rule.setRuleId("test_rule");
        rule.setRuleName("测试规则");
        rule.setConditionExpression("#orderAmount >= 50");
        rule.setActionExpression("10");
        rule.setPriority(1);
        rule.setEnabled(true);

        // 执行规则
        RuleResult result = ruleEngine.execute(context, List.of(rule));

        // 验证结果
        assertTrue(result.isApplied());
        assertEquals(0, BigDecimal.valueOf(10).compareTo(result.getDiscountAmount()));
        assertEquals(0, BigDecimal.valueOf(90).compareTo(result.getFinalAmount()));
        assertEquals(1, result.getAppliedRules().size());
    }

    @Test
    void execute_ShouldNotApplyDiscount_WhenConditionNotMet() {
        // 准备规则配置
        RuleConfig rule = new RuleConfig();
        rule.setRuleId("test_rule");
        rule.setRuleName("测试规则");
        rule.setConditionExpression("#orderAmount >= 200");
        rule.setActionExpression("10");
        rule.setPriority(1);
        rule.setEnabled(true);

        // 执行规则
        RuleResult result = ruleEngine.execute(context, List.of(rule));

        // 验证结果
        assertFalse(result.isApplied());
        assertEquals(BigDecimal.ZERO, result.getDiscountAmount());
        assertEquals(BigDecimal.valueOf(100), result.getFinalAmount());
        assertEquals(0, result.getAppliedRules().size());
    }

    @Test
    void execute_ShouldApplyMultipleRules_WhenMultipleConditionsMet() {
        // 准备多个规则
        RuleConfig rule1 = new RuleConfig();
        rule1.setRuleId("rule1");
        rule1.setRuleName("满减规则");
        rule1.setConditionExpression("#orderAmount >= 80");
        rule1.setActionExpression("15");
        rule1.setPriority(2);
        rule1.setEnabled(true);

        RuleConfig rule2 = new RuleConfig();
        rule2.setRuleId("rule2");
        rule2.setRuleName("折扣规则");
        rule2.setConditionExpression("#itemQuantity >= 2");
        rule2.setActionExpression("#orderAmount * 0.1");
        rule2.setPriority(1);
        rule2.setEnabled(true);

        // 执行规则
        RuleResult result = ruleEngine.execute(context, List.of(rule1, rule2));

        // 验证结果
        assertTrue(result.isApplied());
        assertEquals(BigDecimal.valueOf(25), result.getDiscountAmount()); // 15 + 10
        assertEquals(BigDecimal.valueOf(75), result.getFinalAmount());
        assertEquals(2, result.getAppliedRules().size());
    }

    @Test
    void execute_ShouldRespectPriority_WhenMultipleRules() {
        // 准备规则（低优先级先执行）
        RuleConfig lowPriorityRule = new RuleConfig();
        lowPriorityRule.setRuleId("low");
        lowPriorityRule.setRuleName("低优先级");
        lowPriorityRule.setConditionExpression("#orderAmount >= 50");
        lowPriorityRule.setActionExpression("5");
        lowPriorityRule.setPriority(1);
        lowPriorityRule.setEnabled(true);

        RuleConfig highPriorityRule = new RuleConfig();
        highPriorityRule.setRuleId("high");
        highPriorityRule.setRuleName("高优先级");
        highPriorityRule.setConditionExpression("#orderAmount >= 50");
        highPriorityRule.setActionExpression("20");
        highPriorityRule.setPriority(10);
        highPriorityRule.setEnabled(true);

        // 执行规则
        RuleResult result = ruleEngine.execute(context, List.of(lowPriorityRule, highPriorityRule));

        // 高优先级应该先执行
        assertTrue(result.isApplied());
        assertEquals(BigDecimal.valueOf(20), result.getDiscountAmount());
        assertEquals(1, result.getAppliedRules().size());
    }

    @Test
    void validateRule_ShouldReturnTrue_ForValidRule() {
        RuleConfig rule = new RuleConfig();
        rule.setRuleId("test");
        rule.setRuleName("测试");
        rule.setConditionExpression("#orderAmount >= 50");
        rule.setActionExpression("10");

        assertTrue(ruleEngine.validateRule(rule));
    }

    @Test
    void validateRule_ShouldReturnFalse_ForInvalidRule() {
        RuleConfig rule = new RuleConfig();
        rule.setRuleId("test");
        rule.setRuleName("测试");
        rule.setConditionExpression("invalid expression");
        rule.setActionExpression("10");

        assertFalse(ruleEngine.validateRule(rule));
    }
}