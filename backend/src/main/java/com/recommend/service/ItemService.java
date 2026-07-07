package com.recommend.service;

import com.recommend.model.entity.Item;
import com.recommend.model.vo.ItemVO;

import java.util.List;
import java.util.Map;

/**
 * 物品服务接口
 */
public interface ItemService {

    /** 根据ID获取物品详情 */
    Item getById(Long id);

    /** 根据ID获取物品详情（含VO转换） */
    ItemVO getItemVOById(Long id);

    /** 热门物品 */
    List<Item> getHotItems(int limit);

    /** 根据类别查询 */
    List<Item> getByCategory(String category, int limit);

    /** 搜索物品 */
    List<Item> search(String keyword, int limit);

    /** 获取所有物品 */
    List<Item> listAll();

    /** 统计物品总数 */
    Long countItems();

    /** 管理员：新增物品 */
    boolean addItem(Item item);

    /** 管理员：更新物品 */
    boolean updateItem(Item item);

    /** 管理员：删除物品 */
    boolean deleteItem(Long id);

    /** 获取各类别物品数量分布（饼图用） */
    List<Map<String, Object>> getCategoryDistribution();

    /** 获取阅读状态统计（想读/在读，独立于类别饼图） */
    Map<String, Long> getReadingStatusCounts();
}
