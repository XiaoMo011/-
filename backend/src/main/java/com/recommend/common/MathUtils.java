package com.recommend.common;

import java.util.*;

/**
 * 数学工具类
 * 提供推荐算法中常用的数学计算
 *
 * 通俗理解：这些是推荐系统的"算数工具箱"，
 * 所有推荐算法都要用到这些基础计算。
 */
public class MathUtils {

    /**
     * 计算两个向量的余弦相似度
     *
     * 通俗解释：余弦相似度衡量两个向量"方向"有多接近。
     * 值在[-1, 1]之间，1=完全相同，0=无关，-1=完全相反。
     *
     * 例如：用户A给[科幻书5分, 文学书1分]，用户B给[科幻书4分, 文学书2分]
     * 这两个向量方向接近 → 余弦相似度高 → A和B口味相似
     */
    public static double cosineSimilarity(double[] a, double[] b) {
        if (a == null || b == null || a.length != b.length || a.length == 0) {
            return 0.0;
        }
        double dotProduct = 0.0;  // 点积（向量内积）
        double normA = 0.0;       // A的模长
        double normB = 0.0;       // B的模长
        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0 || normB == 0) return 0.0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /**
     * 计算两个Map向量的余弦相似度
     * 适用于稀疏向量（大部分维度为0），只存非零维度
     *
     * Map<物品ID, 评分> → 相似度
     */
    public static double cosineSimilarity(Map<Long, Double> mapA, Map<Long, Double> mapB) {
        if (mapA == null || mapB == null || mapA.isEmpty() || mapB.isEmpty()) {
            return 0.0;
        }
        // 只计算两个Map共有的key
        Set<Long> commonKeys = new HashSet<>(mapA.keySet());
        commonKeys.retainAll(mapB.keySet());
        if (commonKeys.isEmpty()) return 0.0;

        double dotProduct = 0.0;
        for (Long key : commonKeys) {
            dotProduct += mapA.get(key) * mapB.get(key);
        }

        double normA = 0.0;
        for (double v : mapA.values()) normA += v * v;

        double normB = 0.0;
        for (double v : mapB.values()) normB += v * v;

        if (normA == 0 || normB == 0) return 0.0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /**
     * 皮尔逊相关系数
     * 比余弦相似度更准确，因为它考虑了评分偏差
     *
     * 通俗解释：有人打分偏严(平均3分)，有人打分偏松(平均4.5分)
     * 皮尔逊系数会先减去各自的平均分，消除这个偏差。
     */
    public static double pearsonCorrelation(Map<Long, Double> mapA, Map<Long, Double> mapB) {
        Set<Long> commonKeys = new HashSet<>(mapA.keySet());
        commonKeys.retainAll(mapB.keySet());
        if (commonKeys.size() < 3) return 0.0;  // 共同评分的物品太少，不可靠

        // 计算A和B各自的平均分
        double avgA = 0.0, avgB = 0.0;
        for (Long key : commonKeys) {
            avgA += mapA.get(key);
            avgB += mapB.get(key);
        }
        avgA /= commonKeys.size();
        avgB /= commonKeys.size();

        // 计算皮尔逊系数
        double numerator = 0.0;
        double denomA = 0.0, denomB = 0.0;
        for (Long key : commonKeys) {
            double diffA = mapA.get(key) - avgA;
            double diffB = mapB.get(key) - avgB;
            numerator += diffA * diffB;
            denomA += diffA * diffA;
            denomB += diffB * diffB;
        }

        if (denomA == 0 || denomB == 0) return 0.0;
        return numerator / (Math.sqrt(denomA) * Math.sqrt(denomB));
    }

    /**
     * 对Map按value降序排序，取前N个
     */
    public static <K> Map<K, Double> topN(Map<K, Double> map, int n) {
        return map.entrySet().stream()
                .sorted(Map.Entry.<K, Double>comparingByValue().reversed())
                .limit(n)
                .collect(LinkedHashMap::new,
                        (m, e) -> m.put(e.getKey(), e.getValue()),
                        LinkedHashMap::putAll);
    }

    /**
     * 计算平均值
     */
    public static double mean(Collection<Double> values) {
        if (values == null || values.isEmpty()) return 0.0;
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }
}
