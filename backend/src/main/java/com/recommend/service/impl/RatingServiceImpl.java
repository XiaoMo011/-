package com.recommend.service.impl;

import com.recommend.mapper.RatingMapper;
import com.recommend.model.entity.Rating;
import com.recommend.service.RatingService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 评分服务实现
 */
@Service
public class RatingServiceImpl implements RatingService {

    @Resource
    private RatingMapper ratingMapper;
    @Resource
    private JdbcTemplate jdbcTemplate;

    @Override
    public Rating rate(Long userId, Long itemId, Integer score) {
        // 检查是否已评分，已评分则更新
        Rating existing = ratingMapper.selectByUserAndItem(userId, itemId);
        if (existing != null) {
            existing.setScore(score);
            ratingMapper.updateById(existing);
            return existing;
        }

        Rating rating = new Rating();
        rating.setUserId(userId);
        rating.setItemId(itemId);
        rating.setScore(score);
        ratingMapper.insert(rating);
        return rating;
    }

    @Override
    public List<Rating> getUserRatings(Long userId) {
        return ratingMapper.selectByUserId(userId);
    }

    @Override
    public List<Rating> getAllRatings() {
        return ratingMapper.selectAllRatings();
    }

    @Override
    public Map<Long, Map<Long, Double>> buildRatingMatrix() {
        // 构建 用户→(物品→评分) 的二维Map
        // 这是所有协同过滤算法的标准输入格式
        List<Rating> allRatings = ratingMapper.selectAllRatings();
        Map<Long, Map<Long, Double>> matrix = new HashMap<>();

        for (Rating r : allRatings) {
            matrix.computeIfAbsent(r.getUserId(), k -> new HashMap<>())
                  .put(r.getItemId(), (double) r.getScore());
        }
        return matrix;
    }

    @Override
    public Map<Long, Double> getUserRatingMap(Long userId) {
        List<Rating> ratings = ratingMapper.selectByUserId(userId);
        Map<Long, Double> map = new HashMap<>();
        for (Rating r : ratings) {
            map.put(r.getItemId(), (double) r.getScore());
        }
        return map;
    }

    @Override
    public Long countRatings() {
        return ratingMapper.selectCount(null);
    }

    @Override
    public boolean hasRated(Long userId, Long itemId) {
        return ratingMapper.selectByUserAndItem(userId, itemId) != null;
    }

    @Override
    public List<Map<String, Object>> getScoreDistribution() {
        // 仅统计系统注册用户的评分分布，按数量降序排列
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT r.score AS name, COUNT(*) AS value FROM rating r " +
            "INNER JOIN user u ON r.user_id = u.id " +
            "GROUP BY r.score ORDER BY r.score ASC");
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            int score = Integer.valueOf(row.get("name").toString());
            item.put("name", score + "分");
            item.put("value", (Long) row.get("value"));
            result.add(item);
        }
        return result;
    }

    @Override
    public Double getAvgRating() {
        Double avg = jdbcTemplate.queryForObject(
            "SELECT ROUND(AVG(r.score*1.0), 1) FROM rating r INNER JOIN user u ON r.user_id = u.id", Double.class);
        return avg != null ? avg : 0.0;
    }

    @Override
    public Long countRegisteredUserRatings() {
        return ratingMapper.countRegisteredUserRatings();
    }
}
