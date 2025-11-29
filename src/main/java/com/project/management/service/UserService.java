package com.project.management.service;

import com.project.management.entity.User;
import com.project.management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 用户服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * 根据用户名查找用户
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * 根据用户ID查找用户
     */
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * 根据用户名和状态查找用户
     */
    public Optional<User> findByUsernameAndStatus(String username, String status) {
        return userRepository.findByUsernameAndStatus(username, status);
    }

    /**
     * 创建用户
     */
    @Transactional
    public User createUser(User user) {
        log.info("创建用户: username={}", user.getUsername());
        return userRepository.save(user);
    }

    /**
     * 更新用户
     */
    @Transactional
    public User updateUser(User user) {
        log.info("更新用户: userId={}", user.getId());
        return userRepository.save(user);
    }

    /**
     * 检查用户名是否存在
     */
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
}
