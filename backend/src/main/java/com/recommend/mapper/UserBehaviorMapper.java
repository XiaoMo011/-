package com.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recommend.model.entity.UserBehavior;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserBehaviorMapper extends BaseMapper<UserBehavior> {

    /** 查询用户的所有行为日志 */
    @Select("SELECT * FROM user_behavior WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<UserBehavior> selectByUserId(Long userId);

    /** 统计用户各类行为次数 */
    @Select("SELECT behavior_type, COUNT(*) as cnt FROM user_behavior " +
            "WHERE user_id = #{userId} GROUP BY behavior_type")
    List<java.util.Map<String, Object>> countBehaviorByType(@Param("userId") Long userId);
}
