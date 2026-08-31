package com.gaokao.recommendation.model;

/**
 * 近三年最低录取位次趋势。
 */
public enum RankTrend {

    /** 位次上行（录取门槛变低，对考生有利） */
    IMPROVING("上升"),
    /** 位次稳定 */
    STABLE("稳定"),
    /** 位次下行（录取门槛变高，对考生不利） */
    WORSENING("下降"),
    /** 位次波动较大 */
    VOLATILE("波动");

    private final String label;

    RankTrend(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
