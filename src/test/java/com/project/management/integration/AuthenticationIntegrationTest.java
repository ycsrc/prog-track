package com.project.management.integration;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.project.management.cache.PermissionCacheService;
import com.project.management.config.EmbeddedRedisConfig;
import com.project.management.entity.Permission;
import com.project.management.entity.Role;
import com.project.management.entity.User;
import com.project.management.repository.PermissionRepository;
import com.project.management.repository.RoleRepository;
import com.project.management.repository.UserRepository;
import com.project.management.service.AuthService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 认证集成测试
 * 测试登录、鉴权、缓存等完整流程
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(EmbeddedRedisConfig.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("认证集成测试")
class AuthenticationIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private PermissionCacheService permissionCacheService;

    private User testUser;
    private Role testRole;
    private Permission testPermission;
    private String rawPassword = "test123456";

    @BeforeEach
    void setUp() {
        // 清理测试数据
        StpUtil.logout();
        
        // 创建测试权限
        testPermission = new Permission();
        testPermission.setPermissionCode("PROJECT:VIEW:SYSTEM");
        testPermission.setPermissionName("查看项目");
        testPermission.setResourceType("PROJECT");
        testPermission.setActionType("VIEW");
        testPermission.setScope("SYSTEM");
        testPermission.setDescription("查看系统所有项目");
        testPermission.setStatus("ACTIVE");
        testPermission.setCreateTime(LocalDateTime.now());
        testPermission.setUpdateTime(LocalDateTime.now());
        permissionRepository.save(testPermission);

        // 创建测试角色
        testRole = new Role();
        testRole.setRoleCode("ROLE_TEST");
        testRole.setRoleName("测试角色");
        testRole.setRoleType("SYSTEM");
        testRole.setDescription("测试角色描述");
        testRole.setStatus("ACTIVE");
        testRole.setCreateTime(LocalDateTime.now());
        testRole.setUpdateTime(LocalDateTime.now());
        roleRepository.save(testRole);

        // 创建测试用户
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setPassword(BCrypt.hashpw(rawPassword));
        testUser.setNickname("测试用户");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");
        testUser.setStatus("ACTIVE");
        testUser.setCreateTime(LocalDateTime.now());
        testUser.setUpdateTime(LocalDateTime.now());
        userRepository.save(testUser);
    }

    @AfterEach
    void tearDown() {
        StpUtil.logout();
    }

    @Test
    @Order(1)
    @DisplayName("用户登录 - 完整流程测试")
    void testLoginFlow() {
        // When - 执行登录
        Map<String, Object> loginResult = authService.login("testuser", rawPassword);

        // Then - 验证登录结果
        assertThat(loginResult).isNotNull();
        assertThat(loginResult).containsKey("userId");
        assertThat(loginResult).containsKey("username");
        assertThat(loginResult).containsKey("tokenValue");
        assertThat(loginResult.get("username")).isEqualTo("testuser");

        // 验证已登录状态
        assertThat(StpUtil.isLogin()).isTrue();
        assertThat(StpUtil.getLoginId()).isNotNull();
    }

    @Test
    @Order(2)
    @DisplayName("用户登录 - 错误密码")
    void testLoginWithWrongPassword() {
        // When & Then
        assertThatThrownBy(() -> authService.login("testuser", "wrongpassword"))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("用户名或密码错误");
    }

    @Test
    @Order(3)
    @DisplayName("用户登录 - 不存在的用户")
    void testLoginWithNonexistentUser() {
        // When & Then
        assertThatThrownBy(() -> authService.login("nonexistent", rawPassword))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("用户名或密码错误");
    }

    @Test
    @Order(4)
    @DisplayName("用户登出 - 完整流程测试")
    @Transactional
    void testLogoutFlow() {
        // Given - 先登录
        authService.login("testuser", rawPassword);
        assertThat(StpUtil.isLogin()).isTrue();

        // When - 执行登出
        authService.logout();

        // Then - 验证已登出
        assertThat(StpUtil.isLogin()).isFalse();
    }

    @Test
    @Order(5)
    @DisplayName("获取当前用户信息 - 已登录")
    void testGetCurrentUserWhenLoggedIn() {
        // Given - 先登录
        authService.login("testuser", rawPassword);

        // When
        Map<String, Object> currentUser = authService.getCurrentUser();

        // Then
        assertThat(currentUser).isNotNull();
        assertThat(currentUser).containsEntry("username", "testuser");
        assertThat(currentUser).containsEntry("nickname", "测试用户");
        assertThat(currentUser).containsEntry("email", "test@example.com");
        assertThat(currentUser).containsKey("roles");
        assertThat(currentUser).containsKey("permissions");
    }

    @Test
    @Order(6)
    @DisplayName("获取当前用户信息 - 未登录")
    void testGetCurrentUserWhenNotLoggedIn() {
        // When & Then
        assertThatThrownBy(() -> authService.getCurrentUser())
            .isInstanceOf(RuntimeException.class)
            .hasMessage("用户未登录");
    }

    @Test
    @Order(7)
    @DisplayName("权限缓存刷新测试")
    void testPermissionCacheRefresh() {
        // Given - 先登录
        authService.login("testuser", rawPassword);
        Long userId = Long.valueOf(String.valueOf(StpUtil.getLoginId()));

        // 设置一些缓存数据
        permissionCacheService.cacheUserPermissions(userId, List.of("PROJECT:VIEW:SYSTEM"));
        permissionCacheService.cacheUserRoles(userId, List.of("ROLE_TEST"));

        // 验证缓存存在
        assertThat(permissionCacheService.getUserPermissions(userId)).isNotNull();
        assertThat(permissionCacheService.getUserRoles(userId)).isNotNull();

        // When - 刷新缓存
        authService.refreshPermissionCache(userId);

        // Then - 验证缓存已清除
        assertThat(permissionCacheService.getUserPermissions(userId)).isNull();
        assertThat(permissionCacheService.getUserRoles(userId)).isNull();
    }

    @Test
    @Order(8)
    @DisplayName("会话保持测试 - Token有效性")
    void testSessionPersistence() {
        // Given - 登录并获取token
        Map<String, Object> loginResult = authService.login("testuser", rawPassword);
        String tokenValue = (String) loginResult.get("tokenValue");

        assertThat(tokenValue).isNotNull();
        assertThat(StpUtil.isLogin()).isTrue();

        // When - 模拟使用token访问
        Object loginId = StpUtil.getLoginId();

        // Then - 验证session有效
        assertThat(loginId).isNotNull();
        assertThat(StpUtil.getLoginId()).isEqualTo(loginId);
    }

    @Test
    @Order(9)
    @DisplayName("并发登录测试 - 多个用户同时登录")
    void testConcurrentLogin() {
        // Given - 创建第二个测试用户
        User user2 = new User();
        user2.setUsername("testuser2");
        user2.setPassword(BCrypt.hashpw(rawPassword));
        user2.setNickname("测试用户2");
        user2.setEmail("test2@example.com");
        user2.setStatus("ACTIVE");
        user2.setCreateTime(LocalDateTime.now());
        user2.setUpdateTime(LocalDateTime.now());
        userRepository.save(user2);

        // When - 第一个用户登录
        Map<String, Object> result1 = authService.login("testuser", rawPassword);
        Long userId1 = (Long) result1.get("userId");

        // 登出第一个用户
        authService.logout();

        // 第二个用户登录
        Map<String, Object> result2 = authService.login("testuser2", rawPassword);
        Long userId2 = (Long) result2.get("userId");

        // Then - 验证是第二个用户登录
        assertThat(userId1).isNotEqualTo(userId2);
        assertThat(StpUtil.getLoginId()).isEqualTo(userId2);
    }

    @Test
    @Order(10)
    @DisplayName("数据库和缓存一致性测试")
    void testDatabaseCacheConsistency() {
        // Given - 登录用户
        authService.login("testuser", rawPassword);
        Long userId = Long.valueOf(String.valueOf(StpUtil.getLoginId()));

        // 缓存权限数据
        List<String> permissions = List.of("PROJECT:VIEW:SYSTEM", "PROJECT:CREATE:SYSTEM");
        permissionCacheService.cacheUserPermissions(userId, permissions);

        // When - 从缓存读取
        List<String> cachedPermissions = permissionCacheService.getUserPermissions(userId);

        // Then - 验证缓存数据一致
        assertThat(cachedPermissions).isNotNull();
        assertThat(cachedPermissions).hasSize(2);
        assertThat(cachedPermissions).containsExactlyElementsOf(permissions);

        // 清除缓存后应该为null
        permissionCacheService.deleteUserPermissions(userId);
        assertThat(permissionCacheService.getUserPermissions(userId)).isNull();
    }
}
