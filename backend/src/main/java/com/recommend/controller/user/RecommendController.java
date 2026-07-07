package com.recommend.controller.user;

import com.recommend.common.Result;
import com.recommend.model.dto.RatingDTO;
import com.recommend.model.entity.Rating;
import com.recommend.model.entity.UserBehavior;
import com.recommend.model.vo.ItemVO;
import com.recommend.service.RatingService;
import com.recommend.service.RecommendService;
import com.recommend.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户端 - 推荐与评分控制器
 */
@RestController
@RequestMapping("/api")
public class RecommendController {

    @Resource
    private RecommendService recommendService;
    @Resource
    private RatingService ratingService;
    @Resource
    private UserService userService;

    /** 获取个性化推荐列表（核心接口） */
    @GetMapping("/recommend/feed")
    public Result<List<ItemVO>> recommendFeed(@RequestParam Long userId,
                                               @RequestParam(defaultValue = "10") int limit) {
        List<ItemVO> recommendations = recommendService.getRecommendations(userId, limit);
        return Result.ok(recommendations);
    }

    /** 提交评分 */
    @PostMapping("/rating")
    public Result<Rating> rate(@RequestParam Long userId, @RequestBody RatingDTO dto) {
        if (dto.getScore() < 1 || dto.getScore() > 5) {
            return Result.error("评分必须在1-5之间");
        }
        Rating rating = ratingService.rate(userId, dto.getItemId(), dto.getScore());
        // 评分后实时更新用户画像
        userService.updateUserProfile(userId);
        return Result.ok(rating);
    }

    /** 我的评分历史 */
    @GetMapping("/rating/my")
    public Result<List<Rating>> myRatings(@RequestParam Long userId) {
        List<Rating> ratings = ratingService.getUserRatings(userId);
        return Result.ok(ratings);
    }

    /** 检查是否已评分 */
    @GetMapping("/rating/check")
    public Result<Boolean> checkRated(@RequestParam Long userId, @RequestParam Long itemId) {
        return Result.ok(ratingService.hasRated(userId, itemId));
    }
}
