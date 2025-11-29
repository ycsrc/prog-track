package com.project.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.project.management.common.exception.BusinessException;
import com.project.management.dto.PermissionDTO;
import com.project.management.dto.PermissionUpdateDTO;
import com.project.management.entity.Permission;
import com.project.management.mapper.PermissionMapper;
import com.project.management.vo.PermissionVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 权限服务测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PermissionServiceTest {

    @Autowired
    private IPermissionService permissionService;

    @Autowired
    private PermissionMapper permissionMapper;

    @Test
    void testCreatePermission() {
        PermissionDTO dto = new PermissionDTO();
        dto.setPermissionName("测试权限");
        dto.setPermissionCode("test:permission");
        dto.setResourceType("api");
        dto.setResourcePath("/test/**");
        dto.setMethod("GET");
        dto.setDescription("测试权限描述");

        Long permissionId = permissionService.createPermission(dto);
        assertNotNull(permissionId);

        Permission permission = permissionMapper.selectById(permissionId);
        assertNotNull(permission);
        assertEquals("测试权限", permission.getPermissionName());
        assertEquals("test:permission", permission.getPermissionCode());
    }

    @Test
    void testCreatePermissionWithDuplicateCode() {
        PermissionDTO dto = new PermissionDTO();
        dto.setPermissionName("测试权限");
        dto.setPermissionCode("test:permission");

        permissionService.createPermission(dto);

        PermissionDTO dto2 = new PermissionDTO();
        dto2.setPermissionName("测试权限2");
        dto2.setPermissionCode("test:permission");

        assertThrows(BusinessException.class, () -> permissionService.createPermission(dto2));
    }

    @Test
    void testUpdatePermission() {
        PermissionDTO createDto = new PermissionDTO();
        createDto.setPermissionName("测试权限");
        createDto.setPermissionCode("test:permission");
        createDto.setDescription("旧描述");

        Long permissionId = permissionService.createPermission(createDto);

        PermissionUpdateDTO updateDto = new PermissionUpdateDTO();
        updateDto.setId(permissionId);
        updateDto.setPermissionName("更新权限");
        updateDto.setDescription("新描述");
        updateDto.setResourceType("menu");

        permissionService.updatePermission(updateDto);

        Permission permission = permissionMapper.selectById(permissionId);
        assertEquals("更新权限", permission.getPermissionName());
        assertEquals("新描述", permission.getDescription());
        assertEquals("menu", permission.getResourceType());
    }

    @Test
    void testDeletePermission() {
        PermissionDTO dto = new PermissionDTO();
        dto.setPermissionName("测试权限");
        dto.setPermissionCode("test:permission");

        Long permissionId = permissionService.createPermission(dto);

        permissionService.deletePermission(permissionId);

        Permission permission = permissionMapper.selectById(permissionId);
        assertNull(permission);
    }

    @Test
    void testGetPermissionById() {
        PermissionDTO dto = new PermissionDTO();
        dto.setPermissionName("测试权限");
        dto.setPermissionCode("test:permission");
        dto.setDescription("测试描述");

        Long permissionId = permissionService.createPermission(dto);

        PermissionVO permissionVO = permissionService.getPermissionById(permissionId);
        assertNotNull(permissionVO);
        assertEquals("测试权限", permissionVO.getPermissionName());
        assertEquals("test:permission", permissionVO.getPermissionCode());
    }

    @Test
    void testGetPermissionPage() {
        for (int i = 1; i <= 5; i++) {
            PermissionDTO dto = new PermissionDTO();
            dto.setPermissionName("权限" + i);
            dto.setPermissionCode("permission:" + i);
            dto.setResourceType("api");
            permissionService.createPermission(dto);
        }

        Page<PermissionVO> page = permissionService.getPermissionPage(1L, 10L, null, null);
        assertNotNull(page);
        assertTrue(page.getTotal() >= 5);
    }

    @Test
    void testGetAllPermissions() {
        for (int i = 1; i <= 3; i++) {
            PermissionDTO dto = new PermissionDTO();
            dto.setPermissionName("权限" + i);
            dto.setPermissionCode("permission:" + i);
            permissionService.createPermission(dto);
        }

        List<PermissionVO> permissions = permissionService.getAllPermissions();
        assertNotNull(permissions);
        assertTrue(permissions.size() >= 3);
    }

    @Test
    void testGetPermissionByPermissionCode() {
        PermissionDTO dto = new PermissionDTO();
        dto.setPermissionName("测试权限");
        dto.setPermissionCode("test:permission");
        permissionService.createPermission(dto);

        Permission permission = permissionService.getPermissionByPermissionCode("test:permission");
        assertNotNull(permission);
        assertEquals("测试权限", permission.getPermissionName());
    }
}
