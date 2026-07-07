package com.recommend.algorithm.evaluate;

import java.util.*;

/**
 * 离线评估模块
 *
 * 通俗理解：就像考试一样，我们把一部分已知评分"藏起来"当标准答案，
 * 让推荐算法去预测，然后对比预测结果和标准答案，算出分数。
 *
 * 四个核心指标：
 * - 准确率(Precision)：推荐的物品里，用户真喜欢的占多少？
 * - 召回率(Recall)：用户喜欢的物品里，被推荐出来的占多少？
 * - 覆盖率(Coverage)：推荐的物品覆盖了多少不同的物品？
 * - 多样性(Diversity)：推荐列表里的物品彼此之间够不够多样化？
 */
public class Evaluator {

    /**
     * 将评分数据按比例分成训练集和测试集
     *
     * @param ratingMatrix 完整的用户-物品评分矩阵
     * @param testRatio 测试集比例（如0.2表示20%用于测试）
     * @return [训练集, 测试集]
     */
    public static List<Map<Long, Map<Long, Double>>> splitTrainTest(
            Map<Long, Map<Long, Double>> ratingMatrix, double testRatio) {

        Map<Long, Map<Long, Double>> trainSet = new HashMap<>();
        Map<Long, Map<Long, Double>> testSet = new HashMap<>();

        for (Map.Entry<Long, Map<Long, Double>> userEntry : ratingMatrix.entrySet()) {
            Long userId = userEntry.getKey();
            Map<Long, Double> ratings = userEntry.getValue();

            // 至少需要5条评分才能分出测试集
            if (ratings.size() < 5) {
                trainSet.put(userId, new HashMap<>(ratings));
                continue;
            }

            // 随机选择testRatio比例的评分放入测试集
            List<Map.Entry<Long, Double>> ratingList = new ArrayList<>(ratings.entrySet());
            Collections.shuffle(ratingList);

            int testCount = (int) Math.ceil(ratingList.size() * testRatio);
            Map<Long, Double> userTrain = new HashMap<>();
            Map<Long, Double> userTest = new HashMap<>();

            for (int i = 0; i < ratingList.size(); i++) {
                Map.Entry<Long, Double> entry = ratingList.get(i);
                if (i < testCount) {
                    userTest.put(entry.getKey(), entry.getValue());
                } else {
                    userTrain.put(entry.getKey(), entry.getValue());
                }
            }

            trainSet.put(userId, userTrain);
            if (!userTest.isEmpty()) {
                testSet.put(userId, userTest);
            }
        }

        return Arrays.asList(trainSet, testSet);
    }

    /**
     * 计算准确率 Precision@N
     *
     * 公式：Precision@N = (推荐列表中用户喜欢的物品数) / N
     *
     * "喜欢"的定义：测试集中评分 >= 阈值（默认3.5表示"比较喜欢"）
     */
    public static double precision(Map<Long, Map<Long, Double>> testSet,
                                    Map<Long, Map<Long, Double>> recommendations,
                                    int n, double threshold) {
        double totalPrecision = 0.0;
        int userCount = 0;

        for (Map.Entry<Long, Map<Long, Double>> entry : recommendations.entrySet()) {
            Long userId = entry.getKey();
            Map<Long, Double> testRatings = testSet.get(userId);
            if (testRatings == null || testRatings.isEmpty()) continue;

            Map<Long, Double> recItems = entry.getValue();
            // 取Top-N
            List<Map.Entry<Long, Double>> topN = new ArrayList<>(recItems.entrySet());
            topN.sort(Map.Entry.<Long, Double>comparingByValue().reversed());
            int actualN = Math.min(n, topN.size());

            int liked = 0;
            for (int i = 0; i < actualN; i++) {
                Long itemId = topN.get(i).getKey();
                Double actualScore = testRatings.get(itemId);
                if (actualScore != null && actualScore >= threshold) {
                    liked++;
                }
            }

            totalPrecision += (double) liked / actualN;
            userCount++;
        }

        return userCount > 0 ? totalPrecision / userCount : 0.0;
    }

