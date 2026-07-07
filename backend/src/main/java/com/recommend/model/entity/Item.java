package com.recommend.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 物品实体类（以图书为例）
 * 对应数据库 item 表，包含Goodreads扩展字段
 */
@Data
@TableName("item")
public class Item {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long goodreadsBookId;
    private String title;
    private String category;
    private String tags;
    private BigDecimal price;
    private String coverUrl;
    @TableField("small_image_url")
    private String smallImageUrl;
    private String description;
    private String author;
    private LocalDate publishDate;
    private Double avgScore;
    private Integer ratingCount;
    @TableField("work_ratings_count")
    private Integer workRatingsCount;
    @TableField("work_text_reviews_count")
    private Integer workTextReviewsCount;
    @TableField("ratings_1")
    private Integer ratings1;
    @TableField("ratings_2")
    private Integer ratings2;
    @TableField("ratings_3")
    private Integer ratings3;
    @TableField("ratings_4")
    private Integer ratings4;
    @TableField("ratings_5")
    private Integer ratings5;
    @TableField("books_count")
    private Integer booksCount;
    private String isbn;
    private String isbn13;
    @TableField("language_code")
    private String languageCode;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
