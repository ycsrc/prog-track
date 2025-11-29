package com.project.management.integration;

import com.project.management.cache.PermissionCacheService;
import com.project.management.config.EmbeddedRedisConfig;
import com.project.management.dto.RoleDTO;
import com.project.management.dto.AssignPermissionDTO;
import com.project.management.entity.Permission;
import com.project.management.entity.Role;
import com.project.management.repository.PermissionRepository;
import com.project.management.repository.RoleRepository;
import com.project.management.service.IRoleService;
import com.project.management.service.IPermissionService;
import com.project.management.vo.RoleVO;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * RBAC集成测试
 * 测试角色权限CRUD操作和缓存行为
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(EmbeddedRedisConfig.class)
@Transactional
@DisplayName("RBAC集成测试")
class RBACIntegrationTest {

    @Autowired
    private IRoleService roleService;

    @Autowired
    private IPermissionService permissionService;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private PermissionCacheService permissionCacheService;

    private Permission permission1;
    private Permission permission2;

    @BeforeEach
    void setUp() {
        // 创建测试权限
        permission1 = new Permission();
        permission1.setPermissionCode("PROJECT:VIEW:SYSTEM");
        permission1.setPermissionName("查看项目");
        permission1.setResourceType("PROJECT");
        permission1.setActionType("VIEW");
        permission1.setScope("SYSTEM");
        permission1.setStatus("ACTIVE");
        permission1.setCreateTime(LocalDateTime.now());
        permission1.setUpdateTime(LocalDateTime.now());
        permissionRepository.save(permission1);

        permission2 = new Permission();
        permission2.setPermissionCode("PROJECT:CREATE:SYSTEM");
        permission2.setPermissionName("创建项目");
        permission2.setResourceType("PROJECT");
        permission2.setActionType("CREATE");
        permission2.setScope("SYSTEM");
        permission2.setStatus("ACTIVE");
        permission2.setCreateTime(LocalDateTime.now());
        permission2.setUpdateTime(LocalDateTime.now());
        permissionRepository.save(permission2);
    }

    @Test
    @DisplayName("角色CRUD完整流程测试")
    void testRoleCRUDFlow() {
        // 1. 创建角色
        RoleDTO createDto = new RoleDTO();
        createDto.setRoleName("项目经理");
        createDto.setRoleCode("ROLE_PROJECT_MANAGER");
        createDto.setRoleType("PROJECT");
        createDto.setDescription("项目经理角色");
        createDto.setStatus(1);

        Long roleId = roleService.createRole(createDto);
        assertThat(roleId).isNotNull();

        // 2. 查询角色
        RoleVO roleVO = roleService.getRoleById(roleId);
        assertThat(roleVO).isNotNull();
        assertThat(roleVO.getRoleName()).isEqualTo("项目经理");
        assertThat(roleVO.getRoleCode()).isEqualTo("ROLE_PROJECT_MANAGER");

        // 3. 分配权限
        AssignPermissionDTO assignDto = new AssignPermissionDTO();
        assignDto.setRoleId(roleId);
        assignDto.setPermissionIds(Arrays.asList(permission1.getId(), permission2.getId()));
        roleService.assignPermissions(assignDto);

        // 4. 验证权限分配
        RoleVO roleWithPerms = roleService.getRoleById(roleId);
        assertThat(roleWithPerms.getPermissions()).isNotNull();
        assertThat(roleWithPerms.getPermissions()).hasSizeGreaterThanOrEqualTo(2);

        // 5. 删除角色
        roleService.deleteRole(roleId);
        Role deletedRole = roleRepository.findById(roleId).orElse(null);
        assertThat(deletedRole).isNull();
    }

    @Test
    @DisplayName("权限缓存测试 - 读写删除")
    void testPermissionCacheOperations() {
        Long userId = 1L;
        List<String> permissions = Arrays.asList(
            "PROJECT:VIEW:SYSTEM",
            "PROJECT:CREATE:SYSTEM",
            "PROJECT:UPDATE:SYSTEM"
        );

        // 1. 写入缓存
        permissionCacheService.cacheUserPermissions(userId, permissions);

        // 2. 读取缓存
        List<String> cachedPerms = permissionCacheService.getUserPermissions(userId);
        assertThat(cachedPerms).isNotNull();
        assertThat(cachedPerms).hasSize(3);
        assertThat(cachedPerms).containsExactlyElementsOf(permissions);

        // 3. 删除缓存
        permissionCacheService.deleteUserPermissions(userId);
        List<String> afterDelete = permissionCacheService.getUserPermissions(userId);
        assertThat(afterDelete).isNull();
    }

    @Test
    @DisplayName("角色缓存测试 - 读写删除")
    void testRoleCacheOperations() {
        Long userId = 2L;
        List<String> roles = Arrays.asList("ROLE_BOSS", "ROLE_PROJECT_MANAGER");

        // 1. 写入缓存
        permissionCacheService.cacheUserRoles(userId, roles);

        // 2. 读取缓存
        List<String> cachedRoles = permissionCacheService.getUserRoles(userId);
        assertThat(cachedRoles).isNotNull();
        assertThat(cachedRoles).hasSize(2);
        assertThat(cachedRoles).containsExactlyElementsOf(roles);

        // 3. 删除缓存
        permissionCacheService.deleteUserRoles(userId);
        List<String> afterDelete = permissionCacheService.getUserRoles(userId);
        assertThat(afterDelete).isNull();
    }

