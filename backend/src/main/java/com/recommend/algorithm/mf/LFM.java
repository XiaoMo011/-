package com.recommend.algorithm.mf;

import com.recommend.algorithm.Recall;
import com.recommend.common.MathUtils;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 隐语义模型 (Latent Factor Model / LFM)
 * 使用梯度下降法做矩阵分解，类似SVD思想
 *
 * 通俗理解：
 * 假设每个用户和每个物品都可以用K个"隐藏特征"来描述。
 * 比如K=3时：
 *   用户张三 = [爱科幻:0.9, 爱文学:0.1, 爱技术:0.7]
 *   物品《三体》 = [科幻程度:0.95, 文学程度:0.3, 技术程度:0.5]
 *   预测张三对《三体》的评分 = 0.9×0.95 + 0.1×0.3 + 0.7×0.5 = 1.235
 *
 * 我们的任务就是通过已知评分数据"反推"出这些隐藏特征。
 * 方法：随机初始化 → 计算误差 → 梯度下降调整 → 反复迭代
 *
 * 关键参数：
 * - K (factors): 隐藏特征数量，越大越精细但越慢（默认50）
 * - lr: 学习率，每次调整的步长（默认0.01）
 * - lambda: 正则化系数，防止过拟合（默认0.01）
 * - epochs: 迭代次数（默认100）
 */
public class LFM implements Recall {

    /** 隐因子数量 */
    private final int factors;
    /** 学习率 */
    private final double lr;
    /** 正则化系数 */
    private final double lambda;
    /** 迭代次数 */
    private final int epochs;

    /** 用户矩阵 P[userId][factor] */
    private Map<Long, double[]> userMatrix = new HashMap<>();
    /** 物品矩阵 Q[itemId][factor] */
    private Map<Long, double[]> itemMatrix = new HashMap<>();
    /** 是否已训练 */
    private boolean trained = false;

    /** 全局平均分（用于处理冷启动） */
    private double globalMean = 3.0;

    public LFM() {
        this(50, 0.01, 0.01, 100);
    }

    public LFM(int factors, double lr, double lambda, int epochs) {
        this.factors = factors;
        this.lr = lr;
        this.lambda = lambda;
        this.epochs = epochs;
    }

    @Override
    public String getName() {
        return "LFM";
    }

