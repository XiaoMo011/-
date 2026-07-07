package com.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recommend.model.entity.Item;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ItemMapper extends BaseMapper<Item> {

    /** 根据类别查物品 */
    @Select("SELECT * FROM item WHERE category = #{category} ORDER BY avg_score DESC LIMIT #{limit}")
    List<Item> selectByCategory(String category, int limit);

    /** 热门物品（按评分人数排序） */
    @Select("SELECT * FROM item ORDER BY rating_count DESC LIMIT #{limit}")
    List<Item> selectHotItems(int limit);

    /** 搜索物品 */
    @Select("SELECT * FROM item WHERE title LIKE CONCAT('%',#{keyword},'%') OR tags LIKE CONCAT('%',#{keyword},'%') LIMIT #{limit}")
    List<Item> search(String keyword, int limit);
}
