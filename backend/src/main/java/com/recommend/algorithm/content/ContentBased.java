package com.recommend.algorithm.content;

import com.recommend.algorithm.Recall;
import com.recommend.common.MathUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 基于内容的推荐 (Content-Based)
 *
 * 通俗理解："你以前喜欢科技书，就给你推荐更多科技书"
 *
 * 与协同过滤的区别：
 * - 协同过滤：依赖"别人的评分"来推荐
 * - 内容推荐：只依赖"物品自身的属性"来推荐
 *
 * 优点：没有冷启动问题（新物品只要有标签就能推）
 * 缺点：只能推同类物品，缺乏多样性
 *
 * 算法步骤：
 * 1. 构建物品标签向量（TF-IDF思想简化版）
 * 2. 构建用户画像向量（根据用户已评分物品的标签加权）
 * 3. 计算用户向量与每个未评分物品向量的余弦相似度
 * 4. 按相似度排序返回Top-N
 */
public class ContentBased implements Recall {

    /** 所有物品的标签信息（需要外部注入） */
    private Map<Long, Map<String, Double>> itemTagVectors = new HashMap<>();

    @Override
    public String getName() {
        return "ContentBased";
    }

    /**
     * 设置物品标签数据
     * @param itemTags Map<物品ID, Map<标签名, 权重>>
     */
    public void setItemTags(Map<Long, Map<String, Double>> itemTags) {
        this.itemTagVectors = itemTags;
    }

    /**
     * 从标签字符串构建向量
     * 例如 "科幻,人工智能,经典" → {"科幻":1.0, "人工智能":1.0, "经典":1.0}
     */
    public static Map<String, Double> parseTags(String tagsStr) {
        if (tagsStr == null || tagsStr.trim().isEmpty()) return Collections.emptyMap();
        Map<String, Double> vector = new HashMap<>();
        for (String tag : tagsStr.split(",")) {
            tag = tag.trim();
            if (!tag.isEmpty()) {
                vector.merge(tag, 1.0, Double::sum);
            }
        }
        return vector;
    }

    @Override
    public Map<Long, Double> recall(Long userId, Map<Long, Map<Long, Double>> ratingMatrix, int topN) {
        Map<Long, Double> userRatings = ratingMatrix.get(userId);
        if (userRatings == null || userRatings.isEmpty() || itemTagVectors.isEmpty()) {
            return Collections.emptyMap();
        }

        // 1. 构建用户画像向量
        // 用户画像 = 所有已评分物品的标签向量 × 评分 的加权和
        Map<String, Double> userProfile = new HashMap<>();
        double totalWeight = 0.0;

        for (Map.Entry<Long, Double> entry : userRatings.entrySet()) {
            Long itemId = entry.getKey();
            Double score = entry.getValue();
            Map<String, Double> itemTags = itemTagVectors.get(itemId);

            if (itemTags == null) continue;

            // 评分越高，对用户画像的贡献越大
            double weight = score / 5.0;  // 归一化到0-1
            for (Map.Entry<String, Double> tagEntry : itemTags.entrySet()) {
                userProfile.merge(tagEntry.getKey(), weight * tagEntry.getValue(), Double::sum);
            }
            totalWeight += weight;
        }

        // 归一化用户画像
        if (totalWeight > 0) {
            for (String tag : userProfile.keySet()) {
                userProfile.put(tag, userProfile.get(tag) / totalWeight);
            }
        }

        // 2. 计算用户画像与每个未评分物品的相似度
        Map<Long, Double> predictions = new HashMap<>();
        for (Map.Entry<Long, Map<String, Double>> itemEntry : itemTagVectors.entrySet()) {
            Long itemId = itemEntry.getKey();
            // 跳过已评分物品
            if (userRatings.containsKey(itemId)) continue;

            Map<String, Double> itemTags = itemEntry.getValue();
            double similarity = computeTagSimilarity(userProfile, itemTags);
            if (similarity > 0) {
                predictions.put(itemId, similarity);
            }
        }

        return MathUtils.topN(predictions, topN);
    }

    /**
     * 计算两个标签向量的余弦相似度
     * 两个Map的key是标签名，value是权重
     */
    private double computeTagSimilarity(Map<String, Double> profile, Map<String, Double> itemTags) {
        // 收集所有标签
        Set<String> allTags = new HashSet<>(profile.keySet());
        allTags.addAll(itemTags.keySet());

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (String tag : allTags) {
            double valA = profile.getOrDefault(tag, 0.0);
            double valB = itemTags.getOrDefault(tag, 0.0);
            dotProduct += valA * valB;
            normA += valA * valA;
            normB += valB * valB;
        }

        if (normA == 0 || normB == 0) return 0.0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
