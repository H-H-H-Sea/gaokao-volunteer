package com.gaokao.vo;

import lombok.Data;

/**
 * 专业响应视图对象。
 */
@Data
public class MajorVO {

    private Long id;
    private String code;
    private String name;
    private String category;
    private String level;
    private String description;
    private String dataSource;
}
