package com.gaokao.recommendation.major;

import com.gaokao.entity.Major;
import com.gaokao.entity.MajorAdmissionRecord;
import com.gaokao.entity.University;
import com.gaokao.recommendation.model.RecommendationReasonVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MajorRecommendationCalculatorTest {

    private MajorRecommendationCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new MajorRecommendationCalculator(new MajorRecommendationProperties());
    }

    private University university() {
        University u = new University();
        u.setId(1L);
        u.setName("测试大学");
        u.setProvince("四川");
        u.setCity("成都");
        u.setLevel("985");
        u.setType("综合");
        u.setDataSource("MOCK");
        return u;
    }

    private Major major(String name, String category) {
        Major m = new Major();
        m.setId(1L);
        m.setName(name);
        m.setCategory(category);
        m.setDataSource("MOCK");
        return m;
    }

    private MajorAdmissionRecord record(int year, int minRank, int enrollmentCount) {
        MajorAdmissionRecord r = new MajorAdmissionRecord();
        r.setUniversityId(1L);
        r.setMajorId(1L);
        r.setProvince("四川");
        r.setYear(year);
        r.setSubjectType("物理类");
        r.setMinRank(minRank);
        r.setEnrollmentCount(enrollmentCount);
        r.setDataSource("MOCK");
        return r;
    }

    private MajorRecommendationRequestDTO request(int rank) {
        MajorRecommendationRequestDTO r = new MajorRecommendationRequestDTO();
        r.setProvince("四川");
        r.setYear(2023);
        r.setSubjectType("物理类");
        r.setRank(rank);
        return r;
    }

    private List<MajorAdmissionRecord> records(int... minRanks) {
        List<MajorAdmissionRecord> list = new ArrayList<>();
        int year = 2023 - minRanks.length + 1;
        for (int i = 0; i < minRanks.length; i++) {
            list.add(record(year + i, minRanks[i], 100));
        }
        return list;
    }

    private boolean hasReason(MajorRecommendationResultVO vo, String type) {
        return vo.getReasons().stream().map(RecommendationReasonVO::getType).anyMatch(type::equals);
    }

    @Test
    @DisplayName("1. 专业位次明显领先 -> 保")
    void rankFarBetterShouldBeSafe() {
        MajorRecommendationResultVO vo = calculator.calculate(university(), major("计算机科学与技术", "工学"), records(12000, 12000, 12000), 9000, false, request(9000));
        assertNotNull(vo);
        assertEquals("SAFE", vo.getRiskLevel());
    }

    @Test
    @DisplayName("2. 专业位次接近 -> 稳")
    void rankCloseShouldBeStable() {
        MajorRecommendationResultVO vo = calculator.calculate(university(), major("计算机科学与技术", "工学"), records(12000, 12000, 12000), 11500, false, request(11500));
        assertEquals("STABLE", vo.getRiskLevel());
    }

    @Test
    @DisplayName("3. 专业位次略落后 -> 冲")
    void rankSlightlyWorseShouldBeRush() {
        MajorRecommendationResultVO vo = calculator.calculate(university(), major("计算机科学与技术", "工学"), records(12000, 12000, 12000), 12500, false, request(12500));
        assertEquals("RUSH", vo.getRiskLevel());
    }

    @Test
    @DisplayName("4. 专业位次明显落后 -> 不推荐")
    void rankFarWorseShouldBeNull() {
        MajorRecommendationResultVO vo = calculator.calculate(university(), major("计算机科学与技术", "工学"), records(12000, 12000, 12000), 15000, false, request(15000));
        assertNull(vo);
    }

    @Test
    @DisplayName("5. preferredMajors 匹配")
    void preferredMajorsMatch() {
        MajorRecommendationRequestDTO req = request(11000);
        req.setPreferredMajors(List.of("计算机"));
        MajorRecommendationResultVO vo = calculator.calculate(university(), major("计算机科学与技术", "工学"), records(12000, 12000, 12000), 11000, false, req);
        assertTrue(hasReason(vo, "PREFERENCE"), "应包含专业偏好理由");
    }

    @Test
    @DisplayName("6. preferredMajors 不匹配")
    void preferredMajorsNotMatch() {
        MajorRecommendationRequestDTO req = request(11000);
        req.setPreferredMajors(List.of("医学"));
        MajorRecommendationResultVO vo = calculator.calculate(university(), major("计算机科学与技术", "工学"), records(12000, 12000, 12000), 11000, false, req);
        assertTrue(!hasReason(vo, "PREFERENCE"));
    }

    @Test
    @DisplayName("7. 只有 1 年数据 -> confidence LOW")
    void oneYearLowConfidence() {
        MajorRecommendationResultVO vo = calculator.calculate(university(), major("计算机科学与技术", "工学"), records(12000), 12000, false, request(12000));
        assertEquals("LOW", vo.getConfidence());
    }

    @Test
    @DisplayName("8. 只有 2 年数据 -> confidence MEDIUM")
    void twoYearMediumConfidence() {
        MajorRecommendationResultVO vo = calculator.calculate(university(), major("计算机科学与技术", "工学"), records(12000, 13000), 12000, false, request(12000));
        assertEquals("MEDIUM", vo.getConfidence());
    }

    @Test
    @DisplayName("9. 3 年完整数据 -> confidence HIGH")
    void threeYearHighConfidence() {
        MajorRecommendationResultVO vo = calculator.calculate(university(), major("计算机科学与技术", "工学"), records(12000, 13000, 14000), 12000, false, request(12000));
        assertEquals("HIGH", vo.getConfidence());
    }

    @Test
    @DisplayName("10. 0 年数据 -> 不推荐")
    void zeroYearReturnsNull() {
        MajorRecommendationResultVO vo = calculator.calculate(university(), major("计算机科学与技术", "工学"), List.of(), 12000, false, request(12000));
        assertNull(vo);
    }

    @Test
    @DisplayName("14. recommendationScore 0~100")
    void scoreWithinRange() {
        int[] ranks = {5000, 9000, 12000, 15000, 20000};
        for (int rank : ranks) {
            MajorRecommendationResultVO vo = calculator.calculate(university(), major("计算机科学与技术", "工学"), records(12000, 13000, 14000), rank, false, request(rank));
            if (vo != null) {
                assertTrue(vo.getRecommendationScore() >= 0 && vo.getRecommendationScore() <= 100);
            }
        }
    }
}
