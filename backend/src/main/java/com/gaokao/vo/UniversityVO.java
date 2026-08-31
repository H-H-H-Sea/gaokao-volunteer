package com.gaokao.vo;

import lombok.Data;

/**
 * 院校响应视图对象。
 */
@Data
public class UniversityVO {

    private Long id;
    private String code;
    private String name;
    private String englishName;
    private String province;
    private String city;
    private String level;
    private String type;
    private String nature;
    private String website;
    private String description;
    private String tags;
    private String dataSource;
}
