package com.gaokao.service;

import com.gaokao.entity.ScoreSegment;
import com.gaokao.mapper.ScoreSegmentMapper;
import com.gaokao.query.EquivalentRankQuery;
import com.gaokao.service.impl.EquivalentRankServiceImpl;
import com.gaokao.vo.EquivalentRankResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquivalentRankServiceTest {

    @Mock
    private ScoreSegmentMapper scoreSegmentMapper;

    private EquivalentRankService service;

    @BeforeEach
    void setUp() {
        service = new EquivalentRankServiceImpl(scoreSegmentMapper);
    }

    private ScoreSegment seg(int year, int score, int cumulative) {
        ScoreSegment s = new ScoreSegment();
        s.setProvince("四川");
        s.setYear(year);
        s.setSubjectType("物理类");
        s.setScore(score);
        s.setCumulativeCount(cumulative);
        s.setDataSource("MOCK");
        return s;
    }

    // 2023 总人数 110000，2024 总人数 115000
    private List<ScoreSegment> segments2023() {
        return List.of(seg(2023, 700, 30), seg(2023, 520, 110000));
    }

    private List<ScoreSegment> segments2024() {
        return List.of(seg(2024, 700, 25), seg(2024, 520, 115000));
    }

    private EquivalentRankQuery query(int sourceYear, int rank, int targetYear) {
        EquivalentRankQuery q = new EquivalentRankQuery();
        q.setProvince("四川");
        q.setSubjectType("物理类");
        q.setSourceYear(sourceYear);
        q.setSourceRank(rank);
        q.setTargetYear(targetYear);
        return q;
    }

    @Test
    @DisplayName("9. 同年份等效位次：等效位次等于原始位次")
    void sameYearReturnsOriginalRank() {
        when(scoreSegmentMapper.selectList(any())).thenReturn(segments2023(), segments2023());
        EquivalentRankResult result = service.convert(query(2023, 9200, 2023));
        assertEquals(9200, result.getEquivalentRank());
        assertEquals("HIGH", result.getConfidence());
    }

    @Test
    @DisplayName("10. 跨年份等效位次换算")
    void crossYearConvertsRank() {
        when(scoreSegmentMapper.selectList(any())).thenReturn(segments2023(), segments2024());
        EquivalentRankResult result = service.convert(query(2023, 9200, 2024));
        // 9200/110000 * 115000 ≈ 9618
        assertEquals(9618, result.getEquivalentRank());
        assertEquals(0.0836, result.getOriginalPercentile(), 0.0001);
    }

    @Test
    @DisplayName("11. percentile 边界（位次 1 与最末位次）")
    void percentileBoundary() {
        when(scoreSegmentMapper.selectList(any())).thenReturn(
                segments2023(), segments2024(), segments2023(), segments2024());
        EquivalentRankResult first = service.convert(query(2023, 1, 2024));
        assertEquals(1, first.getEquivalentRank());

        EquivalentRankResult last = service.convert(query(2023, 110000, 2024));
        assertEquals(115000, last.getEquivalentRank());
    }

    @Test
    @DisplayName("12. 缺少目标年份一分一段数据：降级为原始位次")
    void missingTargetYearFallsBack() {
        when(scoreSegmentMapper.selectList(any())).thenReturn(segments2023(), List.of());
        EquivalentRankResult result = service.convert(query(2023, 9200, 2025));
        assertEquals(9200, result.getEquivalentRank());
        assertEquals("LOW", result.getConfidence());
        assertNotNull(result.getNote());
    }

    @Test
    @DisplayName("13. 缺少来源年份一分一段数据：降级为原始位次")
    void missingSourceYearFallsBack() {
        when(scoreSegmentMapper.selectList(any())).thenReturn(List.of(), segments2024());
        EquivalentRankResult result = service.convert(query(2022, 9200, 2024));
        assertEquals(9200, result.getEquivalentRank());
        assertEquals("LOW", result.getConfidence());
        assertNotNull(result.getNote());
    }
}
