package com.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.entity.ScoreSegment;
import com.gaokao.mapper.ScoreSegmentMapper;
import com.gaokao.query.EquivalentRankQuery;
import com.gaokao.service.EquivalentRankService;
import com.gaokao.vo.EquivalentRankResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 跨年份等效位次换算。
 *
 * <p>思路：位次本身随考生总数波动，直接用绝对位次跨年比较会失真。
 * 用「位次 / 总人数」得到考生在全体的累计比例（percentile），再映射到目标年份的对应位次。</p>
 */
@Service
@RequiredArgsConstructor
public class EquivalentRankServiceImpl implements EquivalentRankService {

    private final ScoreSegmentMapper scoreSegmentMapper;

    @Override
    public EquivalentRankResult convert(EquivalentRankQuery query) {
        List<ScoreSegment> source = querySegments(query.getProvince(), query.getSubjectType(), query.getSourceYear());
        List<ScoreSegment> target = querySegments(query.getProvince(), query.getSubjectType(), query.getTargetYear());

        int totalSource = maxCumulative(source);
        int totalTarget = maxCumulative(target);

        EquivalentRankResult result = new EquivalentRankResult();
        result.setSourceYear(query.getSourceYear());
        result.setTargetYear(query.getTargetYear());
        result.setOriginalRank(query.getSourceRank());

        // 数据缺失降级：不伪造，直接采用原始位次近似，置信度 LOW
        if (totalSource <= 0) {
            result.setEquivalentRank(query.getSourceRank());
            result.setConfidence("LOW");
            result.setDataSource(dataSource(source));
            result.setNote(query.getSourceYear() + " 年一分一段数据缺失，本次采用原始位次进行近似比较。");
            return result;
        }
        if (totalTarget <= 0) {
            result.setEquivalentRank(query.getSourceRank());
            result.setConfidence("LOW");
            result.setDataSource(dataSource(source));
            result.setNote(query.getTargetYear() + " 年一分一段数据缺失，本次采用原始位次进行近似比较。");
            return result;
        }

        double sourcePercentile = query.getSourceRank() / (double) totalSource;
        int equivalentRank = (int) Math.round(sourcePercentile * totalTarget);
        double targetPercentile = equivalentRank / (double) totalTarget;

        result.setEquivalentRank(equivalentRank);
        result.setOriginalPercentile(round4(sourcePercentile));
        result.setTargetPercentile(round4(targetPercentile));
        result.setConfidence("HIGH");
        result.setDataSource(dataSource(target));
        return result;
    }

    private List<ScoreSegment> querySegments(String province, String subjectType, Integer year) {
        return scoreSegmentMapper.selectList(new LambdaQueryWrapper<ScoreSegment>()
                .eq(ScoreSegment::getProvince, province)
                .eq(ScoreSegment::getSubjectType, subjectType)
                .eq(ScoreSegment::getYear, year)
                .orderByDesc(ScoreSegment::getScore));
    }

    private int maxCumulative(List<ScoreSegment> segments) {
        return segments.stream()
                .mapToInt(s -> s.getCumulativeCount() == null ? 0 : s.getCumulativeCount())
                .max()
                .orElse(0);
    }

    private String dataSource(List<ScoreSegment> segments) {
        boolean real = segments.stream().anyMatch(s -> "REAL".equals(s.getDataSource()));
        return real ? "REAL" : "MOCK";
    }

    private double round4(double v) {
        return Math.round(v * 10000) / 10000.0;
    }
}
