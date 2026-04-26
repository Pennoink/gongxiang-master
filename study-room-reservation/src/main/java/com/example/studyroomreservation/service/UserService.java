package com.example.studyroomreservation.service;

import com.example.studyroomreservation.model.User;
import com.example.studyroomreservation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户服务
 * 处理用户相关的业务逻辑
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    /**
     * 保存用户
     * @param user 用户信息
     * @return 保存的用户信息
     */
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    /**
     * 根据用户名查找用户
     * @param username 用户名
     * @return 用户信息
     */
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * 获取所有用户
     * @return 用户列表
     */
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /**
     * 根据ID查找用户
     * @param id 用户ID
     * @return 用户信息
     */
    public User findById(int id) {
        return userRepository.findById(id).orElse(null);
    }

    /**
     * 根据ID删除用户
     * @param id 用户ID
     */
    public void deleteById(int id) {
        userRepository.deleteById(id);
    }
}