package com.example.studyroomreservation.repository;

import com.example.studyroomreservation.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {
    // 你可以根据需要添加自定义查询方法
    User findByUsername(String username);
}