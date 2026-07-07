package com.recommend.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_book_shelf")
public class UserBookShelf {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long itemId;
    private String status;  // want_read / reading
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
