package com.recommend.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recommend.common.Result;
import com.recommend.mapper.UserMapper;
import com.recommend.model.entity.User;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 管理员端 - 用户管理控制器
 */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Resource
    private UserMapper userMapper;

    /** 分页查询用户列表 */
    @GetMapping
    public Result<Page<User>> list(@RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int size,
                                    @RequestParam(required = false) String keyword) {
        Page<User> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(User::getUsername, keyword);
        }
        wrapper.orderByDesc(User::getCreateTime);
        userMapper.selectPage(pageObj, wrapper);
        // 隐藏密码
        pageObj.getRecords().forEach(u -> u.setPassword(null));
        return Result.ok(pageObj);
    }

    /** 获取单个用户 */
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user != null) user.setPassword(null);
        return Result.ok(user);
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        userMapper.deleteById(id);
        return Result.ok("删除成功");
    }
}
