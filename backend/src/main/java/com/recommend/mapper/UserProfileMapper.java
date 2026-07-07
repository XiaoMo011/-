package com.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recommend.model.entity.UserProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserProfileMapper extends BaseMapper<UserProfile> {

    @Select("SELECT * FROM user_profile WHERE user_id = #{userId}")
    List<UserProfile> selectByUserId(Long userId);

    /** 删除用户旧画像（更新前先删） */
    @Delete("DELETE FROM user_profile WHERE user_id = #{userId}")
    void deleteByUserId(Long userId);
}
