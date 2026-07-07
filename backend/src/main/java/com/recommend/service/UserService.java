package com.recommend.service;

import com.recommend.model.entity.User;
import com.recommend.model.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {

    /** 用户注册 */
    User register(String username, String password, String email);

    /** 用户登录，成功返回用户信息，失败返回null */
    User login(String username, String password);

    /** 根据ID获取用户 */
    User getById(Long id);

    /** 获取用户画像信息（含偏好标签） */
    UserVO getUserProfile(Long userId);

    /** 更新用户画像（计算用户对各类别的偏好权重） */
    void updateUserProfile(Long userId);

    /** 统计用户总数 */
    Long countUsers();
}
