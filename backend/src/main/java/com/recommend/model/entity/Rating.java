package com.recommend.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评分实体类
 * 这是协同过滤算法的核心输入数据
 */
@Data
@TableName("rating")
public class Rating {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long itemId;
    private Integer score;   // 1-5分

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
