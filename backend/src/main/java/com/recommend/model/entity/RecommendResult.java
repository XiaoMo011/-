package com.recommend.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 推荐结果缓存实体类
 * 离线计算好的推荐结果存在这里，用户请求时直接取
 */
@Data
@TableName("recommend_result")
public class RecommendResult {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    /** 推荐的物品ID列表，JSON数组格式: [1,5,12,30,...] */
    private String itemIds;
    /** 对应的推荐分数，JSON数组格式: [0.95,0.88,0.76,...] */
    private String itemScores;
    /** 算法类型: hybrid/user-cf/item-cf/content/lfm */
    private String algorithmType;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
