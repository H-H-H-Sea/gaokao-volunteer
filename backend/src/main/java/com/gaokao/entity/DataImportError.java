package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据导入错误记录。
 */
@Data
@TableName("data_import_error")
public class DataImportError {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long batchId;

    @TableField("`row_number`")
    private Integer rowNumber;

    private String rawData;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime createdAt;
}
