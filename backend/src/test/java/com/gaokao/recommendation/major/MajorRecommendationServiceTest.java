package com.gaokao.recommendation.major;

import com.gaokao.entity.Major;
import com.gaokao.entity.MajorAdmissionRecord;
import com.gaokao.entity.University;
import com.gaokao.mapper.MajorAdmissionRecordMapper;
import com.gaokao.mapper.MajorMapper;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.service.EquivalentRankService;
import com.gaokao.vo.EquivalentRankResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MajorRecommendationServiceTest {

    @Mock
    private UniversityMapper universityMapper;
    @Mock
    private MajorMapper majorMapper;
    @Mock
    private MajorAdmissionRecordMapper majorAdmissionRecordMapper;
    @Mock
    private EquivalentRankService equivalentRankService;

    private MajorRecommendationService service;

    @BeforeEach
    void setUp() {
        MajorRecommendationCalculator calculator = new MajorRecommendationCalculator(new MajorRecommendationProperties());
        service = new MajorRecommendationServiceImpl(universityMapper, majorMapper,
                majorAdmissionRecordMapper, equivalentRankService, calculator);
    }

    private University university(long id) {
        University u = new University();
        u.setId(id);
        u.setName("大学" + id);
        u.setProvince("四川");
        u.setCity("成都");
        u.setLevel("985");
        u.setType("综合");
        u.setDataSource("MOCK");
        return u;
    }

    private Major major(long id) {
        Major m = new Major();
        m.setId(id);
        m.setName("专业" + id);
        m.setCategory("工学");
        m.setDataSource("MOCK");
        return m;
    }

    private MajorAdmissionRecord record(long uniId, long majorId, int year, int minRank) {
        MajorAdmissionRecord r = new MajorAdmissionRecord();
        r.setUniversityId(uniId);
        r.setMajorId(majorId);
        r.setProvince("四川");
        r.setYear(year);
        r.setSubjectType("物理类");
        r.setMinRank(minRank);
        r.setEnrollmentCount(100);
        r.setDataSource("MOCK");
        return r;
    }

    private MajorRecommendationRequestDTO request(int year, int rank) {
        MajorRecommendationRequestDTO r = new MajorRecommendationRequestDTO();
        r.setProvince("四川");
        r.setYear(year);
        r.setSubjectType("物理类");
        r.setRank(rank);
        return r;
    }

    @Test
    @DisplayName("11. score_segment 正常换算：使用等效位次")
    void equivalentRankUsedWhenConversionSucceeds() {
        when(universityMapper.selectList(any())).thenReturn(List.of(university(1L)));
        when(majorMapper.selectList(any())).thenReturn(List.of(major(1L)));
        when(majorAdmissionRecordMapper.selectList(any())).thenReturn(List.of(
                record(1L, 1L, 2021, 12000), record(1L, 1L, 2022, 12000), record(1L, 1L, 2023, 12000)));

        EquivalentRankResult eq = new EquivalentRankResult();
        eq.setEquivalentRank(13000);
        eq.setConfidence("HIGH");
        when(equivalentRankService.convert(any())).thenReturn(eq);

        List<MajorRecommendationResultVO> results = service.recommend(request(2024, 12000));

        assertFalse(results.isEmpty());
        assertEquals(13000, results.get(0).getEquivalentRankUsed());
        assertEquals("HIGH", results.get(0).getConfidence());
    }

    @Test
    @DisplayName("12. score_segment 缺失降级：confidence LOW")
    void degradedWhenConversionMissing() {
        when(universityMapper.selectList(any())).thenReturn(List.of(university(1L)));
        when(majorMapper.selectList(any())).thenReturn(List.of(major(1L)));
        when(majorAdmissionRecordMapper.selectList(any())).thenReturn(List.of(
                record(1L, 1L, 2021, 12000), record(1L, 1L, 2022, 12000), record(1L, 1L, 2023, 12000)));

        EquivalentRankResult eq = new EquivalentRankResult();
        eq.setEquivalentRank(12000);
        eq.setConfidence("LOW");
        when(equivalentRankService.convert(any())).thenReturn(eq);

        List<MajorRecommendationResultVO> results = service.recommend(request(2024, 12000));

        assertFalse(results.isEmpty());
        assertEquals("LOW", results.get(0).getConfidence());
    }

    @Test
    @DisplayName("13. 批量查询避免 N+1")
    void batchQueryAvoidsNPlusOne() {
        when(universityMapper.selectList(any())).thenReturn(List.of(university(1L), university(2L)));
        when(majorMapper.selectList(any())).thenReturn(List.of(major(1L), major(2L)));
        when(majorAdmissionRecordMapper.selectList(any())).thenReturn(List.of(
                record(1L, 1L, 2021, 12000), record(1L, 1L, 2022, 12000), record(1L, 1L, 2023, 12000),
                record(2L, 2L, 2021, 13000), record(2L, 2L, 2022, 13000), record(2L, 2L, 2023, 13000)));

        List<MajorRecommendationResultVO> results = service.recommend(request(2023, 12000));

        assertFalse(results.isEmpty());
        verify(universityMapper, times(1)).selectList(any());
        verify(majorMapper, times(1)).selectList(any());
        verify(majorAdmissionRecordMapper, times(1)).selectList(any());
    }
}
