package com.project.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.project.management.common.response.PageResult;
import com.project.management.common.response.Result;
import com.project.management.dto.AssignRoleDTO;
import com.project.management.dto.UserDTO;
import com.project.management.dto.UserUpdateDTO;
import com.project.management.service.IUserService;
import com.project.management.vo.UserVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;

/**
 * 用户控制器
 */
@Api(tags = "用户管理")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final IUserService userService;

    @ApiOperation("创建用户")
    @PostMapping
    public Result<Long> createUser(@Validated @RequestBody UserDTO dto) {
        Long userId = userService.createUser(dto);
        return Result.success("用户创建成功", userId);
    }

    @ApiOperation("更新用户")
    @PutMapping
    public Result<Void> updateUser(@Validated @RequestBody UserUpdateDTO dto) {
        userService.updateUser(dto);
        return Result.success("用户更新成功");
    }

    @ApiOperation("删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(
            @ApiParam(value = "用户ID", required = true) @PathVariable @NotNull Long id) {
        userService.deleteUser(id);
        return Result.success("用户删除成功");
    }

    @ApiOperation("根据ID查询用户")
    @GetMapping("/{id}")
    public Result<UserVO> getUserById(
            @ApiParam(value = "用户ID", required = true) @PathVariable @NotNull Long id) {
        UserVO userVO = userService.getUserById(id);
        return Result.success(userVO);
    }

    @ApiOperation("分页查询用户")
    @GetMapping("/page")
    public Result<PageResult<UserVO>> getUserPage(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页记录数") @RequestParam(defaultValue = "10") Long size,
            @ApiParam("用户名") @RequestParam(required = false) String username,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        Page<UserVO> page = userService.getUserPage(current, size, username, status);
        PageResult<UserVO> pageResult = new PageResult<>(
                page.getRecords(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize()
        );
        return Result.success(pageResult);
    }

    @ApiOperation("为用户分配角色")
    @PostMapping("/assign-roles")
    public Result<Void> assignRoles(@Validated @RequestBody AssignRoleDTO dto) {
        userService.assignRoles(dto);
        return Result.success("角色分配成功");
    }
}
