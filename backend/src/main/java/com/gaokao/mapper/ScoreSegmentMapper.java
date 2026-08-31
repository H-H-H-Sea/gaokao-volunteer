package com.gaokao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gaokao.entity.ScoreSegment;
import org.apache.ibatis.annotations.Insert;

public interface ScoreSegmentMapper extends BaseMapper<ScoreSegment> {

    /**
     * 幂等导入：唯一键 (province, year, subject_type, score) 冲突时更新。
     */
    @Insert("INSERT INTO score_segment (province, year, subject_type, score, score_rank, same_score_count, " +
            "cumulative_count, data_source, source_name, source_url, source_year, import_batch, imported_at) " +
            "VALUES (#{province}, #{year}, #{subjectType}, #{score}, #{scoreRank}, #{sameScoreCount}, " +
            "#{cumulativeCount}, #{dataSource}, #{sourceName}, #{sourceUrl}, #{sourceYear}, #{importBatch}, #{importedAt}) " +
            "ON DUPLICATE KEY UPDATE score_rank = VALUES(score_rank), same_score_count = VALUES(same_score_count), " +
            "cumulative_count = VALUES(cumulative_count), data_source = VALUES(data_source), " +
            "source_name = VALUES(source_name), import_batch = VALUES(import_batch), imported_at = VALUES(imported_at)")
    int upsert(ScoreSegment segment);
}
