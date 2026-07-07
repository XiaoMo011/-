package com.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recommend.model.entity.UserBookShelf;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserBookShelfMapper extends BaseMapper<UserBookShelf> {

    @Select("SELECT * FROM user_book_shelf WHERE user_id = #{userId} AND status = #{status} ORDER BY create_time DESC")
    List<UserBookShelf> selectByUserAndStatus(Long userId, String status);

    @Select("SELECT * FROM user_book_shelf WHERE user_id = #{userId} AND item_id = #{itemId}")
    UserBookShelf selectByUserAndItem(Long userId, Long itemId);

    @Select("SELECT COUNT(*) FROM user_book_shelf WHERE user_id = #{userId} AND status = #{status}")
    int countByUserAndStatus(Long userId, String status);
}
