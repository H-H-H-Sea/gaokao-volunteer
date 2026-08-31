package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 院校实体。
 */
@Data
@TableName("university")
public class University {

    @TableId(type = IdType.AUTO)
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
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
