package com.gaokao.recommendation;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.entity.AdmissionRecord;
import com.gaokao.entity.EnrollmentPlan;
import com.gaokao.entity.University;
import com.gaokao.mapper.AdmissionRecordMapper;
import com.gaokao.mapper.EnrollmentPlanMapper;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.query.EquivalentRankQuery;
import com.gaokao.recommendation.model.RecommendationMetrics;
import com.gaokao.recommendation.model.RecommendationRequestDTO;
import com.gaokao.recommendation.model.RecommendationResultVO;
import com.gaokao.service.EquivalentRankService;
import com.gaokao.vo.EquivalentRankResult;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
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
    private final EquivalentRankService equivalentRankService;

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

        // V2 预处理：跨年份等效位次换算（数据缺失时降级为原始位次）
        RecommendationRequestDTO effectiveRequest = buildEffectiveRequest(request, records);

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

            RecommendationMetrics metrics = calculator.calculate(university, uniRecords, uniPlans, effectiveRequest);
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

    /**
     * V2 预处理：把考生位次换算到参考年份（最新数据年份）的等效位次，
     * 缺少一分一段数据时降级为原始位次。
     */
    private RecommendationRequestDTO buildEffectiveRequest(RecommendationRequestDTO request,
                                                           List<AdmissionRecord> records) {
        RecommendationRequestDTO effective = new RecommendationRequestDTO();
        BeanUtils.copyProperties(request, effective);
        if (request.getYear() == null || request.getRank() == null || records.isEmpty()) {
            return effective;
        }
        int referenceYear = records.stream()
                .mapToInt(AdmissionRecord::getYear)
                .max()
                .orElse(request.getYear());
        if (referenceYear == request.getYear()) {
            return effective;
        }
        try {
            EquivalentRankQuery query = new EquivalentRankQuery();
            query.setProvince(request.getProvince());
            query.setSubjectType(request.getSubjectType());
            query.setSourceYear(request.getYear());
            query.setSourceRank(request.getRank());
            query.setTargetYear(referenceYear);
            EquivalentRankResult eq = equivalentRankService.convert(query);
            if (eq.getEquivalentRank() != null) {
                effective.setRank(eq.getEquivalentRank());
            }
        } catch (Exception e) {
            // 换算失败，降级用原始位次
        }
        return effective;
    }
}
