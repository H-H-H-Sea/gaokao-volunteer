package com.gaokao.importer;

import com.gaokao.dto.DataImportRequest;
import com.gaokao.entity.DataImportBatch;

public interface DataImportService {

    /** 导入一分一段表（幂等） */
    DataImportBatch importScoreSegments(DataImportRequest request);

    /** 导入专业级历史录取记录（幂等） */
    DataImportBatch importMajorAdmissionRecords(DataImportRequest request);
}
