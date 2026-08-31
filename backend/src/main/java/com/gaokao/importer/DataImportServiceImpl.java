package com.gaokao.importer;

import com.gaokao.dto.DataImportRequest;
import com.gaokao.entity.DataImportBatch;
import com.gaokao.entity.DataImportError;
import com.gaokao.entity.MajorAdmissionRecord;
import com.gaokao.entity.ScoreSegment;
import com.gaokao.mapper.DataImportBatchMapper;
import com.gaokao.mapper.DataImportErrorMapper;
import com.gaokao.mapper.MajorAdmissionRecordMapper;
import com.gaokao.mapper.ScoreSegmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 数据导入服务：解析 CSV → 逐行校验 → 幂等 UPSERT → 批次/错误追踪。
 *
 * <p>幂等策略：利用目标表的唯一键做 {@code INSERT ... ON DUPLICATE KEY UPDATE}，
 * 重复导入同一份数据不会产生重复记录。</p>
 */
@Service
@RequiredArgsConstructor
public class DataImportServiceImpl implements DataImportService {

    private final CsvParser csvParser;
    private final ScoreSegmentMapper scoreSegmentMapper;
    private final MajorAdmissionRecordMapper majorAdmissionRecordMapper;
    private final DataImportBatchMapper batchMapper;
    private final DataImportErrorMapper errorMapper;

