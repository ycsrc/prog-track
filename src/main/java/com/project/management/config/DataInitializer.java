package com.project.management.config;

import cn.hutool.crypto.digest.BCrypt;
import com.project.management.entity.Permission;
import com.project.management.entity.Role;
import com.project.management.entity.User;
import com.project.management.repository.PermissionRepository;
import com.project.management.repository.RoleRepository;
import com.project.management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashSet;

/**
 * 数据初始化器
 * 在应用启动时初始化测试数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.info("开始初始化测试数据...");

        if (userRepository.count() > 0) {
            log.info("数据已存在，跳过初始化");
            return;
        }

        // 初始化权限
        initPermissions();

        // 初始化角色
        initRoles();

        // 初始化用户
        initUsers();

        log.info("测试数据初始化完成！");
    }

    private void initPermissions() {
        log.info("初始化权限数据...");

        Permission[] permissions = {
            // 项目权限
            Permission.builder()
                .permissionCode("project:view")
                .permissionName("查看项目")
                .description("查看项目详情")
                .resourceType("PROJECT")
                .resourcePath("/api/project/view")
                .build(),
            Permission.builder()
                .permissionCode("project:list")
                .permissionName("项目列表")
                .description("查看项目列表")
                .resourceType("PROJECT")
                .resourcePath("/api/project/list")
                .build(),
            Permission.builder()
                .permissionCode("project:create")
                .permissionName("创建项目")
                .description("创建新项目")
                .resourceType("PROJECT")
                .resourcePath("/api/project/create")
                .build(),
            Permission.builder()
                .permissionCode("project:edit")
                .permissionName("编辑项目")
                .description("编辑项目信息")
                .resourceType("PROJECT")
                .resourcePath("/api/project/edit")
                .build(),
            Permission.builder()
                .permissionCode("project:delete")
                .permissionName("删除项目")
                .description("删除项目")
                .resourceType("PROJECT")
                .resourcePath("/api/project/delete")
                .build(),
            // 任务权限
            Permission.builder()
                .permissionCode("task:view")
                .permissionName("查看任务")
                .description("查看任务详情")
                .resourceType("TASK")
                .resourcePath("/api/task/view")
                .build(),
            Permission.builder()
                .permissionCode("task:create")
                .permissionName("创建任务")
                .description("创建新任务")
                .resourceType("TASK")
                .resourcePath("/api/task/create")
                .build(),
            Permission.builder()
                .permissionCode("task:edit")
                .permissionName("编辑任务")
                .description("编辑任务信息")
                .resourceType("TASK")
                .resourcePath("/api/task/edit")
                .build(),
            Permission.builder()
                .permissionCode("task:delete")
                .permissionName("删除任务")
                .description("删除任务")
                .resourceType("TASK")
                .resourcePath("/api/task/delete")
                .build(),
            // 用户管理权限
            Permission.builder()
                .permissionCode("user:view")
                .permissionName("查看用户")
                .description("查看用户信息")
                .resourceType("USER")
                .resourcePath("/api/user/view")
                .build(),
            Permission.builder()
                .permissionCode("user:manage")
                .permissionName("管理用户")
                .description("管理用户权限")
                .resourceType("USER")
                .resourcePath("/api/user/manage")
                .build()
        };

        for (Permission permission : permissions) {
            permissionRepository.save(permission);
        }

        log.info("权限数据初始化完成，共 {} 条", permissions.length);
    }

    private void initRoles() {
        log.info("初始化角色数据...");

        // BOSS角色 - 只能查看
        Role bossRole = Role.builder()
            .roleCode("BOSS")
            .roleName("老板")
            .description("企业决策层，只能查看项目概览和统计数据")
            .permissions(new HashSet<>(Arrays.asList(
                permissionRepository.findByPermissionCode("project:view").orElseThrow(),
                permissionRepository.findByPermissionCode("project:list").orElseThrow(),
                permissionRepository.findByPermissionCode("task:view").orElseThrow()
            )))
            .build();
        roleRepository.save(bossRole);

        // ADMIN角色 - 完整管理权限
        Role adminRole = Role.builder()
            .roleCode("ADMIN")
            .roleName("管理员")
            .description("项目执行层，拥有完整的项目管理权限")
            .permissions(new HashSet<>(permissionRepository.findAll()))
            .build();
        roleRepository.save(adminRole);

        log.info("角色数据初始化完成");
    }

    private void initUsers() {
        log.info("初始化用户数据...");

        // 创建BOSS用户
        User boss = User.builder()
            .username("boss")
            .password(BCrypt.hashpw("boss123", BCrypt.gensalt()))
            .nickname("老板")
            .email("boss@example.com")
            .phone("13800000001")
            .status("ACTIVE")
            .roles(new HashSet<>(Arrays.asList(
                roleRepository.findByRoleCode("BOSS").orElseThrow()
            )))
            .build();
        userRepository.save(boss);

        // 创建ADMIN用户
        User admin = User.builder()
            .username("admin")
            .password(BCrypt.hashpw("admin123", BCrypt.gensalt()))
            .nickname("管理员")
            .email("admin@example.com")
            .phone("13800000002")
            .status("ACTIVE")
            .roles(new HashSet<>(Arrays.asList(
                roleRepository.findByRoleCode("ADMIN").orElseThrow()
            )))
            .build();
        userRepository.save(admin);

        log.info("用户数据初始化完成");
        log.info("测试账号:");
        log.info("  老板账号 - 用户名: boss, 密码: boss123");
        log.info("  管理员账号 - 用户名: admin, 密码: admin123");
    }
}
