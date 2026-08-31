package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 专业收藏（用户-院校-专业）。
 */
@Data
@TableName("major_favorite")
public class MajorFavorite {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long universityId;
    private Long majorId;
    private LocalDateTime createdAt;
}
