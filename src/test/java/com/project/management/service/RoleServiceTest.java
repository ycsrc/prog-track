package com.project.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.project.management.common.exception.BusinessException;
import com.project.management.dto.AssignPermissionDTO;
import com.project.management.dto.RoleDTO;
import com.project.management.dto.RoleUpdateDTO;
import com.project.management.entity.Role;
import com.project.management.mapper.RoleMapper;
import com.project.management.vo.RoleVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 角色服务测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RoleServiceTest {

    @Autowired
    private IRoleService roleService;

    @Autowired
    private RoleMapper roleMapper;

    @Test
    void testCreateRole() {
        RoleDTO dto = new RoleDTO();
        dto.setRoleName("测试角色");
        dto.setRoleCode("TEST_ROLE");
        dto.setDescription("测试角色描述");

        Long roleId = roleService.createRole(dto);
        assertNotNull(roleId);

        Role role = roleMapper.selectById(roleId);
        assertNotNull(role);
        assertEquals("测试角色", role.getRoleName());
        assertEquals("TEST_ROLE", role.getRoleCode());
    }

    @Test
    void testCreateRoleWithDuplicateCode() {
        RoleDTO dto = new RoleDTO();
        dto.setRoleName("测试角色");
        dto.setRoleCode("TEST_ROLE");

        roleService.createRole(dto);

        RoleDTO dto2 = new RoleDTO();
        dto2.setRoleName("测试角色2");
        dto2.setRoleCode("TEST_ROLE");

        assertThrows(BusinessException.class, () -> roleService.createRole(dto2));
    }

    @Test
    void testUpdateRole() {
        RoleDTO createDto = new RoleDTO();
        createDto.setRoleName("测试角色");
        createDto.setRoleCode("TEST_ROLE");
        createDto.setDescription("旧描述");

        Long roleId = roleService.createRole(createDto);

        RoleUpdateDTO updateDto = new RoleUpdateDTO();
        updateDto.setId(roleId);
        updateDto.setRoleName("更新角色");
        updateDto.setDescription("新描述");

        roleService.updateRole(updateDto);

        Role role = roleMapper.selectById(roleId);
        assertEquals("更新角色", role.getRoleName());
        assertEquals("新描述", role.getDescription());
    }

    @Test
    void testDeleteRole() {
        RoleDTO dto = new RoleDTO();
        dto.setRoleName("测试角色");
        dto.setRoleCode("TEST_ROLE");

        Long roleId = roleService.createRole(dto);

        roleService.deleteRole(roleId);

        Role role = roleMapper.selectById(roleId);
        assertNull(role);
    }

    @Test
    void testGetRoleById() {
        RoleDTO dto = new RoleDTO();
        dto.setRoleName("测试角色");
        dto.setRoleCode("TEST_ROLE");
        dto.setDescription("测试描述");

        Long roleId = roleService.createRole(dto);

        RoleVO roleVO = roleService.getRoleById(roleId);
        assertNotNull(roleVO);
        assertEquals("测试角色", roleVO.getRoleName());
        assertEquals("TEST_ROLE", roleVO.getRoleCode());
    }

    @Test
    void testGetRolePage() {
        for (int i = 1; i <= 5; i++) {
            RoleDTO dto = new RoleDTO();
            dto.setRoleName("角色" + i);
            dto.setRoleCode("ROLE_" + i);
            roleService.createRole(dto);
        }

        Page<RoleVO> page = roleService.getRolePage(1L, 10L, null, null);
        assertNotNull(page);
        assertTrue(page.getTotal() >= 5);
    }

    @Test
    void testGetAllRoles() {
        for (int i = 1; i <= 3; i++) {
            RoleDTO dto = new RoleDTO();
            dto.setRoleName("角色" + i);
            dto.setRoleCode("ROLE_" + i);
            dto.setStatus(1);
            roleService.createRole(dto);
        }

        List<RoleVO> roles = roleService.getAllRoles();
        assertNotNull(roles);
        assertTrue(roles.size() >= 3);
    }

    @Test
    void testAssignPermissions() {
        RoleDTO roleDto = new RoleDTO();
        roleDto.setRoleName("测试角色");
        roleDto.setRoleCode("TEST_ROLE");
        Long roleId = roleService.createRole(roleDto);

        AssignPermissionDTO dto = new AssignPermissionDTO();
        dto.setRoleId(roleId);
        dto.setPermissionIds(Arrays.asList(1L, 2L, 3L));

        assertDoesNotThrow(() -> roleService.assignPermissions(dto));
    }

    @Test
    void testGetRoleByRoleCode() {
        RoleDTO dto = new RoleDTO();
        dto.setRoleName("测试角色");
        dto.setRoleCode("TEST_ROLE");
        roleService.createRole(dto);

        Role role = roleService.getRoleByRoleCode("TEST_ROLE");
        assertNotNull(role);
        assertEquals("测试角色", role.getRoleName());
    }
}
