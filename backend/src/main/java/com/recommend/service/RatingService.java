package com.recommend.service;

import com.recommend.model.entity.Rating;

import java.util.List;
import java.util.Map;

/**
 * 评分服务接口
 * 评分数据是协同过滤算法的核心输入
 */
public interface RatingService {

    /** 用户给物品打分 */
    Rating rate(Long userId, Long itemId, Integer score);

    /** 获取用户的所有评分 */
    List<Rating> getUserRatings(Long userId);

    /** 获取所有评分（离线训练用） */
    List<Rating> getAllRatings();

    /**
     * 构建用户-物品评分矩阵
     * 返回 Map<用户ID, Map<物品ID, 评分>>
     * 这是所有协同过滤算法的输入格式
     */
    Map<Long, Map<Long, Double>> buildRatingMatrix();

    /** 获取用户的评分映射（用户评分过的物品→评分） */
    Map<Long, Double> getUserRatingMap(Long userId);

    /** 统计评分数 */
    Long countRatings();

    /** 检查用户是否已评分 */
    boolean hasRated(Long userId, Long itemId);

    /** 获取评分分布（1-5星各有多少人，柱状图用） */
    List<Map<String, Object>> getScoreDistribution();

    /** 获取全站平均评分 */
    Double getAvgRating();

    /** 统计注册用户的评分总数 */
    Long countRegisteredUserRatings();
}
