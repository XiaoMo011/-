package com.recommend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recommend.mapper.*;
import com.recommend.model.entity.*;
import com.recommend.model.vo.UserVO;
import com.recommend.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private UserProfileMapper userProfileMapper;
    @Resource
    private RatingMapper ratingMapper;
    @Resource
    private ItemMapper itemMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User register(String username, String password, String email) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        if (userMapper.selectCount(wrapper) > 0) {
            return null;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        userMapper.insert(user);
        return user;
    }

    @Override
    public User login(String username, String password) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);

        if (user == null) return null;

        if (passwordEncoder.matches(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    @Override
    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public UserVO getUserProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) return null;

        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setEmail(user.getEmail());
        vo.setAvatarUrl(user.getAvatarUrl());

        // 加载用户画像标签（如果为空，实时计算）
        List<UserProfile> profiles = userProfileMapper.selectByUserId(userId);
        if (profiles.isEmpty()) {
            // 实时计算画像
            computeAndSaveProfile(userId);
            profiles = userProfileMapper.selectByUserId(userId);
        }

        List<UserVO.TagVO> tags = profiles.stream()
                .filter(p -> !com.recommend.common.CategoryTranslator.isStatusCategory(p.getTag()))
                .sorted((a, b) -> Double.compare(b.getWeight(), a.getWeight()))
                .map(p -> {
            UserVO.TagVO tagVO = new UserVO.TagVO();
            tagVO.setTag(com.recommend.common.CategoryTranslator.toCN(p.getTag()));
            tagVO.setWeight(p.getWeight());
            return tagVO;
        }).collect(Collectors.toList());
        vo.setProfileTags(tags);

        return vo;
    }

    @Override
    @Transactional
    public void updateUserProfile(Long userId) {
        computeAndSaveProfile(userId);
    }

    /**
     * 根据用户评分记录，计算用户对各类别的偏好权重
     *
     * 算法：
     * 1. 取出用户所有评分记录
     * 2. 关联物品表，查出每个已评分物品的 category（类别）
     * 3. 按类别聚合：该类别下所有评分的平均分 / 5.0 = 权重
     * 4. 存入 user_profile 表
     */
    private void computeAndSaveProfile(Long userId) {
        List<Rating> ratings = ratingMapper.selectByUserId(userId);
        if (ratings.isEmpty()) return;

        // 1. 收集每个已评分物品的类别
        // Map<category, List<score>>
        Map<String, List<Integer>> categoryScores = new LinkedHashMap<>();

        for (Rating rating : ratings) {
            Item item = itemMapper.selectById(rating.getItemId());
            if (item == null || item.getCategory() == null) continue;

            String category = item.getCategory();
            categoryScores.computeIfAbsent(category, k -> new ArrayList<>())
                          .add(rating.getScore());
        }

        if (categoryScores.isEmpty()) return;

        // 2. 计算每个类别的偏好权重
        // 权重 = avgScore / 5.0 (归一化到 0-1)
        Map<String, Double> profileWeights = new LinkedHashMap<>();
        for (Map.Entry<String, List<Integer>> entry : categoryScores.entrySet()) {
            double avg = entry.getValue().stream()
                    .mapToInt(Integer::intValue)
                    .average()
                    .orElse(0.0);
            double weight = avg / 5.0;
            profileWeights.put(entry.getKey(), Math.min(1.0, Math.max(0.0, weight)));
        }

        // 3. 写入 user_profile 表（先删后批量插入）
        userProfileMapper.deleteByUserId(userId);
        for (Map.Entry<String, Double> entry : profileWeights.entrySet()) {
            UserProfile profile = new UserProfile();
            profile.setUserId(userId);
            profile.setTag(entry.getKey());
            profile.setWeight(entry.getValue());
            try {
                userProfileMapper.insert(profile);
            } catch (Exception e) {
                // 标签重复则跳过
            }
        }
    }

    @Override
    public Long countUsers() {
        return userMapper.selectCount(null);
    }
}
