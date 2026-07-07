package com.recommend.model.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 物品视图对象（返回给前端）
 * 包含Goodreads扩展字段 + 推荐系统展示字段
 */
@Data
public class ItemVO {
    private Long id;
    private Long goodreadsBookId;
    private String title;
    private String category;
    private String tags;
    private BigDecimal price;
    private String coverUrl;
    private String smallImageUrl;
    private String description;
    private String author;
    private LocalDate publishDate;
    private Double avgScore;
    private Integer ratingCount;
    private Integer workRatingsCount;
    private Integer workTextReviewsCount;
    /** 评分分布 [1星数, 2星数, 3星数, 4星数, 5星数] */
    private List<Integer> ratingDistribution;
    private Integer booksCount;
    private String isbn;
    private String isbn13;
    private String languageCode;

    /** 推荐理由（如"因为你喜欢《三体》"） */
    private String recommendReason;
    /** 推荐分数（算法打出的分） */
    private Double recommendScore;
}
