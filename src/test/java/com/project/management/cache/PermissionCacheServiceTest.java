package com.project.management.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * PermissionCacheService 单元测试
 * 测试权限缓存服务的核心功能
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("权限缓存服务测试")
class PermissionCacheServiceTest {

    @Mock
    private CacheService cacheService;

    @InjectMocks
    private PermissionCacheService permissionCacheService;

    private Long testUserId;
    private List<String> testPermissions;
    private List<String> testRoles;

    @BeforeEach
    void setUp() {
        testUserId = 1L;
        testPermissions = Arrays.asList("PROJECT:VIEW:SYSTEM", "PROJECT:CREATE:SYSTEM", "USER:MANAGE:SYSTEM");
        testRoles = Arrays.asList("ROLE_BOSS", "ROLE_SYSTEM_ADMIN");
    }

    @Test
    @DisplayName("缓存用户权限 - 成功")
    void testCacheUserPermissions_Success() {
        // Given
        Long userId = testUserId;
        List<String> permissions = testPermissions;

        // When
        permissionCacheService.cacheUserPermissions(userId, permissions);

        // Then
        verify(cacheService).setList(eq("auth:permission:" + userId), eq(permissions), eq(3600L));
    }

    @Test
    @DisplayName("缓存用户权限 - 用户ID为空时不缓存")
    void testCacheUserPermissions_NullUserId() {
        // When
        permissionCacheService.cacheUserPermissions(null, testPermissions);

        // Then
        verify(cacheService, never()).setList(anyString(), anyList(), anyLong());
    }

    @Test
    @DisplayName("缓存用户权限 - 权限列表为空时不缓存")
    void testCacheUserPermissions_EmptyPermissions() {
        // When
        permissionCacheService.cacheUserPermissions(testUserId, Arrays.asList());

        // Then
        verify(cacheService, never()).setList(anyString(), anyList(), anyLong());
    }

    @Test
    @DisplayName("获取用户权限缓存 - 成功")
    void testGetUserPermissions_Success() {
        // Given
        when(cacheService.getList("auth:permission:" + testUserId)).thenReturn(testPermissions);

        // When
        List<String> result = permissionCacheService.getUserPermissions(testUserId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(3);
        assertThat(result).containsExactlyElementsOf(testPermissions);
        verify(cacheService).getList("auth:permission:" + testUserId);
    }

    @Test
    @DisplayName("获取用户权限缓存 - 用户ID为空返回null")
    void testGetUserPermissions_NullUserId() {
        // When
        List<String> result = permissionCacheService.getUserPermissions(null);

        // Then
        assertThat(result).isNull();
        verify(cacheService, never()).getList(anyString());
    }

    @Test
    @DisplayName("获取用户权限缓存 - 缓存不存在返回null")
    void testGetUserPermissions_CacheNotExist() {
        // Given
        when(cacheService.getList("auth:permission:" + testUserId)).thenReturn(null);

        // When
        List<String> result = permissionCacheService.getUserPermissions(testUserId);

        // Then
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("删除用户权限缓存 - 成功")
    void testDeleteUserPermissions_Success() {
        // When
        permissionCacheService.deleteUserPermissions(testUserId);

        // Then
        verify(cacheService).delete("auth:permission:" + testUserId);
    }

    @Test
    @DisplayName("删除用户权限缓存 - 用户ID为空时不执行")
    void testDeleteUserPermissions_NullUserId() {
        // When
        permissionCacheService.deleteUserPermissions(null);

        // Then
        verify(cacheService, never()).delete(anyString());
    }

    @Test
    @DisplayName("缓存用户角色 - 成功")
    void testCacheUserRoles_Success() {
        // When
        permissionCacheService.cacheUserRoles(testUserId, testRoles);

        // Then
        verify(cacheService).setList(eq("auth:role:" + testUserId), eq(testRoles), eq(3600L));
    }

    @Test
    @DisplayName("缓存用户角色 - 用户ID为空时不缓存")
    void testCacheUserRoles_NullUserId() {
        // When
        permissionCacheService.cacheUserRoles(null, testRoles);

        // Then
        verify(cacheService, never()).setList(anyString(), anyList(), anyLong());
    }

    @Test
    @DisplayName("获取用户角色缓存 - 成功")
    void testGetUserRoles_Success() {
        // Given
        when(cacheService.getList("auth:role:" + testUserId)).thenReturn(testRoles);

        // When
        List<String> result = permissionCacheService.getUserRoles(testUserId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).containsExactlyElementsOf(testRoles);
    }

    @Test
    @DisplayName("获取用户角色缓存 - 用户ID为空返回null")
    void testGetUserRoles_NullUserId() {
        // When
        List<String> result = permissionCacheService.getUserRoles(null);

        // Then
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("删除用户角色缓存 - 成功")
    void testDeleteUserRoles_Success() {
        // When
        permissionCacheService.deleteUserRoles(testUserId);

        // Then
        verify(cacheService).delete("auth:role:" + testUserId);
    }

    @Test
    @DisplayName("刷新用户缓存 - 成功删除权限和角色缓存")
    void testRefreshUserCache_Success() {
        // When
        permissionCacheService.refreshUserCache(testUserId);

        // Then
        verify(cacheService).delete("auth:permission:" + testUserId);
        verify(cacheService).delete("auth:role:" + testUserId);
    }

    @Test
    @DisplayName("刷新用户缓存 - 用户ID为空时不执行")
    void testRefreshUserCache_NullUserId() {
        // When
        permissionCacheService.refreshUserCache(null);

        // Then
        verify(cacheService, never()).delete(anyString());
    }

    @Test
    @DisplayName("清空所有权限缓存 - 成功")
    void testClearAllPermissionCache_Success() {
        // When
        permissionCacheService.clearAllPermissionCache();

        // Then
        verify(cacheService).deletePattern("auth:permission:*");
        verify(cacheService).deletePattern("auth:role:*");
    }

    @Test
    @DisplayName("权限缓存键构建正确性")
    void testPermissionKeyConstruction() {
        // Given
        Long userId = 100L;

        // When
        permissionCacheService.cacheUserPermissions(userId, testPermissions);

        // Then - 验证使用了正确的缓存键
        verify(cacheService).setList(eq("auth:permission:100"), anyList(), anyLong());
    }

    @Test
    @DisplayName("角色缓存键构建正确性")
    void testRoleKeyConstruction() {
        // Given
        Long userId = 200L;

        // When
        permissionCacheService.cacheUserRoles(userId, testRoles);

        // Then - 验证使用了正确的缓存键
        verify(cacheService).setList(eq("auth:role:200"), anyList(), anyLong());
    }

    @Test
    @DisplayName("缓存过期时间设置正确")
    void testCacheExpirationTime() {
        // When
        permissionCacheService.cacheUserPermissions(testUserId, testPermissions);
        permissionCacheService.cacheUserRoles(testUserId, testRoles);

        // Then - 验证过期时间为1小时(3600秒)
        verify(cacheService, times(2)).setList(anyString(), anyList(), eq(3600L));
    }
}
