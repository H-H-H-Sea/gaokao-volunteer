package com.gaokao.recommendation.model;

/**
 * 冲 / 稳 / 保 风险等级。
 */
public enum RiskLevel {

    RUSH("冲"),
    STABLE("稳"),
    SAFE("保");

    private final String label;

    RiskLevel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
