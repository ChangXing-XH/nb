package com.example.recruitment.service;

import com.example.recruitment.entity.User;

/**
 * 用户服务接口
 * 提供用户相关的业务逻辑方法
 * 
 * @author system
 */
public interface UserService {
    /**
     * 根据用户名查找用户
     * 
     * @param username 用户名
     * @return 用户对象，如果不存在则返回null
     */
    User findByUsername(String username);

    /**
     * 根据邮箱查找用户
     * 
     * @param email 邮箱
     * @return 用户对象，如果不存在则返回null
     */
    User findByEmail(String email);

    /**
     * 保存用户（注册）
     * 
     * @param user 用户对象
     * @return 是否保存成功
     */
    boolean saveUser(User user);

    /**
     * 列出用户，可选角色与关键字过滤
     *
     * @param role     角色过滤
     * @param keyword  关键词（用户名/姓名/邮箱模糊匹配）
     * @return 用户列表
     */
    java.util.List<User> listUsers(String role, String keyword);

    /**
     * 更新用户角色
     *
     * @param userId 用户ID
     * @param role   新角色
     * @return 是否更新成功
     */
    boolean updateUserRole(Long userId, User.Role role);

    /**
     * 删除用户
     *
     * @param userId 用户ID
     * @return 是否删除成功
     */
    boolean deleteUser(Long userId);

    /**
     * 更新用户基础信息
     *
     * @param user 用户对象（需包含id）
     * @return 是否更新成功
     */
    boolean updateUser(User user);
}

