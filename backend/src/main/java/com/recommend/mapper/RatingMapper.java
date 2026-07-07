package com.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recommend.model.entity.Rating;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RatingMapper extends BaseMapper<Rating> {

    /** 查询某个用户的所有评分（算法核心查询） */
    @Select("SELECT * FROM rating WHERE user_id = #{userId}")
    List<Rating> selectByUserId(Long userId);

    /** 查询某个物品的所有评分 */
    @Select("SELECT * FROM rating WHERE item_id = #{itemId}")
    List<Rating> selectByItemId(Long itemId);

    /** 获取全量评分数据（离线训练用） */
    @Select("SELECT * FROM rating")
    List<Rating> selectAllRatings();

    /** 统计评分总数 */
    @Select("SELECT COUNT(*) FROM rating")
    Long countRatings();

    /** 统计注册用户的评分数 */
    @Select("SELECT COUNT(*) FROM rating r INNER JOIN user u ON r.user_id = u.id")
    Long countRegisteredUserRatings();

    /** 检查用户是否已评分某物品 */
    @Select("SELECT * FROM rating WHERE user_id = #{userId} AND item_id = #{itemId}")
    Rating selectByUserAndItem(@Param("userId") Long userId, @Param("itemId") Long itemId);

    /** 获取系统注册用户的评分（过滤掉CSV中不存在的外部用户） */
    @Select("SELECT r.* FROM rating r INNER JOIN user u ON r.user_id = u.id")
    List<Rating> selectRegisteredUserRatings();

    /** 获取指定用户列表的评分 */
    @Select("<script>SELECT * FROM rating WHERE user_id IN " +
            "<foreach collection='userIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    List<Rating> selectByUserIds(@Param("userIds") List<Long> userIds);
}
