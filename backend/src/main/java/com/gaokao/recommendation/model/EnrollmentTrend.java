package com.gaokao.recommendation.model;

/**
 * 招生计划人数趋势。
 */
public enum EnrollmentTrend {

    /** 招生增加 */
    INCREASING("增加"),
    /** 招生稳定 */
    STABLE("稳定"),
    /** 招生减少 */
    DECREASING("减少");

    private final String label;

    EnrollmentTrend(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
