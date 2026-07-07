package com.recommend.controller.admin;

import com.recommend.common.Result;
import com.recommend.service.RatingService;
import com.recommend.service.RecommendService;
import com.recommend.service.UserService;
import com.recommend.service.ItemService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

/**
 * 管理员端 - 推荐算法管理控制器
 * 这是管理员后台最核心的页面：触发训练、查看评估、调整参数
 */
@RestController
@RequestMapping("/api/admin/algorithm")
public class AdminAlgorithmController {

    @Resource
    private RecommendService recommendService;
    @Resource
    private UserService userService;
    @Resource
    private ItemService itemService;
    @Resource
    private RatingService ratingService;

    /** 仪表盘数据（含图表统计） */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userCount", userService.countUsers());
        data.put("itemCount", itemService.countItems());
        data.put("ratingCount", ratingService.countRegisteredUserRatings());
        data.put("avgRating", ratingService.getAvgRating());
        // 阅读状态统计（独立于类别）
        data.put("readingStatus", itemService.getReadingStatusCounts());
        // 类别分布（饼图用，排除阅读状态）
        data.put("categoryDistribution", itemService.getCategoryDistribution());
        // 评分分布（柱状图用）
        data.put("scoreDistribution", ratingService.getScoreDistribution());
        return Result.ok(data);
    }

    /** 触发模型训练 */
    @PostMapping("/train")
    public Result<Map<String, Object>> train() {
        Map<String, Object> result = recommendService.trainAllModels();
        return Result.ok(result);
    }

    /** 获取评估指标 */
    @GetMapping("/evaluate")
    public Result<Map<String, Object>> evaluate() {
        return Result.ok(recommendService.getEvaluationMetrics());
    }

    /** 获取算法配置 */
    @GetMapping("/config")
    public Result<Map<String, Object>> getConfig() {
        return Result.ok(recommendService.getAlgorithmConfig());
    }

    /** 更新算法配置 */
    @PutMapping("/config")
    public Result<String> updateConfig(@RequestBody Map<String, Object> config) {
        boolean success = recommendService.updateAlgorithmConfig(config);
        return success ? Result.ok("配置更新成功") : Result.error("配置更新失败");
    }
}
