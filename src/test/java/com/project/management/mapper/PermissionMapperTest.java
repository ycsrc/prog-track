package com.project.management.mapper;

import com.project.management.entity.Permission;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 权限Mapper测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PermissionMapperTest {

    @Autowired
    private PermissionMapper permissionMapper;

    @Test
    void testInsertPermission() {
        Permission permission = new Permission();
        permission.setPermissionName("测试权限");
        permission.setPermissionCode("test:permission");
        permission.setResourceType("api");
        permission.setResourcePath("/test/**");
        permission.setMethod("GET");
        permission.setDescription("测试权限描述");
        permission.setParentId(0L);
        permission.setSortOrder(0);
        permission.setCreateTime(LocalDateTime.now());
        permission.setUpdateTime(LocalDateTime.now());

        int result = permissionMapper.insert(permission);
        assertEquals(1, result);
        assertNotNull(permission.getId());
    }

    @Test
    void testSelectById() {
        Permission permission = new Permission();
        permission.setPermissionName("测试权限");
        permission.setPermissionCode("test:permission");
        permission.setParentId(0L);
        permission.setSortOrder(0);
        permission.setCreateTime(LocalDateTime.now());
        permission.setUpdateTime(LocalDateTime.now());
        
        permissionMapper.insert(permission);

        Permission foundPermission = permissionMapper.selectById(permission.getId());
        assertNotNull(foundPermission);
        assertEquals("测试权限", foundPermission.getPermissionName());
        assertEquals("test:permission", foundPermission.getPermissionCode());
    }

    @Test
    void testSelectByPermissionCode() {
        Permission permission = new Permission();
        permission.setPermissionName("测试权限");
        permission.setPermissionCode("test:permission");
        permission.setParentId(0L);
        permission.setSortOrder(0);
        permission.setCreateTime(LocalDateTime.now());
        permission.setUpdateTime(LocalDateTime.now());
        
        permissionMapper.insert(permission);

        Permission foundPermission = permissionMapper.selectByPermissionCode("test:permission");
        assertNotNull(foundPermission);
        assertEquals("测试权限", foundPermission.getPermissionName());
    }

    @Test
    void testUpdatePermission() {
        Permission permission = new Permission();
        permission.setPermissionName("测试权限");
        permission.setPermissionCode("test:permission");
        permission.setDescription("旧描述");
        permission.setParentId(0L);
        permission.setSortOrder(0);
        permission.setCreateTime(LocalDateTime.now());
        permission.setUpdateTime(LocalDateTime.now());
        
        permissionMapper.insert(permission);

        permission.setPermissionName("更新权限");
        permission.setDescription("新描述");
        permission.setResourceType("menu");
        
        int result = permissionMapper.updateById(permission);
        assertEquals(1, result);

        Permission updatedPermission = permissionMapper.selectById(permission.getId());
        assertEquals("更新权限", updatedPermission.getPermissionName());
        assertEquals("新描述", updatedPermission.getDescription());
        assertEquals("menu", updatedPermission.getResourceType());
    }

    @Test
    void testDeletePermission() {
        Permission permission = new Permission();
        permission.setPermissionName("测试权限");
        permission.setPermissionCode("test:permission");
        permission.setParentId(0L);
        permission.setSortOrder(0);
        permission.setCreateTime(LocalDateTime.now());
        permission.setUpdateTime(LocalDateTime.now());
        
        permissionMapper.insert(permission);

        int result = permissionMapper.deleteById(permission.getId());
        assertEquals(1, result);

        Permission deletedPermission = permissionMapper.selectById(permission.getId());
        assertNull(deletedPermission);
    }

    @Test
    void testSelectByRoleId() {
        List<Permission> permissions = permissionMapper.selectByRoleId(1L);
        assertNotNull(permissions);
    }

    @Test
    void testSelectByUserId() {
        List<Permission> permissions = permissionMapper.selectByUserId(1L);
        assertNotNull(permissions);
    }
}
