package com.gaokao.recommendation;

import com.gaokao.entity.AdmissionRecord;
import com.gaokao.entity.EnrollmentPlan;
import com.gaokao.entity.University;
import com.gaokao.mapper.AdmissionRecordMapper;
import com.gaokao.mapper.EnrollmentPlanMapper;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.recommendation.model.RecommendationRequestDTO;
import com.gaokao.recommendation.model.RecommendationResultVO;
import com.gaokao.service.EquivalentRankService;
import com.gaokao.vo.EquivalentRankResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RecommendationServiceImplTest {

    private UniversityMapper universityMapper;
    private AdmissionRecordMapper admissionRecordMapper;
    private EnrollmentPlanMapper enrollmentPlanMapper;
    private EquivalentRankService equivalentRankService;
    private RecommendationService service;

    @BeforeEach
    void setUp() {
        universityMapper = mock(UniversityMapper.class);
        admissionRecordMapper = mock(AdmissionRecordMapper.class);
        enrollmentPlanMapper = mock(EnrollmentPlanMapper.class);
        equivalentRankService = mock(EquivalentRankService.class);
        RecommendationProperties props = new RecommendationProperties();
        RecommendationCalculator calculator = new RecommendationCalculator(props);
        RecommendationReasonBuilder reasonBuilder = new RecommendationReasonBuilder();
        service = new RecommendationServiceImpl(
                universityMapper, admissionRecordMapper, enrollmentPlanMapper, calculator, reasonBuilder,
                equivalentRankService);
    }

    private University university(long id, String name, String level) {
        University u = new University();
        u.setId(id);
        u.setName(name);
        u.setProvince("四川");
        u.setCity("成都");
        u.setLevel(level);
        u.setType("综合");
        u.setTags("测试");
        u.setDescription("测试描述");
        u.setDataSource("MOCK");
        return u;
    }

    private AdmissionRecord record(long universityId, int year, int minRank) {
        AdmissionRecord r = new AdmissionRecord();
        r.setUniversityId(universityId);
        r.setProvince("四川");
        r.setSubjectType("物理类");
        r.setYear(year);
        r.setMinRank(minRank);
        r.setAdmitCount(400);
        r.setDataSource("MOCK");
        return r;
    }

    private EnrollmentPlan plan(long universityId, int year, int planCount) {
        EnrollmentPlan p = new EnrollmentPlan();
        p.setUniversityId(universityId);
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

    @Test
    @DisplayName("14. MOCK 数据透传、结果按分数降序、批量查询避免 N+1")
    void mockDataPassthroughAndSortingAndBatchQuery() {
        when(universityMapper.selectList(any())).thenReturn(List.of(
                university(1L, "四川大学", "985"),
                university(2L, "重庆大学", "985"),
                university(3L, "深圳大学", "普通本科")));

        when(admissionRecordMapper.selectList(any())).thenReturn(List.of(
                record(1L, 2021, 10200), record(1L, 2022, 9900), record(1L, 2023, 10400),
                record(2L, 2021, 14100), record(2L, 2022, 13800), record(2L, 2023, 14300),
                record(3L, 2021, 24500), record(3L, 2022, 23800), record(3L, 2023, 25000)));

        when(enrollmentPlanMapper.selectList(any())).thenReturn(List.of(
                plan(1L, 2021, 420), plan(1L, 2022, 415), plan(1L, 2023, 435),
                plan(2L, 2021, 400), plan(2L, 2022, 395), plan(2L, 2023, 410),
                plan(3L, 2021, 580), plan(3L, 2022, 610), plan(3L, 2023, 650)));

        List<RecommendationResultVO> results = service.recommend(request(9200));

        assertFalse(results.isEmpty());
        // dataSource 透传 MOCK
        results.forEach(r -> assertEquals("MOCK", r.getDataSource()));
        // 按分数降序
        for (int i = 1; i < results.size(); i++) {
            assertTrue(results.get(i - 1).getRecommendationScore() >= results.get(i).getRecommendationScore());
        }
        // 批量查询：每个 mapper 只调用一次 selectList
        verify(universityMapper, times(1)).selectList(any());
        verify(admissionRecordMapper, times(1)).selectList(any());
        verify(enrollmentPlanMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("14. V2 预处理：等效位次换算降级时仍正常推荐")
    void v2EquivalentRankDegradesGracefully() {
        when(universityMapper.selectList(any())).thenReturn(List.of(university(1L, "四川大学", "985")));
        when(admissionRecordMapper.selectList(any())).thenReturn(List.of(
                record(1L, 2021, 10200), record(1L, 2022, 9900), record(1L, 2023, 10400)));
        when(enrollmentPlanMapper.selectList(any())).thenReturn(List.of(
                plan(1L, 2021, 420), plan(1L, 2022, 415), plan(1L, 2023, 435)));

        // 等效位次换算降级：返回原始位次 + LOW 置信度
        EquivalentRankResult eq = new EquivalentRankResult();
        eq.setEquivalentRank(9200);
        eq.setConfidence("LOW");
        when(equivalentRankService.convert(any())).thenReturn(eq);

        RecommendationRequestDTO req = new RecommendationRequestDTO();
        req.setProvince("四川");
        req.setYear(2024); // 2024 != 参考年 2023，触发等效位次换算
        req.setSubjectType("物理类");
        req.setRank(9200);

        List<RecommendationResultVO> results = service.recommend(req);
        assertFalse(results.isEmpty());
        // 等效位次换算被调用（V2 预处理生效）
        verify(equivalentRankService, times(1)).convert(any());
    }
}
