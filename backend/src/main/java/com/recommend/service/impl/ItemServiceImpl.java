package com.recommend.service.impl;

import com.recommend.common.CategoryTranslator;
import com.recommend.mapper.ItemMapper;
import com.recommend.mapper.RatingMapper;
import com.recommend.model.entity.Item;
import com.recommend.model.entity.Rating;
import com.recommend.model.vo.ItemVO;
import com.recommend.service.ItemService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ItemServiceImpl implements ItemService {

    @Resource
    private ItemMapper itemMapper;
    @Resource
    private RatingMapper ratingMapper;
    @Resource
    private JdbcTemplate jdbcTemplate;

    @Override
    public Item getById(Long id) {
        return itemMapper.selectById(id);
    }

    @Override
    public ItemVO getItemVOById(Long id) {
        Item item = itemMapper.selectById(id);
        if (item == null) return null;
        return toVO(item);
    }

    @Override
    public List<Item> getHotItems(int limit) {
        return itemMapper.selectHotItems(limit);
    }

    @Override
    public List<Item> getByCategory(String category, int limit) {
        return itemMapper.selectByCategory(category, limit);
    }

    @Override
    public List<Item> search(String keyword, int limit) {
        return itemMapper.search(keyword, limit);
    }

    @Override
    public List<Item> listAll() {
        return itemMapper.selectList(null);
    }

    @Override
    public Long countItems() {
        return itemMapper.selectCount(null);
    }

    @Override
    public boolean addItem(Item item) {
        return itemMapper.insert(item) > 0;
    }

    @Override
    public boolean updateItem(Item item) {
        return itemMapper.updateById(item) > 0;
    }

    @Override
    public boolean deleteItem(Long id) {
        return itemMapper.deleteById(id) > 0;
    }

    @Override
    public List<Map<String, Object>> getCategoryDistribution() {
        // 排除阅读状态类标签(to-read/currently-reading)，只展示真正的图书类别
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT COALESCE(NULLIF(category,''), 'other') AS name, COUNT(*) AS value " +
            "FROM item WHERE category NOT IN ('to-read','currently-reading','favorites') " +
            "GROUP BY category ORDER BY value DESC LIMIT 12");
        List<Map<String, Object>> result = new ArrayList<>();
        String[] colors = {"#667eea","#f093fb","#4facfe","#43e97b","#fa709a","#a18cd1",
                           "#ff9f43","#ee5a24","#0abde3","#10ac84","#5f27cd","#01a3a4"};
        int i = 0;
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            String rawName = String.valueOf(row.get("name"));
            item.put("name", CategoryTranslator.toCN(rawName));
            item.put("value", row.get("value"));
            item.put("itemStyle", java.util.Collections.singletonMap("color", colors[i % colors.length]));
            result.add(item);
            i++;
        }
        return result;
    }

    @Override
    public Map<String, Long> getReadingStatusCounts() {
        // 从 user_book_shelf 表实时统计
        Map<String, Long> status = new LinkedHashMap<>();
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT status, COUNT(*) AS cnt FROM user_book_shelf GROUP BY status");
        status.put("想读", 0L);
        status.put("在读", 0L);
        for (Map<String, Object> row : rows) {
            String s = String.valueOf(row.get("status"));
            if ("want_read".equals(s)) status.put("想读", (Long) row.get("cnt"));
            else if ("reading".equals(s)) status.put("在读", (Long) row.get("cnt"));
        }
        return status;
    }

    /** 查询某物品在系统注册用户中的评分分布（5→1 星） */
    private List<Integer> getItemRatingDistribution(Long itemId) {
        List<Integer> dist = new ArrayList<>();
        for (int score = 5; score >= 1; score--) {
            Integer cnt = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM rating r INNER JOIN user u ON r.user_id = u.id " +
                "WHERE r.item_id = ? AND r.score = ?", Integer.class, itemId, score);
            dist.add(cnt != null ? cnt : 0);
        }
        return dist;
    }

    /** 将实体转换为视图对象 */
    private ItemVO toVO(Item item) {
        ItemVO vo = new ItemVO();
        vo.setId(item.getId());
        vo.setGoodreadsBookId(item.getGoodreadsBookId());
        vo.setTitle(item.getTitle());
        vo.setCategory(CategoryTranslator.toCN(item.getCategory()));
        vo.setTags(CategoryTranslator.tagsCN(item.getTags()));
        vo.setPrice(item.getPrice());
        vo.setCoverUrl(item.getCoverUrl());
        vo.setSmallImageUrl(item.getSmallImageUrl());
        vo.setDescription(item.getDescription());
        vo.setAuthor(item.getAuthor());
        vo.setPublishDate(item.getPublishDate());
        // 从系统内注册用户数据计算评分统计
        Double localAvg = jdbcTemplate.queryForObject(
            "SELECT ROUND(AVG(r.score*1.0), 1) FROM rating r INNER JOIN user u ON r.user_id = u.id WHERE r.item_id = ?",
            Double.class, item.getId());
        Integer localCnt = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM rating r INNER JOIN user u ON r.user_id = u.id WHERE r.item_id = ?",
            Integer.class, item.getId());
        vo.setAvgScore(localAvg != null ? localAvg : 0.0);
        vo.setRatingCount(localCnt != null ? localCnt : 0);
        vo.setWorkRatingsCount(localCnt != null ? localCnt : 0);
        vo.setWorkTextReviewsCount(jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM rating r INNER JOIN user u ON r.user_id = u.id WHERE r.item_id = ?",
            Integer.class, item.getId()));
        vo.setWorkTextReviewsCount(jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM book_review WHERE item_id = ?", Integer.class, item.getId()));
        vo.setBooksCount(item.getBooksCount());
        // 从系统内注册用户评分数据计算分布
        vo.setRatingDistribution(getItemRatingDistribution(item.getId()));
        vo.setBooksCount(item.getBooksCount());
        vo.setIsbn(item.getIsbn());
        vo.setIsbn13(item.getIsbn13());
        vo.setLanguageCode(CategoryTranslator.langCN(item.getLanguageCode()));
        return vo;
    }
}
