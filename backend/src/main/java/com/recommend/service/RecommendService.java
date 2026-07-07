package com.recommend.service;

import com.recommend.model.vo.ItemVO;

import java.util.List;
import java.util.Map;

/**
 * 推荐服务接口（核心调度层）
 *
 * 通俗理解：这是推荐系统的"总指挥"，
 * 协调多个召回算法 → 混合排序 → 重排序 → 返回最终结果
 */
public interface RecommendService {

    /**
     * 为用户获取个性化推荐
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐物品列表（含推荐理由和分数）
     */
    List<ItemVO> getRecommendations(Long userId, int limit);

    /**
     * 获取相似物品
     * @param itemId 物品ID
     * @param limit 数量
     */
    List<ItemVO> getSimilarItems(Long itemId, int limit);

    /**
     * 训练所有推荐模型（管理员触发）
     * 这是离线训练的核心入口
     * @return 训练状态信息
     */
    Map<String, Object> trainAllModels();

    /**
     * 获取算法评估指标
     * @return 各算法的准确率/召回率/覆盖率等
     */
    Map<String, Object> getEvaluationMetrics();

    /**
     * 获取当前算法配置
     */
    Map<String, Object> getAlgorithmConfig();

    /**
     * 更新算法配置（如修改混合权重）
     */
    boolean updateAlgorithmConfig(Map<String, Object> config);
}
