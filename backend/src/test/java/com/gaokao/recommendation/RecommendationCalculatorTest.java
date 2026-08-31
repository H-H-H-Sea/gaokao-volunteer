package com.gaokao.recommendation;

import com.gaokao.entity.AdmissionRecord;
import com.gaokao.entity.EnrollmentPlan;
import com.gaokao.entity.University;
import com.gaokao.recommendation.model.EnrollmentTrend;
import com.gaokao.recommendation.model.RankTrend;
import com.gaokao.recommendation.model.RecommendationMetrics;
import com.gaokao.recommendation.model.RecommendationRequestDTO;
import com.gaokao.recommendation.model.RiskLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecommendationCalculatorTest {

    private RecommendationCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new RecommendationCalculator(new RecommendationProperties());
    }

    // ------------------------------------------------------------------
    // 数据构造
    // ------------------------------------------------------------------
    private University university() {
        University u = new University();
        u.setId(1L);
        u.setName("测试大学");
        u.setProvince("四川");
        u.setCity("成都");
        u.setLevel("985");
        u.setType("综合");
        u.setTags("测试,综合");
        u.setDescription("测试描述");
        u.setDataSource("MOCK");
        return u;
    }

    private AdmissionRecord record(int year, int minRank, int admitCount) {
        AdmissionRecord r = new AdmissionRecord();
        r.setUniversityId(1L);
        r.setProvince("四川");
        r.setSubjectType("物理类");
        r.setYear(year);
        r.setMinRank(minRank);
        r.setAdmitCount(admitCount);
        r.setDataSource("MOCK");
        return r;
    }

    private EnrollmentPlan plan(int year, int planCount) {
        EnrollmentPlan p = new EnrollmentPlan();
        p.setUniversityId(1L);
        p.setProvince("四川");
        p.setSubjectType("物理类");
        p.setYear(year);
        p.setPlanCount(planCount);
        p.setDataSource("MOCK");
        return p;
    }

    private RecommendationRequestDTO request(int rank) {
        RecommendationRequestDTO r = new RecommendationRequestDTO();
        r.setProvince("四川");
        r.setYear(2023);
        r.setSubjectType("物理类");
        r.setRank(rank);
        return r;
    }

    /** 近三年录取记录（minRanks 按年份升序，2021..2023） */
    private List<AdmissionRecord> records(int... minRanks) {
        List<AdmissionRecord> list = new ArrayList<>();
        int year = 2023 - minRanks.length + 1;
        for (int i = 0; i < minRanks.length; i++) {
            list.add(record(year + i, minRanks[i], 400));
        }
        return list;
    }

    /** 近三年招生计划（counts 按年份升序） */
    private List<EnrollmentPlan> plans(int... counts) {
        List<EnrollmentPlan> list = new ArrayList<>();
        int year = 2023 - counts.length + 1;
        for (int i = 0; i < counts.length; i++) {
            list.add(plan(year + i, counts[i]));
        }
        return list;
    }

    // ------------------------------------------------------------------
    // 测试用例
    // ------------------------------------------------------------------
    @Test
    @DisplayName("1. 考生位次明显优于历史位次 -> 保")
    void rankFarBetterShouldBeSafe() {
        RecommendationMetrics m = calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(9000));
        assertNotNull(m);
        assertEquals(RiskLevel.SAFE, m.getRiskLevel());
        assertEquals(12000, m.getHistoricalAverageRank());
        assertEquals(3000, m.getRankGap());
    }

    @Test
    @DisplayName("2. 考生位次接近历史位次 -> 稳")
    void rankCloseShouldBeStable() {
        RecommendationMetrics m = calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(11500));
        assertNotNull(m);
        assertEquals(RiskLevel.STABLE, m.getRiskLevel());
    }

    @Test
    @DisplayName("3. 考生位次略差于历史位次 -> 冲")
    void rankSlightlyWorseShouldBeRush() {
        RecommendationMetrics m = calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(12500));
        assertNotNull(m);
        assertEquals(RiskLevel.RUSH, m.getRiskLevel());
    }

    @Test
    @DisplayName("4. 考生位次明显差于历史位次 -> 不推荐")
    void rankFarWorseShouldBeExcluded() {
        RecommendationMetrics m = calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(15000));
        assertNull(m);
    }

    @Test
    @DisplayName("5. rankGapRate 恰好处于冲稳保边界")
    void boundaryRankGapRate() {
        // historicalAverageRank = 12000
        // SAFE 边界 rate=0.15 -> rank=10200
        assertEquals(RiskLevel.SAFE, calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(10200)).getRiskLevel());
        assertEquals(RiskLevel.STABLE, calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(10201)).getRiskLevel());
        // STABLE/RUSH 边界 rate=0 -> rank=12000
        assertEquals(RiskLevel.STABLE, calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(12000)).getRiskLevel());
        assertEquals(RiskLevel.RUSH, calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(12001)).getRiskLevel());
        // RUSH/不推荐 边界 rate=-0.10 -> rank=13200
        assertEquals(RiskLevel.RUSH, calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(13200)).getRiskLevel());
        assertNull(calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(13201)));
    }

    @Test
    @DisplayName("6. 三年位次持续变难 -> 趋势恶化，加权平均正确")
    void rankContinuouslyHarderShouldBeWorsening() {
        RecommendationMetrics m = calculator.calculate(university(), records(15000, 13000, 11000), plans(400, 400, 400), request(9000));
        assertNotNull(m);
        assertEquals(RankTrend.WORSENING, m.getRankTrend());
        // 加权平均：15000*0.2 + 13000*0.3 + 11000*0.5 = 12400
        assertEquals(12400, m.getHistoricalAverageRank());
    }

    @Test
    @DisplayName("7. 三年位次持续变容易 -> 趋势改善")
    void rankContinuouslyEasierShouldBeImproving() {
        RecommendationMetrics m = calculator.calculate(university(), records(11000, 13000, 15000), plans(400, 400, 400), request(9000));
        assertNotNull(m);
        assertEquals(RankTrend.IMPROVING, m.getRankTrend());
    }

    @Test
    @DisplayName("8. 历史位次大幅波动 -> 波动")
    void rankVolatileShouldBeVolatile() {
        RecommendationMetrics m = calculator.calculate(university(), records(12000, 15000, 12500), plans(400, 400, 400), request(9000));
        assertNotNull(m);
        assertEquals(RankTrend.VOLATILE, m.getRankTrend());
    }

    @Test
    @DisplayName("9. 招生计划明显减少 -> 趋势减少且评分降低")
    void enrollmentShrinkShouldReduceScore() {
        RecommendationMetrics decrease = calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 300), request(11000));
        RecommendationMetrics stable = calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(11000));
        assertNotNull(decrease);
        assertEquals(EnrollmentTrend.DECREASING, decrease.getEnrollmentTrend());
        assertTrue(decrease.getRecommendationScore() < stable.getRecommendationScore());
    }

    @Test
    @DisplayName("10. 招生计划增加 -> 趋势增加")
    void enrollmentIncreaseShouldBeIncreasing() {
        RecommendationMetrics m = calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 500), request(11000));
        assertNotNull(m);
        assertEquals(EnrollmentTrend.INCREASING, m.getEnrollmentTrend());
    }

    @Test
    @DisplayName("11. 只有两年历史数据 -> 权重重新归一化")
    void twoYearsDataShouldRenormalizeWeight() {
        RecommendationMetrics m = calculator.calculate(university(), records(12000, 13000), plans(400, 400), request(12000));
        assertNotNull(m);
        assertEquals(2, m.getDataYearCount());
        // 权重 [0.3, 0.5] 归一化为 [0.375, 0.625]：12000*0.375 + 13000*0.625 = 12625
        assertEquals(12625, m.getHistoricalAverageRank());
    }

    @Test
    @DisplayName("12. 只有一年历史数据 -> 降级计算")
    void oneYearDataShouldDegrade() {
        RecommendationMetrics m = calculator.calculate(university(), records(12000), plans(400), request(12000));
        assertNotNull(m);
        assertEquals(1, m.getDataYearCount());
        assertEquals(12000, m.getHistoricalAverageRank());
        assertEquals(RankTrend.STABLE, m.getRankTrend());
        assertEquals(EnrollmentTrend.STABLE, m.getEnrollmentTrend());
    }

    @Test
    @DisplayName("13. 历史数据完全缺失 -> 跳过")
    void noDataShouldBeNull() {
        RecommendationMetrics m = calculator.calculate(university(), List.of(), List.of(), request(12000));
        assertNull(m);
    }

    @Test
    @DisplayName("15. recommendationScore 始终在 0~100 之间")
    void scoreWithinRange() {
        int[] ranks = {500, 5000, 9000, 12000, 15000, 20000};
        for (int rank : ranks) {
            RecommendationMetrics m = calculator.calculate(university(), records(12000, 13000, 14000), plans(400, 350, 300), request(rank));
            if (m != null) {
                assertTrue(m.getRecommendationScore() >= 0, "score 低于 0: " + m.getRecommendationScore());
                assertTrue(m.getRecommendationScore() <= 100, "score 超过 100: " + m.getRecommendationScore());
            }
        }
    }

    @Test
    @DisplayName("极高位次考生：多所 SAFE 院校分数应能拉开")
    void veryHighRankShouldDifferentiateSafeSchools() {
        RecommendationMetrics s1 = calculator.calculate(university(), records(135, 135, 135), plans(400, 400, 400), request(100));
        RecommendationMetrics s2 = calculator.calculate(university(), records(4800, 4800, 4800), plans(400, 400, 400), request(100));
        RecommendationMetrics s3 = calculator.calculate(university(), records(33450, 33450, 33450), plans(400, 400, 400), request(100));
        assertNotNull(s1);
        assertNotNull(s2);
        assertNotNull(s3);
        assertEquals(RiskLevel.SAFE, s1.getRiskLevel());
        assertEquals(RiskLevel.SAFE, s2.getRiskLevel());
        assertEquals(RiskLevel.SAFE, s3.getRiskLevel());
        assertTrue(s1.getRecommendationScore() > s2.getRecommendationScore());
        assertTrue(s2.getRecommendationScore() > s3.getRecommendationScore());
    }

    @Test
    @DisplayName("极低位次考生：超出能力范围应不推荐")
    void veryLowRankShouldBeExcluded() {
        assertNull(calculator.calculate(university(), records(33450, 33450, 33450), plans(400, 400, 400), request(50000)));
    }

    @Test
    @DisplayName("多所 SAFE 院校之间分数能拉开")
    void multipleSafeSchoolsDifferentiated() {
        RecommendationMetrics s1 = calculator.calculate(university(), records(4800, 4800, 4800), plans(400, 400, 400), request(3000));
        RecommendationMetrics s2 = calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(3000));
        RecommendationMetrics s3 = calculator.calculate(university(), records(33450, 33450, 33450), plans(400, 400, 400), request(3000));
        assertEquals(RiskLevel.SAFE, s1.getRiskLevel());
        assertEquals(RiskLevel.SAFE, s2.getRiskLevel());
        assertEquals(RiskLevel.SAFE, s3.getRiskLevel());
        assertTrue(s1.getRecommendationScore() > s2.getRecommendationScore());
        assertTrue(s2.getRecommendationScore() > s3.getRecommendationScore());
        assertTrue(s1.getRecommendationScore() - s3.getRecommendationScore() >= 8, "SAFE 院校分数应明显拉开");
    }

    @Test
    @DisplayName("多所 RUSH 院校之间分数能拉开")
    void multipleRushSchoolsDifferentiated() {
        RecommendationMetrics r1 = calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(13000));
        RecommendationMetrics r2 = calculator.calculate(university(), records(12000, 12000, 12000), plans(400, 400, 400), request(12500));
        assertEquals(RiskLevel.RUSH, r1.getRiskLevel());
        assertEquals(RiskLevel.RUSH, r2.getRiskLevel());
        assertTrue(r1.getRecommendationScore() < r2.getRecommendationScore());
    }

    @Test
    @DisplayName("riskLevel 相同但 recommendationScore 应有差异")
    void sameRiskLevelShouldHaveDifferentScores() {
        RecommendationMetrics a = calculator.calculate(university(), records(10000, 10000, 10000), plans(400, 400, 400), request(5000));
        RecommendationMetrics b = calculator.calculate(university(), records(20000, 20000, 20000), plans(400, 400, 400), request(5000));
        assertEquals(RiskLevel.SAFE, a.getRiskLevel());
        assertEquals(RiskLevel.SAFE, b.getRiskLevel());
        assertNotEquals(a.getRecommendationScore(), b.getRecommendationScore());
    }
}