    @Override
    public DataImportBatch importScoreSegments(DataImportRequest request) {
        DataImportBatch batch = startBatch("score_segment", request);
        List<Map<String, String>> rows = csvParser.parse(request.getCsvContent());
        batch.setTotalCount(rows.size());

        int success = 0;
        int failed = 0;
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < rows.size(); i++) {
            try {
                scoreSegmentMapper.upsert(parseScoreSegment(rows.get(i), request, now));
                success++;
            } catch (RowValidationException e) {
                failed++;
                recordError(batch.getId(), i + 2, rows.get(i), e);
            }
        }
        return finishBatch(batch, success, failed);
    }

    @Override
    public DataImportBatch importMajorAdmissionRecords(DataImportRequest request) {
        DataImportBatch batch = startBatch("major_admission_record", request);
        List<Map<String, String>> rows = csvParser.parse(request.getCsvContent());
        batch.setTotalCount(rows.size());

        int success = 0;
        int failed = 0;
        for (int i = 0; i < rows.size(); i++) {
            try {
                majorAdmissionRecordMapper.upsert(parseMajorAdmissionRecord(rows.get(i), request));
                success++;
            } catch (RowValidationException e) {
                failed++;
                recordError(batch.getId(), i + 2, rows.get(i), e);
            }
        }
        return finishBatch(batch, success, failed);
    }

    // ------------------------------------------------------------------
    // 行解析与校验
    // ------------------------------------------------------------------
    private ScoreSegment parseScoreSegment(Map<String, String> row, DataImportRequest request, LocalDateTime now) {
        String province = required(row, "province", "省份不能为空");
        String subjectType = required(row, "subject_type", "科类不能为空");
        int year = parseInt(row, "year", "年份非法");
        int score = parseInt(row, "score", "分数非法");
        int scoreRank = parsePositive(row, "score_rank", "位次必须为正");
        int sameScoreCount = parseIntAllowZero(row, "same_score_count", "同分人数非法");
        int cumulativeCount = parseIntAllowZero(row, "cumulative_count", "累计人数非法");

        if (year < 2000 || year > 2030) {
            throw new RowValidationException("INVALID_YEAR", "年份 " + year + " 超出合理范围");
        }
        if (score < 0 || score > 750) {
            throw new RowValidationException("INVALID_SCORE", "分数 " + score + " 超出合理范围");
        }

        ScoreSegment entity = new ScoreSegment();
        entity.setProvince(province);
        entity.setYear(year);
        entity.setSubjectType(subjectType);
        entity.setScore(score);
        entity.setScoreRank(scoreRank);
        entity.setSameScoreCount(sameScoreCount);
        entity.setCumulativeCount(cumulativeCount);
        entity.setDataSource(request.getDataSource());
        entity.setSourceName(request.getSourceName());
        entity.setSourceUrl(request.getSourceUrl());
        entity.setSourceYear(request.getSourceYear());
        entity.setImportedAt(now);
        return entity;
    }

    private MajorAdmissionRecord parseMajorAdmissionRecord(Map<String, String> row, DataImportRequest request) {
        long universityId = parseLong(row, "university_id", "院校 ID 非法");
        long majorId = parseLong(row, "major_id", "专业 ID 非法");
        String province = required(row, "province", "省份不能为空");
        int year = parseInt(row, "year", "年份非法");
        String subjectType = required(row, "subject_type", "科类不能为空");
        int minScore = parseIntAllowZero(row, "min_score", "最低分非法");
        int minRank = parsePositive(row, "min_rank", "最低位次必须为正");
        int enrollmentCount = parseIntAllowZero(row, "enrollment_count", "录取人数非法");

        if (year < 2000 || year > 2030) {
            throw new RowValidationException("INVALID_YEAR", "年份 " + year + " 超出合理范围");
        }

        MajorAdmissionRecord entity = new MajorAdmissionRecord();
        entity.setUniversityId(universityId);
        entity.setMajorId(majorId);
        entity.setProvince(province);
        entity.setYear(year);
        entity.setSubjectType(subjectType);
        entity.setMinScore(minScore);
        entity.setMinRank(minRank);
        entity.setEnrollmentCount(enrollmentCount);
        entity.setDataSource(request.getDataSource());
        entity.setSourceName(request.getSourceName());
        entity.setImportBatch(null);
        return entity;
    }

    // ------------------------------------------------------------------
    // 批次与错误追踪
    // ------------------------------------------------------------------
    private DataImportBatch startBatch(String dataType, DataImportRequest request) {
        DataImportBatch batch = new DataImportBatch();
        batch.setBatchNo(generateBatchNo(dataType));
        batch.setDataType(dataType);
        batch.setSourceName(request.getSourceName());
        batch.setSourceUrl(request.getSourceUrl());
        batch.setSourceYear(request.getSourceYear());
        batch.setTotalCount(0);
        batch.setSuccessCount(0);
        batch.setFailedCount(0);
        batch.setStatus(DataImportBatch.STATUS_RUNNING);
        batch.setStartedAt(LocalDateTime.now());
        batchMapper.insert(batch);
        return batch;
    }

    private DataImportBatch finishBatch(DataImportBatch batch, int success, int failed) {
        batch.setSuccessCount(success);
        batch.setFailedCount(failed);
        if (success == batch.getTotalCount() && failed == 0) {
            batch.setStatus(DataImportBatch.STATUS_SUCCESS);
        } else if (success > 0) {
            batch.setStatus(DataImportBatch.STATUS_PARTIAL_SUCCESS);
        } else {
            batch.setStatus(DataImportBatch.STATUS_FAILED);
        }
        batch.setFinishedAt(LocalDateTime.now());
        batchMapper.updateById(batch);
        return batch;
    }

    private void recordError(Long batchId, int rowNumber, Map<String, String> row, RowValidationException e) {
        DataImportError error = new DataImportError();
        error.setBatchId(batchId);
        error.setRowNumber(rowNumber);
        error.setRawData(row.toString());
        error.setErrorCode(e.getCode());
        error.setErrorMessage(e.getMessage());
        errorMapper.insert(error);
    }

    private String generateBatchNo(String dataType) {
        return dataType + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    // ------------------------------------------------------------------
    // 字段读取辅助
    // ------------------------------------------------------------------
    private String required(Map<String, String> row, String key, String message) {
        String v = row.get(key);
        if (v == null || v.isBlank()) {
            throw new RowValidationException("MISSING_FIELD", message);
        }
        return v;
    }

    private int parseInt(Map<String, String> row, String key, String message) {
        try {
            return Integer.parseInt(required(row, key, message));
        } catch (NumberFormatException e) {
            throw new RowValidationException("INVALID_NUMBER", message);
        }
    }

    private long parseLong(Map<String, String> row, String key, String message) {
        try {
            return Long.parseLong(required(row, key, message));
        } catch (NumberFormatException e) {
            throw new RowValidationException("INVALID_NUMBER", message);
        }
    }

    private int parsePositive(Map<String, String> row, String key, String message) {
        int v = parseInt(row, key, message);
        if (v <= 0) {
            throw new RowValidationException("INVALID_RANGE", message);
        }
        return v;
    }

    private int parseIntAllowZero(Map<String, String> row, String key, String message) {
        int v = parseInt(row, key, message);
        if (v < 0) {
            throw new RowValidationException("INVALID_RANGE", message);
        }
        return v;
    }
}
