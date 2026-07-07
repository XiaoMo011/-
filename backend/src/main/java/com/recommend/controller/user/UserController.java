package com.recommend.controller.user;

import com.recommend.common.Result;
import com.recommend.mapper.UserMapper;
import com.recommend.model.dto.LoginDTO;
import com.recommend.model.dto.RegisterDTO;
import com.recommend.model.entity.User;
import com.recommend.model.vo.UserVO;
import com.recommend.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserService userService;
    @Resource
    private UserMapper userMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/register")
    public Result<User> register(@RequestBody RegisterDTO dto) {
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (dto.getPassword() == null || dto.getPassword().length() < 6) {
            return Result.error("密码至少6位");
        }
        User user = userService.register(dto.getUsername(), dto.getPassword(), dto.getEmail());
        if (user == null) {
            return Result.error("用户名已存在");
        }
        user.setPassword(null);
        return Result.ok(user);
    }

    @PostMapping("/login")
    public Result<User> login(@RequestBody LoginDTO dto) {
        User user = userService.login(dto.getUsername(), dto.getPassword());
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        user.setPassword(null);
        return Result.ok(user);
    }

    @GetMapping("/profile")
    public Result<UserVO> profile(@RequestParam Long userId) {
        UserVO profile = userService.getUserProfile(userId);
        if (profile == null) {
            return Result.error("用户不存在");
        }
        return Result.ok(profile);
    }

    /** 修改个人信息（昵称、邮箱、头像） */
    @PutMapping("/profile")
    public Result<User> updateProfile(@RequestParam Long userId, @RequestBody Map<String, String> body) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (body.containsKey("email")) {
            user.setEmail(body.get("email"));
        }
        if (body.containsKey("avatarUrl")) {
            user.setAvatarUrl(body.get("avatarUrl"));
        }
        userMapper.updateById(user);
        user.setPassword(null);
        return Result.ok(user);
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<String> updatePassword(@RequestParam Long userId, @RequestBody Map<String, String> body) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        String oldPwd = body.get("oldPassword");
        String newPwd = body.get("newPassword");
        if (oldPwd == null || newPwd == null || newPwd.length() < 6) {
            return Result.error("新密码至少6位");
        }
        if (!passwordEncoder.matches(oldPwd, user.getPassword())) {
            return Result.error("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPwd));
        userMapper.updateById(user);
        return Result.ok("密码修改成功");
    }

    /** 上传头像（Base64图片） */
    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam Long userId, @RequestBody Map<String, String> body) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        String base64 = body.get("avatar");
        if (base64 == null || base64.isEmpty()) {
            return Result.error("头像数据不能为空");
        }
        // Base64图片直接存储（H2/MySQL TEXT字段均可容纳小图）
        user.setAvatarUrl(base64);
        userMapper.updateById(user);
        Map<String, String> result = new HashMap<>();
        result.put("avatarUrl", base64);
        return Result.ok(result);
    }
}
