package com.recommend.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recommend.mapper.UserMapper;
import com.recommend.model.entity.User;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 启动时自动修复密码 + 确保管理员存在
 *
 * init.sql 中的 BCrypt 哈希由外部工具生成，与当前 BCryptPasswordEncoder 不兼容。
 * 此 Runner 在每次启动时检测并修复无效哈希，同时确保 admin 账号存在。
 */
@Component
public class PasswordFixRunner implements CommandLineRunner {

    @Resource
    private UserMapper userMapper;

    private static final String DEFAULT_PASSWORD = "123456";
    // init.sql 中的旧哈希（所有用户共用同一个hash，与当前编码器不兼容）
    private static final String OLD_HASH_PREFIX = "$2a$10$N.zmdr9k7uOCQb376NoUnuT";

    @Override
    public void run(String... args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        int fixed = 0;

        // 1. 修复 init.sql 用户的无效密码
        List<User> users = userMapper.selectList(null);
        for (User user : users) {
            if (user.getPassword() != null && user.getPassword().startsWith(OLD_HASH_PREFIX)) {
                user.setPassword(encoder.encode(DEFAULT_PASSWORD));
                userMapper.updateById(user);
                fixed++;
            }
        }

        // 2. 确保 admin 账号存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, "admin");
        User admin = userMapper.selectOne(wrapper);
        if (admin == null) {
            admin = new User();
            admin.setUsername("admin");
            admin.setPassword(encoder.encode(DEFAULT_PASSWORD));
            admin.setEmail("admin@recommend.com");
            userMapper.insert(admin);
            System.out.println("  [Init] 管理员账号已创建 (admin / " + DEFAULT_PASSWORD + ")");
        }

        if (fixed > 0) {
            System.out.println("  [Init] 已修复 " + fixed + " 个用户密码 → " + DEFAULT_PASSWORD);
        }
    }
}