    /**
     * 计算召回率 Recall@N
     *
     * 公式：Recall@N = (推荐列表中用户喜欢的物品数) / (测试集中用户喜欢的物品总数)
     */
    public static double recall(Map<Long, Map<Long, Double>> testSet,
                                 Map<Long, Map<Long, Double>> recommendations,
                                 int n, double threshold) {
        double totalRecall = 0.0;
        int userCount = 0;

        for (Map.Entry<Long, Map<Long, Double>> entry : recommendations.entrySet()) {
            Long userId = entry.getKey();
            Map<Long, Double> testRatings = testSet.get(userId);
            if (testRatings == null || testRatings.isEmpty()) continue;

            // 测试集中用户喜欢的物品总数
            long totalLiked = testRatings.values().stream()
                    .filter(s -> s >= threshold).count();
            if (totalLiked == 0) continue;

            // 推荐列表中命中的
            Map<Long, Double> recItems = entry.getValue();
            List<Map.Entry<Long, Double>> topN = new ArrayList<>(recItems.entrySet());
            topN.sort(Map.Entry.<Long, Double>comparingByValue().reversed());
            int actualN = Math.min(n, topN.size());

            int hitCount = 0;
            for (int i = 0; i < actualN; i++) {
                Long itemId = topN.get(i).getKey();
                Double actualScore = testRatings.get(itemId);
                if (actualScore != null && actualScore >= threshold) {
                    hitCount++;
                }
            }

            totalRecall += (double) hitCount / totalLiked;
            userCount++;
        }

        return userCount > 0 ? totalRecall / userCount : 0.0;
    }

    /**
     * 计算覆盖率 Coverage
     *
     * 公式：Coverage = 被推荐过的不同物品数 / 总物品数
     *
     * 如果覆盖率很低，说明算法总是推荐那几样热门物品，"信息茧房"严重
     */
    public static double coverage(Map<Long, Map<Long, Double>> recommendations,
                                   int totalItems) {
        Set<Long> recommendedItems = new HashSet<>();
        for (Map<Long, Double> recItems : recommendations.values()) {
            recommendedItems.addAll(recItems.keySet());
        }
        return totalItems > 0 ? (double) recommendedItems.size() / totalItems : 0.0;
    }

    /**
     * 计算多样性 Diversity
     *
     * 公式：Diversity = 1 - (推荐列表中物品间的平均相似度)
     *
     * 多样性越高，推荐结果越"五花八门"
     * 这里用类别多样性简化计算：推荐列表中不同类别的比例
     */
    public static double diversity(Map<Long, Map<Long, Double>> recommendations,
                                    Map<Long, String> itemCategories) {
        double totalDiversity = 0.0;
        int userCount = 0;

        for (Map<Long, Double> recItems : recommendations.values()) {
            if (recItems.size() < 2) continue;

            // 计算推荐列表中不同类别的比例
            Set<String> categories = new HashSet<>();
            for (Long itemId : recItems.keySet()) {
                String cat = itemCategories.get(itemId);
                if (cat != null) categories.add(cat);
            }

            // 多样性 = 不同类别数 / 推荐物品数（最大为1）
            double div = (double) categories.size() / recItems.size();
            totalDiversity += div;
            userCount++;
        }

        return userCount > 0 ? totalDiversity / userCount : 0.0;
    }

    /**
     * 完整评估报告（同时输出@5和@10指标）
     */
    public static Map<String, Double> evaluate(
            Map<Long, Map<Long, Double>> testSet,
            Map<Long, Map<Long, Double>> recommendations,
            int n, double threshold,
            int totalItems,
            Map<Long, String> itemCategories) {

        Map<String, Double> report = new LinkedHashMap<>();
        // @5 指标（更适合小数据集）
        report.put("precision@5", precision(testSet, recommendations, 5, threshold));
        report.put("recall@5", recall(testSet, recommendations, 5, threshold));
        // @10 指标
        report.put("precision@10", precision(testSet, recommendations, 10, threshold));
        report.put("recall@10", recall(testSet, recommendations, 10, threshold));
        report.put("coverage", coverage(recommendations, totalItems));
        report.put("diversity", diversity(recommendations, itemCategories));

        return report;
    }
}
