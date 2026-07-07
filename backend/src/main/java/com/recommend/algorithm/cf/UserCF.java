package com.recommend.algorithm.cf;

import com.recommend.algorithm.Recall;
import com.recommend.common.MathUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 基于用户的协同过滤 (User-CF)
 *
 * 通俗理解："跟你口味相似的人也喜欢这个"
 *
 * 算法步骤：
 * 1. 计算用户之间的相似度（余弦相似度/皮尔逊系数）
 * 2. 找到与目标用户最相似的K个用户
 * 3. 聚合这些相似用户喜欢的物品（排除目标用户已评分的）
 * 4. 预测目标用户对每个候选物品的评分
 * 5. 按预测评分降序返回Top-N
 */
public class UserCF implements Recall {

    /** 相似用户数量 */
    private static final int K_NEIGHBORS = 20;

    @Override
    public String getName() {
        return "UserCF";
    }

    @Override
    public Map<Long, Double> recall(Long userId, Map<Long, Map<Long, Double>> ratingMatrix, int topN) {
        // 1. 目标用户的评分数据
        Map<Long, Double> targetUserRatings = ratingMatrix.get(userId);
        if (targetUserRatings == null || targetUserRatings.isEmpty()) {
            return Collections.emptyMap();  // 冷启动：新用户没有评分数据
        }

        // 2. 计算目标用户与所有其他用户的相似度
        Map<Long, Double> userSimilarities = new HashMap<>();
        for (Long otherUserId : ratingMatrix.keySet()) {
            if (otherUserId.equals(userId)) continue;
            double sim = MathUtils.pearsonCorrelation(targetUserRatings, ratingMatrix.get(otherUserId));
            if (sim > 0) {  // 只保留正相关的用户
                userSimilarities.put(otherUserId, sim);
            }
        }

        // 3. 取Top-K个最相似用户
        Map<Long, Double> topKSimilar = MathUtils.topN(userSimilarities, K_NEIGHBORS);
        if (topKSimilar.isEmpty()) return Collections.emptyMap();

        // 4. 聚合相似用户的评分，预测目标用户对未评分物品的分数
        // 预测公式：pred(u,i) = Σ(sim(u,v) × rating(v,i)) / Σ|sim(u,v)|
        Map<Long, Double> predictions = new HashMap<>();
        Map<Long, Double> simSum = new HashMap<>();  // 每个物品的相似度绝对值之和

        for (Map.Entry<Long, Double> entry : topKSimilar.entrySet()) {
            Long similarUser = entry.getKey();
            Double similarity = entry.getValue();
            Map<Long, Double> similarRatings = ratingMatrix.get(similarUser);

            for (Map.Entry<Long, Double> ratingEntry : similarRatings.entrySet()) {
                Long itemId = ratingEntry.getKey();
                // 跳过目标用户已经评分过的物品
                if (targetUserRatings.containsKey(itemId)) continue;

                double weightedScore = similarity * ratingEntry.getValue();
                predictions.merge(itemId, weightedScore, Double::sum);
                simSum.merge(itemId, Math.abs(similarity), Double::sum);
            }
        }

        // 5. 归一化：除以相似度绝对值之和
        Map<Long, Double> finalScores = new HashMap<>();
        for (Map.Entry<Long, Double> entry : predictions.entrySet()) {
            Long itemId = entry.getKey();
            Double sum = simSum.get(itemId);
            if (sum != null && sum > 0) {
                finalScores.put(itemId, entry.getValue() / sum);
            }
        }

        // 6. 返回Top-N
        return MathUtils.topN(finalScores, topN);
    }
}
