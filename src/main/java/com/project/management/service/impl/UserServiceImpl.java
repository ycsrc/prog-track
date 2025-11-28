package com.project.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.project.management.common.exception.BusinessException;
import com.project.management.common.response.ResultCode;
import com.project.management.converter.RoleConverter;
import com.project.management.converter.UserConverter;
import com.project.management.dto.AssignRoleDTO;
import com.project.management.dto.UserDTO;
import com.project.management.dto.UserUpdateDTO;
import com.project.management.entity.Role;
import com.project.management.entity.User;
import com.project.management.entity.UserRole;
import com.project.management.mapper.RoleMapper;
import com.project.management.mapper.UserMapper;
import com.project.management.mapper.UserRoleMapper;
import com.project.management.service.IUserService;
import com.project.management.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createUser(UserDTO dto) {
        User existUser = userMapper.selectByUsername(dto.getUsername());
        if (existUser != null) {
            throw new BusinessException(ResultCode.USERNAME_EXIST);
        }

        User user = UserConverter.INSTANCE.toEntity(dto);
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        userMapper.insert(user);
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserUpdateDTO dto) {
        User user = userMapper.selectById(dto.getId());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        UserConverter.INSTANCE.updateEntity(dto, user);
        userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        userMapper.deleteById(id);
        userRoleMapper.deleteByUserId(id);
    }

    @Override
    public UserVO getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        UserVO userVO = UserConverter.INSTANCE.toVO(user);
        
        List<Role> roles = roleMapper.selectByUserId(id);
        userVO.setRoles(RoleConverter.INSTANCE.toVOList(roles));

        return userVO;
    }

    @Override
    public Page<UserVO> getUserPage(Long current, Long size, String username, Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(username)) {
            wrapper.like(User::getUsername, username);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> page = new Page<>(current, size);
        page = userMapper.selectPage(page, wrapper);

        Page<UserVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<UserVO> voList = UserConverter.INSTANCE.toVOList(page.getRecords());
        
        voList.forEach(userVO -> {
            List<Role> roles = roleMapper.selectByUserId(userVO.getId());
            userVO.setRoles(RoleConverter.INSTANCE.toVOList(roles));
        });
        
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(AssignRoleDTO dto) {
        User user = userMapper.selectById(dto.getUserId());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        userRoleMapper.deleteByUserId(dto.getUserId());

        List<UserRole> userRoles = dto.getRoleIds().stream().map(roleId -> {
            UserRole userRole = new UserRole();
            userRole.setUserId(dto.getUserId());
            userRole.setRoleId(roleId);
            userRole.setCreateTime(LocalDateTime.now());
            return userRole;
        }).collect(Collectors.toList());

        userRoles.forEach(userRoleMapper::insert);
    }

    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
}
