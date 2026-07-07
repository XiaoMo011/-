package com.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recommend.model.entity.BookReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BookReviewMapper extends BaseMapper<BookReview> {

    @Select("SELECT * FROM book_review WHERE item_id = #{itemId} ORDER BY create_time DESC")
    List<BookReview> selectByItemId(Long itemId);

    @Select("SELECT COUNT(*) FROM book_review WHERE item_id = #{itemId}")
    int countByItemId(Long itemId);
}
