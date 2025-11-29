package com.project.management.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.project.management.cache.PermissionCacheService;
import com.project.management.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * AuthService 单元测试
 * 测试认证服务的核心功能
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("认证服务测试")
class AuthServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private PermissionCacheService permissionCacheService;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private String rawPassword;

    @BeforeEach
    void setUp() {
        rawPassword = "password123";
        String hashedPassword = BCrypt.hashpw(rawPassword);
        
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword(hashedPassword);
        testUser.setNickname("Test User");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");
        testUser.setStatus("ACTIVE");
    }

    @Test
    @DisplayName("用户登录 - 成功")
    void testLogin_Success() {
        // Given
        when(userService.findByUsernameAndStatus("testuser", "ACTIVE"))
            .thenReturn(Optional.of(testUser));

        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(() -> StpUtil.login(anyLong())).then(invocation -> null);
            stpUtilMock.when(StpUtil::getTokenValue).thenReturn("mock-token-value");
            stpUtilMock.when(StpUtil::getTokenName).thenReturn("Authorization");

            // When
            Map<String, Object> result = authService.login("testuser", rawPassword);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).containsEntry("userId", 1L);
            assertThat(result).containsEntry("username", "testuser");
            assertThat(result).containsEntry("nickname", "Test User");
            assertThat(result).containsEntry("tokenValue", "mock-token-value");
            assertThat(result).containsEntry("tokenName", "Authorization");

            stpUtilMock.verify(() -> StpUtil.login(1L));
        }
    }

    @Test
    @DisplayName("用户登录 - 用户不存在")
    void testLogin_UserNotFound() {
        // Given
        when(userService.findByUsernameAndStatus(anyString(), anyString()))
            .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> authService.login("nonexistent", "password"))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("用户名或密码错误");
    }

    @Test
    @DisplayName("用户登录 - 密码错误")
    void testLogin_WrongPassword() {
        // Given
        when(userService.findByUsernameAndStatus("testuser", "ACTIVE"))
            .thenReturn(Optional.of(testUser));

        // When & Then
        assertThatThrownBy(() -> authService.login("testuser", "wrongpassword"))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("用户名或密码错误");
    }

    @Test
    @DisplayName("用户登录 - 用户已禁用")
    void testLogin_UserDisabled() {
        // Given
        when(userService.findByUsernameAndStatus("testuser", "ACTIVE"))
            .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> authService.login("testuser", rawPassword))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("用户名或密码错误");
    }

    @Test
    @DisplayName("用户登出 - 成功")
    void testLogout_Success() {
        // Given
        when(userService.findById(1L)).thenReturn(Optional.of(testUser));

        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getLoginIdDefaultNull).thenReturn(1L);
            stpUtilMock.when(() -> StpUtil.logout()).then(invocation -> null);

            // When
            authService.logout();

            // Then
            verify(permissionCacheService).refreshUserCache(1L);
            stpUtilMock.verify(StpUtil::logout);
        }
    }

    @Test
    @DisplayName("用户登出 - 未登录")
    void testLogout_NotLoggedIn() {
        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getLoginIdDefaultNull).thenReturn(null);

            // When
            authService.logout();

            // Then
            verify(permissionCacheService, never()).refreshUserCache(anyLong());
            stpUtilMock.verify(StpUtil::logout, never());
        }
    }

    @Test
    @DisplayName("刷新权限缓存 - 成功")
    void testRefreshPermissionCache_Success() {
        // When
        authService.refreshPermissionCache(1L);

        // Then
        verify(permissionCacheService).refreshUserCache(1L);
    }

    @Test
    @DisplayName("获取当前登录用户信息 - 成功")
    void testGetCurrentUser_Success() {
        // Given
        when(userService.findById(1L)).thenReturn(Optional.of(testUser));

        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getLoginIdDefaultNull).thenReturn(1L);
            stpUtilMock.when(StpUtil::getRoleList).thenReturn(Arrays.asList("ROLE_BOSS"));
            stpUtilMock.when(StpUtil::getPermissionList).thenReturn(Arrays.asList("PROJECT:VIEW:SYSTEM"));

            // When
            Map<String, Object> result = authService.getCurrentUser();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).containsEntry("userId", 1L);
            assertThat(result).containsEntry("username", "testuser");
            assertThat(result).containsEntry("nickname", "Test User");
            assertThat(result).containsEntry("email", "test@example.com");
            assertThat(result).containsEntry("phone", "13800138000");
            assertThat(result).containsKey("roles");
            assertThat(result).containsKey("permissions");
        }
    }

    @Test
    @DisplayName("获取当前登录用户信息 - 未登录")
    void testGetCurrentUser_NotLoggedIn() {
        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getLoginIdDefaultNull).thenReturn(null);

            // When & Then
            assertThatThrownBy(() -> authService.getCurrentUser())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("用户未登录");
        }
    }

    @Test
    @DisplayName("获取当前登录用户信息 - 用户不存在")
    void testGetCurrentUser_UserNotFound() {
        // Given
        when(userService.findById(1L)).thenReturn(Optional.empty());

        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(StpUtil::getLoginIdDefaultNull).thenReturn(1L);

            // When & Then
            assertThatThrownBy(() -> authService.getCurrentUser())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("用户不存在");
        }
    }

    @Test
    @DisplayName("检查用户权限 - 有权限")
    void testHasPermission_True() {
        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(() -> StpUtil.hasPermission("PROJECT:VIEW:SYSTEM")).thenReturn(true);

            // When
            boolean result = authService.hasPermission("PROJECT:VIEW:SYSTEM");

            // Then
            assertThat(result).isTrue();
        }
    }

    @Test
    @DisplayName("检查用户权限 - 无权限")
    void testHasPermission_False() {
        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(() -> StpUtil.hasPermission("PROJECT:DELETE:SYSTEM")).thenReturn(false);

            // When
            boolean result = authService.hasPermission("PROJECT:DELETE:SYSTEM");

            // Then
            assertThat(result).isFalse();
        }
    }

    @Test
    @DisplayName("检查用户角色 - 有角色")
    void testHasRole_True() {
        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(() -> StpUtil.hasRole("ROLE_BOSS")).thenReturn(true);

            // When
            boolean result = authService.hasRole("ROLE_BOSS");

            // Then
            assertThat(result).isTrue();
        }
    }

    @Test
    @DisplayName("检查用户角色 - 无角色")
    void testHasRole_False() {
        try (MockedStatic<StpUtil> stpUtilMock = mockStatic(StpUtil.class)) {
            stpUtilMock.when(() -> StpUtil.hasRole("ROLE_ADMIN")).thenReturn(false);

            // When
            boolean result = authService.hasRole("ROLE_ADMIN");

            // Then
            assertThat(result).isFalse();
        }
    }
}
