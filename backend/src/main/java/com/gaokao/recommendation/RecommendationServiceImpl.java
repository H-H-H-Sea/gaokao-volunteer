package com.gaokao.recommendation;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.entity.AdmissionRecord;
import com.gaokao.entity.EnrollmentPlan;
import com.gaokao.entity.University;
import com.gaokao.mapper.AdmissionRecordMapper;
import com.gaokao.mapper.EnrollmentPlanMapper;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.recommendation.model.RecommendationMetrics;
import com.gaokao.recommendation.model.RecommendationRequestDTO;
import com.gaokao.recommendation.model.RecommendationResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

    private final UniversityMapper universityMapper;
    private final AdmissionRecordMapper admissionRecordMapper;
    private final EnrollmentPlanMapper enrollmentPlanMapper;
    private final RecommendationCalculator calculator;
    private final RecommendationReasonBuilder reasonBuilder;

    @Override
    public List<RecommendationResultVO> recommend(RecommendationRequestDTO request) {
        // 1. 批量查询（避免逐校 N+1）
        List<University> universities = universityMapper.selectList(null);

        List<AdmissionRecord> records = admissionRecordMapper.selectList(
                new LambdaQueryWrapper<AdmissionRecord>()
                        .eq(AdmissionRecord::getProvince, request.getProvince())
                        .eq(AdmissionRecord::getSubjectType, request.getSubjectType())
                        .orderByAsc(AdmissionRecord::getYear));

        List<EnrollmentPlan> plans = enrollmentPlanMapper.selectList(
                new LambdaQueryWrapper<EnrollmentPlan>()
                        .eq(EnrollmentPlan::getProvince, request.getProvince())
                        .eq(EnrollmentPlan::getSubjectType, request.getSubjectType())
                        .orderByAsc(EnrollmentPlan::getYear));

        // 2. 按院校分组
        Map<Long, List<AdmissionRecord>> recordsByUni = records.stream()
                .collect(Collectors.groupingBy(AdmissionRecord::getUniversityId));
        Map<Long, List<EnrollmentPlan>> plansByUni = plans.stream()
                .collect(Collectors.groupingBy(EnrollmentPlan::getUniversityId));

        // 3. 逐校计算
        List<RecommendationResultVO> results = new ArrayList<>();
        for (University university : universities) {
            List<AdmissionRecord> uniRecords = recordsByUni.getOrDefault(university.getId(), List.of());
            List<EnrollmentPlan> uniPlans = plansByUni.getOrDefault(university.getId(), List.of());

            RecommendationMetrics metrics = calculator.calculate(university, uniRecords, uniPlans, request);
            if (metrics == null) {
                continue; // 无数据或不推荐
            }

            RecommendationResultVO vo = new RecommendationResultVO();
            vo.setUniversityId(university.getId());
            vo.setUniversityName(university.getName());
            vo.setRecommendationScore(metrics.getRecommendationScore());
            vo.setRiskLevel(metrics.getRiskLevel().name());
            vo.setRankGap(metrics.getRankGap());
            vo.setRankGapRate(metrics.getRankGapRate());
            vo.setHistoricalAverageRank(metrics.getHistoricalAverageRank());
            vo.setRankTrend(metrics.getRankTrend().name());
            vo.setEnrollmentTrend(metrics.getEnrollmentTrend().name());
            vo.setReasons(reasonBuilder.build(metrics, university, request));
            vo.setDataSource(university.getDataSource());
            results.add(vo);
        }

        // 4. 按推荐分降序
        results.sort(Comparator.comparingInt(RecommendationResultVO::getRecommendationScore).reversed());
        return results;
    }
}
