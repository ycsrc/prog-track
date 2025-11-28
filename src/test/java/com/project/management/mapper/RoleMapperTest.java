package com.project.management.mapper;

import com.project.management.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 角色Mapper测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RoleMapperTest {

    @Autowired
    private RoleMapper roleMapper;

    @Test
    void testInsertRole() {
        Role role = new Role();
        role.setRoleName("测试角色");
        role.setRoleCode("TEST_ROLE");
        role.setDescription("测试角色描述");
        role.setStatus(1);
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());

        int result = roleMapper.insert(role);
        assertEquals(1, result);
        assertNotNull(role.getId());
    }

    @Test
    void testSelectById() {
        Role role = new Role();
        role.setRoleName("测试角色");
        role.setRoleCode("TEST_ROLE");
        role.setStatus(1);
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        
        roleMapper.insert(role);

        Role foundRole = roleMapper.selectById(role.getId());
        assertNotNull(foundRole);
        assertEquals("测试角色", foundRole.getRoleName());
        assertEquals("TEST_ROLE", foundRole.getRoleCode());
    }

    @Test
    void testSelectByRoleCode() {
        Role role = new Role();
        role.setRoleName("测试角色");
        role.setRoleCode("TEST_ROLE");
        role.setStatus(1);
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        
        roleMapper.insert(role);

        Role foundRole = roleMapper.selectByRoleCode("TEST_ROLE");
        assertNotNull(foundRole);
        assertEquals("测试角色", foundRole.getRoleName());
    }

    @Test
    void testUpdateRole() {
        Role role = new Role();
        role.setRoleName("测试角色");
        role.setRoleCode("TEST_ROLE");
        role.setDescription("旧描述");
        role.setStatus(1);
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        
        roleMapper.insert(role);

        role.setRoleName("更新角色");
        role.setDescription("新描述");
        
        int result = roleMapper.updateById(role);
        assertEquals(1, result);

        Role updatedRole = roleMapper.selectById(role.getId());
        assertEquals("更新角色", updatedRole.getRoleName());
        assertEquals("新描述", updatedRole.getDescription());
    }

    @Test
    void testDeleteRole() {
        Role role = new Role();
        role.setRoleName("测试角色");
        role.setRoleCode("TEST_ROLE");
        role.setStatus(1);
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        
        roleMapper.insert(role);

        int result = roleMapper.deleteById(role.getId());
        assertEquals(1, result);

        Role deletedRole = roleMapper.selectById(role.getId());
        assertNull(deletedRole);
    }

    @Test
    void testSelectByUserId() {
        List<Role> roles = roleMapper.selectByUserId(1L);
        assertNotNull(roles);
    }

    @Test
    void testSelectPermissionIdsByRoleId() {
        List<Long> permissionIds = roleMapper.selectPermissionIdsByRoleId(1L);
        assertNotNull(permissionIds);
    }
}
