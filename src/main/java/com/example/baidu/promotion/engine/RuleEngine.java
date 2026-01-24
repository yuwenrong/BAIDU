package com.example.baidu.promotion.engine;

import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 规则执行引擎
 */
@Component
public class RuleEngine {
    
    private final ExpressionParser expressionParser = new SpelExpressionParser();
    
    /**
     * 执行规则列表
     */
    public RuleResult execute(RuleContext context, List<RuleConfig> rules) {
        RuleResult result = new RuleResult(context.getOrderAmount());
        
        // 按优先级排序规则
        List<RuleConfig> sortedRules = rules.stream()
                .filter(RuleConfig::isEnabled)
                .sorted(Comparator.comparingInt(RuleConfig::getPriority).reversed())
                .collect(Collectors.toList());
        
        for (RuleConfig rule : sortedRules) {
            if (evaluateCondition(context, rule.getConditionExpression())) {
                BigDecimal discount = executeAction(context, rule.getActionExpression());
                if (discount.compareTo(BigDecimal.ZERO) > 0) {
                    result.applyDiscount(discount, rule.getRuleName(), rule.getDescription());
                }
            }
        }
        
        return result;
    }
    
    /**
     * 评估条件表达式
     */
    private boolean evaluateCondition(RuleContext context, String conditionExpression) {
        try {
            StandardEvaluationContext evalContext = createEvaluationContext(context);
            Expression expression = expressionParser.parseExpression(conditionExpression);
            Boolean result = expression.getValue(evalContext, Boolean.class);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            // 条件表达式解析失败，视为不满足条件
            return false;
        }
    }
    
    /**
     * 执行动作表达式
     */
    private BigDecimal executeAction(RuleContext context, String actionExpression) {
        try {
            StandardEvaluationContext evalContext = createEvaluationContext(context);
            Expression expression = expressionParser.parseExpression(actionExpression);
            Object result = expression.getValue(evalContext);
            
            if (result instanceof BigDecimal) {
                return (BigDecimal) result;
            } else if (result instanceof Number) {
                return BigDecimal.valueOf(((Number) result).doubleValue());
            } else if (result instanceof String) {
                return new BigDecimal((String) result);
            }
            
            return BigDecimal.ZERO;
        } catch (Exception e) {
            // 动作表达式执行失败，返回0折扣
            return BigDecimal.ZERO;
        }
    }
    
    /**
     * 创建SPEL评估上下文
     */
    private StandardEvaluationContext createEvaluationContext(RuleContext context) {
        StandardEvaluationContext evalContext = new StandardEvaluationContext();
        
        // 直接设置变量
        evalContext.setVariable("userId", context.getUserId());
        evalContext.setVariable("orderAmount", context.getOrderAmount());
        evalContext.setVariable("itemQuantity", context.getItemQuantity());
        evalContext.setVariable("couponCount", context.getCouponCount());
        evalContext.setVariable("hasCoupons", context.hasCoupons());
        
        // 添加自定义数据
        if (context.getCustomData() != null) {
            context.getCustomData().forEach(evalContext::setVariable);
        }
        
        return evalContext;
    }
    
    /**
     * 验证规则配置
     */
    public boolean validateRule(RuleConfig rule) {
        if (!rule.isValid()) {
            return false;
        }
        
        try {
            // 测试解析条件表达式
            expressionParser.parseExpression(rule.getConditionExpression());
            
            // 测试解析动作表达式
            Expression actionExpr = expressionParser.parseExpression(rule.getActionExpression());
            
            // 验证动作表达式返回数值类型
            StandardEvaluationContext testContext = new StandardEvaluationContext();
            testContext.setVariable("orderAmount", BigDecimal.valueOf(100));
            testContext.setVariable("userId", 1L);
            
            Object testResult = actionExpr.getValue(testContext);
            return testResult instanceof Number;
            
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 批量验证规则
     */
    public List<RuleConfig> validateRules(List<RuleConfig> rules) {
        return rules.stream()
                .filter(this::validateRule)
                .collect(Collectors.toList());
    }
}