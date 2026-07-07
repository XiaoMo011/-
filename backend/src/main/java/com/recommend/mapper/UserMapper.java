package com.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recommend.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper
 * 继承MyBatis-Plus的BaseMapper后，自动拥有增删改查基本方法
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
