package com.recommend.algorithm.cf;

import com.recommend.algorithm.Recall;
import com.recommend.common.MathUtils;

import java.util.*;

/**
 * 基于物品的协同过滤 (Item-CF)
 *
 * 通俗理解："喜欢这个的人也喜欢那个"
 *
 * 算法步骤：
 * 1. 构建物品-用户评分矩阵（用户-物品矩阵的转置）
 * 2. 计算物品之间的相似度
 * 3. 找到用户已评分物品的相似物品
 * 4. 按相似度加权聚合，预测评分
 * 5. 按预测评分降序返回Top-N
 */
public class ItemCF implements Recall {

    @Override
    public String getName() {
        return "ItemCF";
    }

    @Override
    public Map<Long, Double> recall(Long userId, Map<Long, Map<Long, Double>> ratingMatrix, int topN) {
        Map<Long, Double> targetUserRatings = ratingMatrix.get(userId);
        if (targetUserRatings == null || targetUserRatings.isEmpty()) {
            return Collections.emptyMap();
        }

        // 1. 构建物品-用户评分矩阵（转置）
        Map<Long, Map<Long, Double>> itemUserMatrix = buildItemUserMatrix(ratingMatrix);

        // 2. 计算物品相似度矩阵（缓存，避免重复计算）
        Map<Long, Map<Long, Double>> itemSimilarities = new HashMap<>();

        // 3. 对用户已评分的每个物品，找到相似物品并聚合
        Map<Long, Double> predictions = new HashMap<>();
        Map<Long, Double> simSum = new HashMap<>();

        for (Map.Entry<Long, Double> userRating : targetUserRatings.entrySet()) {
            Long ratedItemId = userRating.getKey();
            Double rating = userRating.getValue();

            // 获取该物品的相似物品
            Map<Long, Double> similarItems = getSimilarItems(
                    ratedItemId, itemUserMatrix, itemSimilarities);

            for (Map.Entry<Long, Double> simEntry : similarItems.entrySet()) {
                Long similarItemId = simEntry.getKey();
                Double similarity = simEntry.getValue();

                // 跳过用户已经评分过的物品
                if (targetUserRatings.containsKey(similarItemId)) continue;

                double weightedScore = similarity * rating;
                predictions.merge(similarItemId, weightedScore, Double::sum);
                simSum.merge(similarItemId, Math.abs(similarity), Double::sum);
            }
        }

        // 4. 归一化
        Map<Long, Double> finalScores = new HashMap<>();
        for (Map.Entry<Long, Double> entry : predictions.entrySet()) {
            Long itemId = entry.getKey();
            Double sum = simSum.get(itemId);
            if (sum != null && sum > 0) {
                finalScores.put(itemId, entry.getValue() / sum);
            }
        }

        return MathUtils.topN(finalScores, topN);
    }

    /** 构建物品-用户评分矩阵 */
    private Map<Long, Map<Long, Double>> buildItemUserMatrix(
            Map<Long, Map<Long, Double>> ratingMatrix) {
        Map<Long, Map<Long, Double>> itemUserMatrix = new HashMap<>();
        for (Map.Entry<Long, Map<Long, Double>> userEntry : ratingMatrix.entrySet()) {
            Long userId = userEntry.getKey();
            for (Map.Entry<Long, Double> itemEntry : userEntry.getValue().entrySet()) {
                Long itemId = itemEntry.getKey();
                itemUserMatrix.computeIfAbsent(itemId, k -> new HashMap<>())
                              .put(userId, itemEntry.getValue());
            }
        }
        return itemUserMatrix;
    }

    /** 获取某物品的相似物品（带缓存） */
    private Map<Long, Double> getSimilarItems(Long itemId,
            Map<Long, Map<Long, Double>> itemUserMatrix,
            Map<Long, Map<Long, Double>> cache) {
        // 先查缓存
        if (cache.containsKey(itemId)) {
            return cache.get(itemId);
        }

        Map<Long, Double> similarities = new HashMap<>();
        Map<Long, Double> itemVector = itemUserMatrix.get(itemId);
        if (itemVector == null || itemVector.isEmpty()) {
            cache.put(itemId, similarities);
            return similarities;
        }

        // 计算与所有其他物品的相似度
        for (Map.Entry<Long, Map<Long, Double>> entry : itemUserMatrix.entrySet()) {
            Long otherItemId = entry.getKey();
            if (otherItemId.equals(itemId)) continue;
            double sim = MathUtils.cosineSimilarity(itemVector, entry.getValue());
            if (sim > 0) {
                similarities.put(otherItemId, sim);
            }
        }

        // 只保留Top-50个最相似的
        Map<Long, Double> topSimilar = MathUtils.topN(similarities, 50);
        cache.put(itemId, topSimilar);
        return topSimilar;
    }
}
