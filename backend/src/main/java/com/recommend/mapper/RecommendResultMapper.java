package com.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recommend.model.entity.RecommendResult;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RecommendResultMapper extends BaseMapper<RecommendResult> {

    @Select("SELECT * FROM recommend_result WHERE user_id = #{userId} AND algorithm_type = #{algoType}")
    RecommendResult selectByUserAndAlgo(Long userId, String algoType);

    /** 训练前清除旧缓存 */
    @Delete("DELETE FROM recommend_result WHERE algorithm_type = #{algoType}")
    int deleteByAlgoType(String algoType);
}
