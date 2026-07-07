package com.recommend.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recommend.common.Result;
import com.recommend.model.entity.Item;
import com.recommend.service.ItemService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 管理员端 - 物品管理控制器
 */
@RestController
@RequestMapping("/api/admin/items")
public class AdminItemController {

    @Resource
    private ItemService itemService;

    /** 分页查询物品列表 */
    @GetMapping
    public Result<Page<Item>> list(@RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int size,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) String category) {
        // 这里简化处理，实际项目中可以封装到Service
        return Result.ok(new Page<>(page, size));  // 占位
    }

    /** 新增物品 */
    @PostMapping
    public Result<String> add(@RequestBody Item item) {
        itemService.addItem(item);
        return Result.ok("添加成功");
    }

    /** 更新物品 */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Item item) {
        item.setId(id);
        itemService.updateItem(item);
        return Result.ok("更新成功");
    }

    /** 删除物品 */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        itemService.deleteItem(id);
        return Result.ok("删除成功");
    }
}
