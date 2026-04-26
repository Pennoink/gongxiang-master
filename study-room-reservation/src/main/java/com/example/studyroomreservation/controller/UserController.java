package com.example.studyroomreservation.controller;

import com.example.studyroomreservation.config.JwtUtil;
import com.example.studyroomreservation.model.User;
import com.example.studyroomreservation.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器
 * 处理用户相关的HTTP请求
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 添加用户
     * @param user 用户信息
     * @return 保存的用户信息
     */
    @PostMapping
    public User addUser(@RequestBody User user) {
        return userService.saveUser(user);
    }

    /**
     * 根据ID获取用户
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public User getUserById(@PathVariable int id) {
        return userService.findById(id);
    }

    /**
     * 获取所有用户
     * @return 用户列表
     */
    @GetMapping("/list")
    public Map<String, Object> getAllUsers() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", userService.findAll());
        return response;
    }

    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 更新后的用户信息
     */
    @PutMapping
    public User updateUser(@RequestBody User user) {
        return userService.saveUser(user);
    }

    /**
     * 删除用户
     * @param id 用户ID
     */
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable int id) {
        userService.deleteById(id);
    }

    /**
     * 用户注册
     * @param user 用户信息
     * @return 注册的用户信息
     */
    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return userService.saveUser(user);
    }

    /**
     * 用户登录
     * @param user 登录信息
     * @return 登录结果，包含token和用户信息
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        User existingUser = userService.findByUsername(user.getUsername());
        if (existingUser != null && existingUser.getPassword().equals(user.getPassword())) {
            String token = jwtUtil.generateToken(existingUser.getUsername(), existingUser.getId());
            response.put("code", 200);
            response.put("msg", "登录成功");
            response.put("token", token);
            response.put("userId", existingUser.getId());
            response.put("username", existingUser.getUsername());
            response.put("role", existingUser.getRole());
        } else {
            response.put("code", 500);
            response.put("msg", "用户名或密码错误");
        }
        return response;
    }

    /**
     * 获取用户信息
     * @param token JWT token
     * @return 用户信息
     */
    @GetMapping("/getInfo")
    public Map<String, Object> getInfo(@RequestHeader("Authorization") String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 从token中提取用户名
            String username = jwtUtil.extractUsername(token.replace("Bearer ", ""));
            User user = userService.findByUsername(username);
            if (user != null) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("userId", user.getId());
                userInfo.put("userName", user.getUsername());
                userInfo.put("nickName", user.getUsername());
                userInfo.put("avatar", "");
                
                response.put("code", 200);
                response.put("msg", "获取成功");
                response.put("user", userInfo);
                response.put("roles", user.getRole().equals("admin") ? new String[]{"admin"} : new String[]{"student"});
                response.put("permissions", new String[]{});
                response.put("pwdChrtype", 0);
                response.put("isDefaultModifyPwd", false);
                response.put("isPasswordExpired", false);
            } else {
                response.put("code", 500);
                response.put("msg", "用户不存在");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "无效的token");
        }
        return response;
    }

    /**
     * 用户登出
     * @return 登出结果
     */
    @PostMapping("/logout")
    public Map<String, Object> logout() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        return response;
    }

    /**
     * 获取路由信息
     * @return 路由信息
     */
    @GetMapping("/getRouters")
    public Map<String, Object> getRouters() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", new ArrayList<>());
        return response;
    }
}
