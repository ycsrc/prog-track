package com.project.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.project.management.common.response.PageResult;
import com.project.management.common.response.Result;
import com.project.management.dto.AssignPermissionDTO;
import com.project.management.dto.RoleDTO;
import com.project.management.dto.RoleUpdateDTO;
import com.project.management.service.IRoleService;
import com.project.management.vo.RoleVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 角色控制器
 */
@Api(tags = "角色管理")
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
@Validated
public class RoleController {

    private final IRoleService roleService;

    @ApiOperation("创建角色")
    @PostMapping
    public Result<Long> createRole(@Validated @RequestBody RoleDTO dto) {
        Long roleId = roleService.createRole(dto);
        return Result.success("角色创建成功", roleId);
    }

    @ApiOperation("更新角色")
    @PutMapping
    public Result<Void> updateRole(@Validated @RequestBody RoleUpdateDTO dto) {
        roleService.updateRole(dto);
        return Result.success("角色更新成功");
    }

    @ApiOperation("删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> deleteRole(
            @ApiParam(value = "角色ID", required = true) @PathVariable @NotNull Long id) {
        roleService.deleteRole(id);
        return Result.success("角色删除成功");
    }

    @ApiOperation("根据ID查询角色")
    @GetMapping("/{id}")
    public Result<RoleVO> getRoleById(
            @ApiParam(value = "角色ID", required = true) @PathVariable @NotNull Long id) {
        RoleVO roleVO = roleService.getRoleById(id);
        return Result.success(roleVO);
    }

    @ApiOperation("分页查询角色")
    @GetMapping("/page")
    public Result<PageResult<RoleVO>> getRolePage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页记录数") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("角色名称") @RequestParam(required = false) String roleName,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        Page<RoleVO> page = roleService.getRolePage(current, size, roleName, status);
        PageResult<RoleVO> pageResult = new PageResult<>(
                page.getRecords(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize()
        );
        return Result.success(pageResult);
    }

    @ApiOperation("查询所有角色")
    @GetMapping("/all")
    public Result<List<RoleVO>> getAllRoles() {
        List<RoleVO> roles = roleService.getAllRoles();
        return Result.success(roles);
    }

    @ApiOperation("为角色分配权限")
    @PostMapping("/assign-permissions")
    public Result<Void> assignPermissions(@Validated @RequestBody AssignPermissionDTO dto) {
        roleService.assignPermissions(dto);
        return Result.success("权限分配成功");
    }
}
