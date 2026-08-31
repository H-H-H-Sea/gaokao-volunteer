package com.gaokao.importer;

import com.gaokao.dto.DataImportRequest;
import com.gaokao.entity.DataImportBatch;
import com.gaokao.entity.DataImportError;
import com.gaokao.mapper.DataImportBatchMapper;
import com.gaokao.mapper.DataImportErrorMapper;
import com.gaokao.mapper.MajorAdmissionRecordMapper;
import com.gaokao.mapper.ScoreSegmentMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataImportServiceTest {

    @Mock
    private ScoreSegmentMapper scoreSegmentMapper;
    @Mock
    private MajorAdmissionRecordMapper majorAdmissionRecordMapper;
    @Mock
    private DataImportBatchMapper batchMapper;
    @Mock
    private DataImportErrorMapper errorMapper;

    private DataImportService service;

    @BeforeEach
    void setUp() {
        CsvParser csvParser = new CsvParser();
        service = new DataImportServiceImpl(csvParser, scoreSegmentMapper, majorAdmissionRecordMapper,
                batchMapper, errorMapper);
        when(batchMapper.insert(any(DataImportBatch.class))).thenAnswer(inv -> {
            DataImportBatch b = inv.getArgument(0);
            b.setId(1L);
            return 1;
        });
    }

    private DataImportRequest request(String csv) {
        DataImportRequest r = new DataImportRequest();
        r.setCsvContent(csv);
        r.setSourceName("测试来源");
        r.setSourceYear(2024);
        r.setDataSource("SAMPLE");
        return r;
    }

    private static final String VALID_CSV = "province,year,subject_type,score,score_rank,same_score_count,cumulative_count\n"
            + "四川,2024,物理类,700,30,30,30\n"
            + "四川,2024,物理类,690,120,90,120\n";

    @Test
    @DisplayName("1. 合法 CSV 导入成功")
    void validCsvImportsSuccessfully() {
        DataImportBatch batch = service.importScoreSegments(request(VALID_CSV));
        assertEquals(2, batch.getTotalCount());
        assertEquals(2, batch.getSuccessCount());
        assertEquals(0, batch.getFailedCount());
        assertEquals(DataImportBatch.STATUS_SUCCESS, batch.getStatus());
        verify(scoreSegmentMapper, times(2)).upsert(any());
    }

    @Test
    @DisplayName("2. 非法年份被拒绝并记录错误")
    void invalidYearRejected() {
        String csv = "province,year,subject_type,score,score_rank,same_score_count,cumulative_count\n"
                + "四川,1800,物理类,700,30,30,30\n";
        DataImportBatch batch = service.importScoreSegments(request(csv));
        assertEquals(1, batch.getFailedCount());
        assertEquals(DataImportBatch.STATUS_FAILED, batch.getStatus());
        verify(errorMapper, times(1)).insert(any(DataImportError.class));
    }

    @Test
    @DisplayName("3. 非法位次被拒绝")
    void invalidRankRejected() {
        String csv = "province,year,subject_type,score,score_rank,same_score_count,cumulative_count\n"
                + "四川,2024,物理类,700,0,30,30\n";
        DataImportBatch batch = service.importScoreSegments(request(csv));
        assertEquals(1, batch.getFailedCount());
    }

    @Test
    @DisplayName("4. 重复导入走 upsert（幂等，不产生重复记录）")
    void duplicateImportIsIdempotent() {
        service.importScoreSegments(request(VALID_CSV));
        service.importScoreSegments(request(VALID_CSV));
        // 两次导入均走 upsert，而非 insert
        verify(scoreSegmentMapper, times(4)).upsert(any());
    }

    @Test
    @DisplayName("5. 部分合法 + 部分非法")
    void partialSuccessRecordsErrors() {
        String csv = "province,year,subject_type,score,score_rank,same_score_count,cumulative_count\n"
                + "四川,2024,物理类,700,30,30,30\n"
                + "四川,1800,物理类,700,30,30,30\n"
                + "四川,2024,物理类,690,120,90,120\n";
        DataImportBatch batch = service.importScoreSegments(request(csv));
        assertEquals(3, batch.getTotalCount());
        assertEquals(2, batch.getSuccessCount());
        assertEquals(1, batch.getFailedCount());
        assertEquals(DataImportBatch.STATUS_PARTIAL_SUCCESS, batch.getStatus());
    }

    @Test
    @DisplayName("6. import_batch 统计正确")
    void batchStatsCorrect() {
        DataImportBatch batch = service.importScoreSegments(request(VALID_CSV));
        assertEquals("score_segment", batch.getDataType());
        assertEquals("测试来源", batch.getSourceName());
        assertEquals(2, batch.getTotalCount());
        assertEquals(2, batch.getSuccessCount());
        assertEquals(0, batch.getFailedCount());
        assertEquals(DataImportBatch.STATUS_SUCCESS, batch.getStatus());
        // 校验批次信息已落库（updateById 被调用）
        verify(batchMapper).updateById(any(DataImportBatch.class));
    }

    @Test
    @DisplayName("7. import_error 记录正确")
    void errorRecordsCorrect() {
        String csv = "province,year,subject_type,score,score_rank,same_score_count,cumulative_count\n"
                + "四川,1800,物理类,700,30,30,30\n";
        service.importScoreSegments(request(csv));

        ArgumentCaptor<DataImportError> captor = ArgumentCaptor.forClass(DataImportError.class);
        verify(errorMapper).insert(captor.capture());
        DataImportError error = captor.getValue();
        assertEquals(1L, error.getBatchId());
        assertEquals(2, error.getRowNumber()); // 数据行号从 2 开始
        assertEquals("INVALID_YEAR", error.getErrorCode());
    }
}