    /**
     * 训练模型
     *
     * @param ratingMatrix 用户-物品评分矩阵
     * @return 每轮迭代的损失值（用于观察收敛情况）
     */
    public List<Double> train(Map<Long, Map<Long, Double>> ratingMatrix) {
        List<Double> losses = new ArrayList<>();

        // 1. 收集所有已知评分（训练样本）
        List<RatingSample> samples = new ArrayList<>();
        Set<Long> allUserIds = new HashSet<>(ratingMatrix.keySet());
        Set<Long> allItemIds = new HashSet<>();

        double sum = 0;
        int count = 0;
        for (Map.Entry<Long, Map<Long, Double>> userEntry : ratingMatrix.entrySet()) {
            Long uid = userEntry.getKey();
            for (Map.Entry<Long, Double> itemEntry : userEntry.getValue().entrySet()) {
                Long iid = itemEntry.getKey();
                double score = itemEntry.getValue();
                samples.add(new RatingSample(uid, iid, score));
                allItemIds.add(iid);
                sum += score;
                count++;
            }
        }
        globalMean = count > 0 ? sum / count : 3.0;

        // 2. 随机初始化用户矩阵P和物品矩阵Q
        ThreadLocalRandom rand = ThreadLocalRandom.current();
        double initStd = 0.1;  // 初始值标准差，小值有利于稳定训练

        for (Long uid : allUserIds) {
            double[] vector = new double[factors];
            for (int k = 0; k < factors; k++) {
                vector[k] = rand.nextGaussian() * initStd;
            }
            userMatrix.put(uid, vector);
        }
        for (Long iid : allItemIds) {
            double[] vector = new double[factors];
            for (int k = 0; k < factors; k++) {
                vector[k] = rand.nextGaussian() * initStd;
            }
            itemMatrix.put(iid, vector);
        }

        // 3. 梯度下降迭代训练
        for (int epoch = 0; epoch < epochs; epoch++) {
            double totalLoss = 0.0;
            // 随机打乱样本顺序（提升训练效果）
            Collections.shuffle(samples, rand);

            for (RatingSample sample : samples) {
                double[] pu = userMatrix.get(sample.userId);
                double[] qi = itemMatrix.get(sample.itemId);
                if (pu == null || qi == null) continue;

                // 预测评分 = P[u] · Q[i]（向量点积）
                double prediction = dotProduct(pu, qi);

                // 计算误差
                double error = sample.score - prediction;
                totalLoss += error * error;

                // 梯度下降：同时更新P和Q
                // P[u][k] += lr × (error × Q[i][k] - lambda × P[u][k])
                // Q[i][k] += lr × (error × P[u][k] - lambda × Q[i][k])
                for (int k = 0; k < factors; k++) {
                    double puk = pu[k];
                    double qik = qi[k];

                    pu[k] += lr * (error * qik - lambda * puk);
                    qi[k] += lr * (error * puk - lambda * qik);
                }
            }

            // 计算RMSE（均方根误差）作为损失指标
            double rmse = Math.sqrt(totalLoss / samples.size());
            losses.add(rmse);

            // 如果损失下降很慢，提前结束
            if (epoch > 10 && losses.size() >= 2) {
                double prevLoss = losses.get(losses.size() - 2);
                if (Math.abs(prevLoss - rmse) < 0.0001) {
                    System.out.printf("[LFM] 收敛于 epoch %d, RMSE=%.4f%n", epoch, rmse);
                    break;
                }
            }
        }

        trained = true;
        return losses;
    }

    @Override
    public Map<Long, Double> recall(Long userId, Map<Long, Map<Long, Double>> ratingMatrix, int topN) {
        if (!trained) {
            // 如果还没训练，先训练
            train(ratingMatrix);
        }

        Map<Long, Double> userRatings = ratingMatrix.get(userId);
        if (userRatings == null) userRatings = new HashMap<>();

        double[] pu = userMatrix.get(userId);
        if (pu == null) {
            // 冷启动：新用户，返回热门物品
            return Collections.emptyMap();
        }

        // 预测所有物品的评分
        Map<Long, Double> predictions = new HashMap<>();
        for (Map.Entry<Long, double[]> entry : itemMatrix.entrySet()) {
            Long itemId = entry.getKey();
            if (userRatings.containsKey(itemId)) continue;  // 跳过已评分

            double[] qi = entry.getValue();
            double predScore = dotProduct(pu, qi);
            // 将预测值裁剪到合理范围
            predScore = Math.max(1.0, Math.min(5.0, predScore));
            predictions.put(itemId, predScore);
        }

        return MathUtils.topN(predictions, topN);
    }

    /** 向量点积 */
    private double dotProduct(double[] a, double[] b) {
        double result = 0.0;
        for (int i = 0; i < factors; i++) {
            result += a[i] * b[i];
        }
        return result;
    }

    /** 预测单个用户对单个物品的评分 */
    public double predict(Long userId, Long itemId) {
        double[] pu = userMatrix.get(userId);
        double[] qi = itemMatrix.get(itemId);
        if (pu == null || qi == null) return globalMean;
        return Math.max(1.0, Math.min(5.0, dotProduct(pu, qi)));
    }

    /** 获取用户隐向量（供分析和调试） */
    public double[] getUserVector(Long userId) {
        return userMatrix.get(userId);
    }

    /** 训练状态 */
    public boolean isTrained() { return trained; }

    /** 内部类：训练样本 */
    private static class RatingSample {
        final Long userId;
        final Long itemId;
        final double score;

        RatingSample(Long userId, Long itemId, double score) {
            this.userId = userId;
            this.itemId = itemId;
            this.score = score;
        }
    }
}
