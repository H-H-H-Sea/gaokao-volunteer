package com.gaokao.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 专业收藏视图对象。
 */
@Data
public class MajorFavoriteVO {

    private Long universityId;
    private String universityName;
    private Long majorId;
    private String majorName;
    private LocalDateTime createdAt;
}
