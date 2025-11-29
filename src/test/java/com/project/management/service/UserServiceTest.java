package com.project.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.project.management.common.exception.BusinessException;
import com.project.management.dto.AssignRoleDTO;
import com.project.management.dto.UserDTO;
import com.project.management.dto.UserUpdateDTO;
import com.project.management.entity.User;
import com.project.management.mapper.UserMapper;
import com.project.management.vo.UserVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户服务测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceTest {

    @Autowired
    private IUserService userService;

    @Autowired
    private UserMapper userMapper;

    @Test
    void testCreateUser() {
        UserDTO dto = new UserDTO();
        dto.setUsername("testuser");
        dto.setPassword("password123");
        dto.setEmail("test@example.com");
        dto.setPhone("13800138000");
        dto.setRealName("测试用户");

        Long userId = userService.createUser(dto);
        assertNotNull(userId);

        User user = userMapper.selectById(userId);
        assertNotNull(user);
        assertEquals("testuser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
    }

    @Test
    void testCreateUserWithDuplicateUsername() {
        UserDTO dto = new UserDTO();
        dto.setUsername("testuser");
        dto.setPassword("password123");

        userService.createUser(dto);

        UserDTO dto2 = new UserDTO();
        dto2.setUsername("testuser");
        dto2.setPassword("password456");

        assertThrows(BusinessException.class, () -> userService.createUser(dto2));
    }

    @Test
    void testUpdateUser() {
        UserDTO createDto = new UserDTO();
        createDto.setUsername("testuser");
        createDto.setPassword("password123");
        createDto.setEmail("old@example.com");

        Long userId = userService.createUser(createDto);

        UserUpdateDTO updateDto = new UserUpdateDTO();
        updateDto.setId(userId);
        updateDto.setEmail("new@example.com");
        updateDto.setPhone("13900139000");
        updateDto.setRealName("更新用户");

        userService.updateUser(updateDto);

        User user = userMapper.selectById(userId);
        assertEquals("new@example.com", user.getEmail());
        assertEquals("13900139000", user.getPhone());
        assertEquals("更新用户", user.getRealName());
    }

    @Test
    void testDeleteUser() {
        UserDTO dto = new UserDTO();
        dto.setUsername("testuser");
        dto.setPassword("password123");

        Long userId = userService.createUser(dto);

        userService.deleteUser(userId);

        User user = userMapper.selectById(userId);
        assertNull(user);
    }

    @Test
    void testGetUserById() {
        UserDTO dto = new UserDTO();
        dto.setUsername("testuser");
        dto.setPassword("password123");
        dto.setEmail("test@example.com");

        Long userId = userService.createUser(dto);

        UserVO userVO = userService.getUserById(userId);
        assertNotNull(userVO);
        assertEquals("testuser", userVO.getUsername());
        assertEquals("test@example.com", userVO.getEmail());
    }

    @Test
    void testGetUserPage() {
        for (int i = 1; i <= 5; i++) {
            UserDTO dto = new UserDTO();
            dto.setUsername("user" + i);
            dto.setPassword("password123");
            dto.setEmail("user" + i + "@example.com");
            userService.createUser(dto);
        }

        Page<UserVO> page = userService.getUserPage(1L, 10L, null, null);
        assertNotNull(page);
        assertTrue(page.getTotal() >= 5);
    }

    @Test
    void testAssignRoles() {
        UserDTO userDto = new UserDTO();
        userDto.setUsername("testuser");
        userDto.setPassword("password123");
        Long userId = userService.createUser(userDto);

        AssignRoleDTO dto = new AssignRoleDTO();
        dto.setUserId(userId);
        dto.setRoleIds(Arrays.asList(1L, 2L));

        assertDoesNotThrow(() -> userService.assignRoles(dto));
    }

    @Test
    void testGetUserByUsername() {
        UserDTO dto = new UserDTO();
        dto.setUsername("testuser");
        dto.setPassword("password123");
        userService.createUser(dto);

        User user = userService.getUserByUsername("testuser");
        assertNotNull(user);
        assertEquals("testuser", user.getUsername());
    }
}
