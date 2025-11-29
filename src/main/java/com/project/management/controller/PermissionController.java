package com.project.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.project.management.common.response.PageResult;
import com.project.management.common.response.Result;
import com.project.management.dto.PermissionDTO;
import com.project.management.dto.PermissionUpdateDTO;
import com.project.management.service.IPermissionService;
import com.project.management.vo.PermissionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 权限控制器
 */
@Api(tags = "权限管理")
@RestController
@RequestMapping("/permission")
@RequiredArgsConstructor
@Validated
public class PermissionController {

    private final IPermissionService permissionService;

    @ApiOperation("创建权限")
    @PostMapping
    public Result<Long> createPermission(@Validated @RequestBody PermissionDTO dto) {
        Long permissionId = permissionService.createPermission(dto);
        return Result.success("权限创建成功", permissionId);
    }

    @ApiOperation("更新权限")
    @PutMapping
    public Result<Void> updatePermission(@Validated @RequestBody PermissionUpdateDTO dto) {
        permissionService.updatePermission(dto);
        return Result.success("权限更新成功");
    }

    @ApiOperation("删除权限")
    @DeleteMapping("/{id}")
    public Result<Void> deletePermission(
            @ApiParam(value = "权限ID", required = true) @PathVariable @NotNull Long id) {
        permissionService.deletePermission(id);
        return Result.success("权限删除成功");
    }

    @ApiOperation("根据ID查询权限")
    @GetMapping("/{id}")
    public Result<PermissionVO> getPermissionById(
            @ApiParam(value = "权限ID", required = true) @PathVariable @NotNull Long id) {
        PermissionVO permissionVO = permissionService.getPermissionById(id);
        return Result.success(permissionVO);
    }

    @ApiOperation("分页查询权限")
    @GetMapping("/page")
    public Result<PageResult<PermissionVO>> getPermissionPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页记录数") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("权限名称") @RequestParam(required = false) String permissionName,
            @ApiParam("资源类型") @RequestParam(required = false) String resourceType) {
        Page<PermissionVO> page = permissionService.getPermissionPage(current, size, permissionName, resourceType);
        PageResult<PermissionVO> pageResult = new PageResult<>(
                page.getRecords(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize()
        );
        return Result.success(pageResult);
    }

    @ApiOperation("查询所有权限")
    @GetMapping("/all")
    public Result<List<PermissionVO>> getAllPermissions() {
        List<PermissionVO> permissions = permissionService.getAllPermissions();
        return Result.success(permissions);
    }

    @ApiOperation("根据用户ID查询权限列表")
    @GetMapping("/user/{userId}")
    public Result<List<PermissionVO>> getPermissionsByUserId(
            @ApiParam(value = "用户ID", required = true) @PathVariable @NotNull Long userId) {
        List<PermissionVO> permissions = permissionService.getPermissionsByUserId(userId);
        return Result.success(permissions);
    }
}
