package com.project.management.mapper;

import com.project.management.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户Mapper测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserMapperTest {

    @Autowired
    private UserMapper userMapper;

    @Test
    void testInsertUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setEmail("test@example.com");
        user.setPhone("13800138000");
        user.setRealName("测试用户");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        int result = userMapper.insert(user);
        assertEquals(1, result);
        assertNotNull(user.getId());
    }

    @Test
    void testSelectById() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        userMapper.insert(user);

        User foundUser = userMapper.selectById(user.getId());
        assertNotNull(foundUser);
        assertEquals("testuser", foundUser.getUsername());
    }

    @Test
    void testSelectByUsername() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        userMapper.insert(user);

        User foundUser = userMapper.selectByUsername("testuser");
        assertNotNull(foundUser);
        assertEquals("testuser", foundUser.getUsername());
    }

    @Test
    void testUpdateUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setEmail("old@example.com");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        userMapper.insert(user);

        user.setEmail("new@example.com");
        user.setPhone("13900139000");
        
        int result = userMapper.updateById(user);
        assertEquals(1, result);

        User updatedUser = userMapper.selectById(user.getId());
        assertEquals("new@example.com", updatedUser.getEmail());
        assertEquals("13900139000", updatedUser.getPhone());
    }

    @Test
    void testDeleteUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        userMapper.insert(user);

        int result = userMapper.deleteById(user.getId());
        assertEquals(1, result);

        User deletedUser = userMapper.selectById(user.getId());
        assertNull(deletedUser);
    }

    @Test
    void testSelectRoleIdsByUserId() {
        List<Long> roleIds = userMapper.selectRoleIdsByUserId(1L);
        assertNotNull(roleIds);
    }
}
