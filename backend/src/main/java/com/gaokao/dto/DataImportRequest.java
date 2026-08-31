package com.gaokao.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 数据导入请求（Demo 直接传 CSV 内容，便于复现，而非文件上传）。
 */
@Data
public class DataImportRequest {

    @NotBlank(message = "CSV 内容不能为空")
    private String csvContent;

    private String sourceName;
    private String sourceUrl;
    private Integer sourceYear;

    /** MOCK / REAL / SAMPLE */
    @NotBlank(message = "数据来源不能为空")
    private String dataSource;
}
