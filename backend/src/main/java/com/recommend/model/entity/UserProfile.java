package com.recommend.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户画像实体类
 * 存储用户对各个标签的偏好权重
 * 例如：用户张三 → 标签"科幻":0.85, 标签"计算机":0.60
 */
@Data
@TableName("user_profile")
public class UserProfile {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String tag;      // 偏好标签（如：科幻、文学、计算机）
    private Double weight;   // 权重 0-1，越高表示越喜欢

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
