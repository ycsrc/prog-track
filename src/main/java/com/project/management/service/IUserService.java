package com.project.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.project.management.dto.AssignRoleDTO;
import com.project.management.dto.UserDTO;
import com.project.management.dto.UserUpdateDTO;
import com.project.management.entity.User;
import com.project.management.vo.UserVO;

/**
 * 用户服务接口
 */
public interface IUserService extends IService<User> {

    /**
     * 创建用户
     */
    Long createUser(UserDTO dto);

    /**
     * 更新用户
     */
    void updateUser(UserUpdateDTO dto);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 根据ID查询用户
     */
    UserVO getUserById(Long id);

    /**
     * 分页查询用户
     */
    Page<UserVO> getUserPage(Long current, Long size, String username, Integer status);

    /**
     * 为用户分配角色
     */
    void assignRoles(AssignRoleDTO dto);

    /**
     * 根据用户名查询用户
     */
    User getUserByUsername(String username);
}
