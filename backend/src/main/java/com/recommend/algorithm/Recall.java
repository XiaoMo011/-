package com.recommend.algorithm;

import java.util.Map;

/**
 * 召回层接口
 *
 * 通俗理解：从全部物品中"粗筛"出候选物品。
 * 输入：用户ID、评分矩阵
 * 输出：候选物品ID → 预测分数
 */
public interface Recall {

    /**
     * 为指定用户召回候选物品
     * @param userId 目标用户ID
     * @param ratingMatrix 用户-物品评分矩阵
     * @param topN 返回数量
     * @return Map<物品ID, 预测分数>
     */
    Map<Long, Double> recall(Long userId, Map<Long, Map<Long, Double>> ratingMatrix, int topN);

    /** 算法名称 */
    String getName();
}