    @Test
    @DisplayName("权限刷新测试 - 同时刷新权限和角色")
    void testRefreshUserCache() {
        Long userId = 3L;
        
        // 设置缓存
        permissionCacheService.cacheUserPermissions(userId, Arrays.asList("PERM1", "PERM2"));
        permissionCacheService.cacheUserRoles(userId, Arrays.asList("ROLE1", "ROLE2"));

        // 验证缓存存在
        assertThat(permissionCacheService.getUserPermissions(userId)).isNotNull();
        assertThat(permissionCacheService.getUserRoles(userId)).isNotNull();

        // 刷新缓存
        permissionCacheService.refreshUserCache(userId);

        // 验证缓存已清除
        assertThat(permissionCacheService.getUserPermissions(userId)).isNull();
        assertThat(permissionCacheService.getUserRoles(userId)).isNull();
    }

    @Test
    @DisplayName("清空所有权限缓存测试")
    void testClearAllPermissionCache() {
        // 设置多个用户的缓存
        permissionCacheService.cacheUserPermissions(1L, Arrays.asList("PERM1"));
        permissionCacheService.cacheUserPermissions(2L, Arrays.asList("PERM2"));
        permissionCacheService.cacheUserRoles(1L, Arrays.asList("ROLE1"));
        permissionCacheService.cacheUserRoles(2L, Arrays.asList("ROLE2"));

        // 清空所有缓存
        permissionCacheService.clearAllPermissionCache();

        // 验证所有缓存已清除
        assertThat(permissionCacheService.getUserPermissions(1L)).isNull();
        assertThat(permissionCacheService.getUserPermissions(2L)).isNull();
        assertThat(permissionCacheService.getUserRoles(1L)).isNull();
        assertThat(permissionCacheService.getUserRoles(2L)).isNull();
    }

    @Test
    @DisplayName("角色权限关联更新测试")
    void testRolePermissionUpdate() {
        // 创建角色
        RoleDTO roleDto = new RoleDTO();
        roleDto.setRoleName("测试角色");
        roleDto.setRoleCode("ROLE_TEST");
        roleDto.setRoleType("SYSTEM");
        Long roleId = roleService.createRole(roleDto);

        // 第一次分配权限
        AssignPermissionDTO assignDto1 = new AssignPermissionDTO();
        assignDto1.setRoleId(roleId);
        assignDto1.setPermissionIds(Arrays.asList(permission1.getId()));
        roleService.assignPermissions(assignDto1);

        RoleVO role1 = roleService.getRoleById(roleId);
        assertThat(role1.getPermissions()).hasSizeGreaterThanOrEqualTo(1);

        // 第二次更新权限（覆盖）
        AssignPermissionDTO assignDto2 = new AssignPermissionDTO();
        assignDto2.setRoleId(roleId);
        assignDto2.setPermissionIds(Arrays.asList(permission1.getId(), permission2.getId()));
        roleService.assignPermissions(assignDto2);

        RoleVO role2 = roleService.getRoleById(roleId);
        assertThat(role2.getPermissions()).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    @DisplayName("数据库持久化测试 - 角色创建后能从数据库查询")
    void testDatabasePersistence() {
        // 创建角色
        RoleDTO roleDto = new RoleDTO();
        roleDto.setRoleName("持久化测试角色");
        roleDto.setRoleCode("ROLE_PERSIST_TEST");
        roleDto.setRoleType("SYSTEM");
        
        Long roleId = roleService.createRole(roleDto);

        // 直接从repository查询（绕过service缓存）
        Role roleFromDb = roleRepository.findById(roleId).orElse(null);
        
        assertThat(roleFromDb).isNotNull();
        assertThat(roleFromDb.getRoleName()).isEqualTo("持久化测试角色");
        assertThat(roleFromDb.getRoleCode()).isEqualTo("ROLE_PERSIST_TEST");
    }

    @Test
    @DisplayName("批量操作测试 - 创建多个角色")
    void testBatchRoleCreation() {
        for (int i = 1; i <= 5; i++) {
            RoleDTO dto = new RoleDTO();
            dto.setRoleName("批量角色" + i);
            dto.setRoleCode("ROLE_BATCH_" + i);
            dto.setRoleType("SYSTEM");
            dto.setStatus(1);
            
            Long roleId = roleService.createRole(dto);
            assertThat(roleId).isNotNull();
        }

        // 验证所有角色都已创建
        List<RoleVO> allRoles = roleService.getAllRoles();
        assertThat(allRoles).hasSizeGreaterThanOrEqualTo(5);
    }

    @Test
    @DisplayName("缓存过期时间测试 - 验证缓存设置")
    void testCacheExpiration() throws InterruptedException {
        Long userId = 100L;
        List<String> permissions = Arrays.asList("TEST_PERM");

        // 缓存数据
        permissionCacheService.cacheUserPermissions(userId, permissions);

        // 立即读取应该存在
        List<String> cached = permissionCacheService.getUserPermissions(userId);
        assertThat(cached).isNotNull();

        // 注意：实际过期时间是1小时，这里只验证缓存已设置
        // 在真实环境中需要等待或mock时间来测试过期
    }
}
