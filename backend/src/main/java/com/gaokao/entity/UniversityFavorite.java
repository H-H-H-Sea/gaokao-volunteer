package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 院校收藏实体（用户-院校 多对多）。
 */
@Data
@TableName("university_favorite")
public class UniversityFavorite {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long universityId;
    private LocalDateTime createdAt;
}
