package com.gaokao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gaokao.entity.MajorAdmissionRecord;
import org.apache.ibatis.annotations.Insert;

public interface MajorAdmissionRecordMapper extends BaseMapper<MajorAdmissionRecord> {

    /**
     * 幂等导入：唯一键 (university_id, major_id, province, year, subject_type) 冲突时更新。
     */
    @Insert("INSERT INTO major_admission_record (university_id, major_id, province, year, subject_type, " +
            "min_score, min_rank, enrollment_count, data_source, source_name, import_batch) " +
            "VALUES (#{universityId}, #{majorId}, #{province}, #{year}, #{subjectType}, " +
            "#{minScore}, #{minRank}, #{enrollmentCount}, #{dataSource}, #{sourceName}, #{importBatch}) " +
            "ON DUPLICATE KEY UPDATE min_score = VALUES(min_score), min_rank = VALUES(min_rank), " +
            "enrollment_count = VALUES(enrollment_count), data_source = VALUES(data_source), " +
            "source_name = VALUES(source_name), import_batch = VALUES(import_batch)")
    int upsert(MajorAdmissionRecord record);
}
