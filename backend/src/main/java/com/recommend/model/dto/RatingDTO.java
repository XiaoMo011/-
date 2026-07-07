package com.recommend.model.dto;

import lombok.Data;

/**
 * 评分请求参数
 */
@Data
public class RatingDTO {
    private Long itemId;
    private Integer score;  // 1-5
}
