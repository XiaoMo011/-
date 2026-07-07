package com.recommend.controller.user;

import com.recommend.common.Result;
import com.recommend.mapper.BookReviewMapper;
import com.recommend.mapper.UserBookShelfMapper;
import com.recommend.model.entity.BookReview;
import com.recommend.model.entity.Item;
import com.recommend.model.entity.UserBookShelf;
import com.recommend.model.vo.ItemVO;
import com.recommend.service.ItemService;
import com.recommend.service.RecommendService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.ArrayList;

/**
 * 用户端 - 物品控制器
 */
@RestController
@RequestMapping("/api/item")
public class ItemController {

    @Resource
    private ItemService itemService;
    @Resource
    private RecommendService recommendService;
    @Resource
    private BookReviewMapper reviewMapper;
    @Resource
    private UserBookShelfMapper shelfMapper;

    /** 获取物品详情 */
    @GetMapping("/{id}")
    public Result<ItemVO> detail(@PathVariable Long id) {
        ItemVO vo = itemService.getItemVOById(id);
        if (vo == null) {
            return Result.error("物品不存在");
        }
        return Result.ok(vo);
    }

    /** 获取相似物品 */
    @GetMapping("/{id}/similar")
    public Result<List<ItemVO>> similar(@PathVariable Long id,
                                         @RequestParam(defaultValue = "6") int limit) {
        List<ItemVO> similarItems = recommendService.getSimilarItems(id, limit);
        return Result.ok(similarItems);
    }

    /** 搜索物品 */
    @GetMapping("/search")
    public Result<List<Item>> search(@RequestParam String keyword,
                                      @RequestParam(defaultValue = "20") int limit) {
        List<Item> items = itemService.search(keyword, limit);
        return Result.ok(items);
    }

    /** 热门物品（含翻译后的类别和标签） */
    @GetMapping("/hot")
    public Result<List<ItemVO>> hot(@RequestParam(defaultValue = "10") int limit) {
        List<Item> items = itemService.getHotItems(limit);
        List<ItemVO> vos = new ArrayList<>();
        for (Item item : items) {
            vos.add(itemService.getItemVOById(item.getId()));
        }
        return Result.ok(vos);
    }

    // ===== 评论 =====

    /** 获取物品评论列表 */
    @GetMapping("/{id}/reviews")
    public Result<Map<String, Object>> reviews(@PathVariable Long id) {
        List<BookReview> reviews = reviewMapper.selectByItemId(id);
        List<Map<String, Object>> list = new ArrayList<>();
        for (BookReview r : reviews) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("content", r.getContent());
            m.put("rating", r.getRating());
            m.put("isAnonymous", r.getIsAnonymous() != null && r.getIsAnonymous() == 1);
            if (r.getIsAnonymous() == null || r.getIsAnonymous() == 0) {
                m.put("userId", r.getUserId());
            }
            m.put("createTime", r.getCreateTime() != null ? r.getCreateTime().toString() : null);
            list.add(m);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("count", reviews.size());
        return Result.ok(result);
    }

    /** 提交评论 */
    @PostMapping("/{id}/review")
    public Result<String> addReview(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        BookReview review = new BookReview();
        review.setItemId(id);
        review.setContent((String) body.get("content"));
        Boolean isAnonymous = body.containsKey("isAnonymous") && Boolean.TRUE.equals(body.get("isAnonymous"));
        review.setIsAnonymous(isAnonymous ? 1 : 0);
        // 匿名时不记录用户ID
        if (!isAnonymous && body.containsKey("userId")) {
            review.setUserId(Long.valueOf(body.get("userId").toString()));
        }
        if (body.containsKey("rating") && body.get("rating") != null) {
            review.setRating(Integer.valueOf(body.get("rating").toString()));
        }
        reviewMapper.insert(review);
        return Result.ok("评论成功");
    }

    // ===== 书架（想读/在读） =====

    /** 获取用户对某书的状态 */
    @GetMapping("/{id}/shelf-status")
    public Result<Map<String, Object>> shelfStatus(@PathVariable Long id,
                                                    @RequestParam Long userId) {
        UserBookShelf shelf = shelfMapper.selectByUserAndItem(userId, id);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", shelf != null ? shelf.getStatus() : null);
        return Result.ok(result);
    }

    /** 设置书架状态 */
    @PostMapping("/{id}/shelf")
    public Result<String> setShelf(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        String status = (String) body.get("status"); // want_read / reading

        UserBookShelf existing = shelfMapper.selectByUserAndItem(userId, id);
        if (existing != null) {
            if (status.equals(existing.getStatus())) {
                // 再次点击取消状态
                shelfMapper.deleteById(existing.getId());
                return Result.ok("已取消");
            }
            existing.setStatus(status);
            shelfMapper.updateById(existing);
        } else {
            UserBookShelf shelf = new UserBookShelf();
            shelf.setUserId(userId);
            shelf.setItemId(id);
            shelf.setStatus(status);
            shelfMapper.insert(shelf);
        }
        return Result.ok(status.equals("want_read") ? "已加入想读" : "已加入在读");
    }

    /** 获取用户书架列表 */
    @GetMapping("/shelf/list")
    public Result<List<ItemVO>> shelfList(@RequestParam Long userId,
                                           @RequestParam String status) {
        List<UserBookShelf> shelves = shelfMapper.selectByUserAndStatus(userId, status);
        List<ItemVO> items = new ArrayList<>();
        for (UserBookShelf s : shelves) {
            ItemVO vo = itemService.getItemVOById(s.getItemId());
            if (vo != null) items.add(vo);
        }
        return Result.ok(items);
    }
}
