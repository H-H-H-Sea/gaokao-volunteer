package com.gaokao.recommendation.major;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.entity.Major;
import com.gaokao.entity.MajorAdmissionRecord;
import com.gaokao.entity.University;
import com.gaokao.mapper.MajorAdmissionRecordMapper;
import com.gaokao.mapper.MajorMapper;
import com.gaokao.mapper.UniversityMapper;
import com.gaokao.query.EquivalentRankQuery;
import com.gaokao.service.EquivalentRankService;
import com.gaokao.vo.EquivalentRankResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MajorRecommendationServiceImpl implements MajorRecommendationService {

    private final UniversityMapper universityMapper;
    private final MajorMapper majorMapper;
    private final MajorAdmissionRecordMapper majorAdmissionRecordMapper;
    private final EquivalentRankService equivalentRankService;
    private final MajorRecommendationCalculator calculator;

    @Override
    public List<MajorRecommendationResultVO> recommend(MajorRecommendationRequestDTO request) {
        // 1. 批量查询（避免 N+1）
        List<University> universities = universityMapper.selectList(null);
        List<Major> majors = majorMapper.selectList(null);
        List<MajorAdmissionRecord> records = majorAdmissionRecordMapper.selectList(
                new LambdaQueryWrapper<MajorAdmissionRecord>()
                        .eq(MajorAdmissionRecord::getProvince, request.getProvince())
                        .eq(MajorAdmissionRecord::getSubjectType, request.getSubjectType())
                        .orderByAsc(MajorAdmissionRecord::getYear));

        Map<Long, University> universityMap = universities.stream()
                .collect(Collectors.toMap(University::getId, Function.identity()));
        Map<Long, Major> majorMap = majors.stream()
                .collect(Collectors.toMap(Major::getId, Function.identity()));

        // 按 (universityId, majorId) 分组
        Map<Long, Map<Long, List<MajorAdmissionRecord>>> recordsByUniMajor = records.stream()
                .collect(Collectors.groupingBy(MajorAdmissionRecord::getUniversityId,
                        Collectors.groupingBy(MajorAdmissionRecord::getMajorId)));

        // 2. 等效位次预处理
        int referenceYear = records.stream().mapToInt(MajorAdmissionRecord::getYear).max().orElse(request.getYear());
        EffectiveRank effective = resolveEffectiveRank(request, referenceYear);

        // 3. 逐专业计算
        List<MajorRecommendationResultVO> results = new ArrayList<>();
        for (Map.Entry<Long, Map<Long, List<MajorAdmissionRecord>>> uniEntry : recordsByUniMajor.entrySet()) {
            Long universityId = uniEntry.getKey();
            University university = universityMap.get(universityId);
            if (university == null) {
                continue;
            }
            // targetUniversityIds 过滤
            if (request.getTargetUniversityIds() != null && !request.getTargetUniversityIds().isEmpty()
                    && !request.getTargetUniversityIds().contains(universityId)) {
                continue;
            }
            for (Map.Entry<Long, List<MajorAdmissionRecord>> majorEntry : uniEntry.getValue().entrySet()) {
                Major major = majorMap.get(majorEntry.getKey());
                if (major == null) {
                    continue;
                }
                MajorRecommendationResultVO vo = calculator.calculate(
                        university, major, majorEntry.getValue(), effective.rank(), effective.degraded(), request);
                if (vo != null) {
                    results.add(vo);
                }
            }
        }

        results.sort(Comparator.comparingInt(MajorRecommendationResultVO::getRecommendationScore).reversed());
        return results;
    }

    private EffectiveRank resolveEffectiveRank(MajorRecommendationRequestDTO request, int referenceYear) {
        int effectiveRank = request.getRank();
        boolean degraded = false;
        if (request.getYear() != null && request.getYear() != referenceYear) {
            try {
                EquivalentRankQuery query = new EquivalentRankQuery();
                query.setProvince(request.getProvince());
                query.setSubjectType(request.getSubjectType());
                query.setSourceYear(request.getYear());
                query.setSourceRank(request.getRank());
                query.setTargetYear(referenceYear);
                EquivalentRankResult eq = equivalentRankService.convert(query);
                if (eq.getEquivalentRank() != null) {
                    effectiveRank = eq.getEquivalentRank();
                    degraded = "LOW".equals(eq.getConfidence());
                }
            } catch (Exception e) {
                degraded = true;
            }
        }
        return new EffectiveRank(effectiveRank, degraded);
    }

    private record EffectiveRank(int rank, boolean degraded) {
    }
}
