package com.recommend.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户行为日志实体类
 * 记录用户的所有操作：点击、浏览、购买、分享、收藏
 */
@Data
@TableName("user_behavior")
public class UserBehavior {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long itemId;
    /** 行为类型: click(点击)/view(浏览)/buy(购买)/share(分享)/collect(收藏) */
    private String behaviorType;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
