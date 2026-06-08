package com.example.recruitment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.recruitment.entity.Application;
import com.example.recruitment.entity.Job;
import com.example.recruitment.entity.User;
import com.example.recruitment.mapper.ApplicationMapper;
import com.example.recruitment.mapper.JobMapper;
import com.example.recruitment.mapper.ResumeMapper;
import com.example.recruitment.mapper.UserMapper;
import com.example.recruitment.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 * 实现用户相关的业务逻辑
 * 
 * @author system
 */
@Service
public class UserServiceImpl implements UserService {

    /** 用户数据访问层 */
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ApplicationMapper applicationMapper;

    @Autowired
    private JobMapper jobMapper;

    @Autowired
    private ResumeMapper resumeMapper;

    /**
     * 根据用户名查找用户
     * 
     * @param username 用户名
     * @return 用户对象，如果不存在则返回null
     */
    @Override
    public User findByUsername(String username) {
        // 构建查询条件：用户名等于指定值
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        
        // 执行查询，返回单个用户对象
        return userMapper.selectOne(queryWrapper);
    }

    /**
     * 根据邮箱查找用户
     * 
     * @param email 邮箱
     * @return 用户对象，如果不存在则返回null
     */
    @Override
    public User findByEmail(String email) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("email", email);
        return userMapper.selectOne(queryWrapper);
    }

    /**
     * 保存用户（注册）
     * 
     * @param user 用户对象
     * @return 是否保存成功
     */
    @Override
    public boolean saveUser(User user) {
        return userMapper.insert(user) > 0;
    }

    /**
     * 列出用户，可选角色与关键字过滤
     */
    @Override
    public java.util.List<User> listUsers(String role, String keyword) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (role != null && !role.isEmpty()) {
            wrapper.eq("role", role);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("username", keyword)
                    .or().like("name", keyword)
                    .or().like("email", keyword));
        }
        wrapper.orderByDesc("create_time");
        return userMapper.selectList(wrapper);
    }

    /**
     * 更新用户角色
     */
    @Override
    public boolean updateUserRole(Long userId, User.Role role) {
        if (userId == null || role == null) {
            return false;
        }
        User update = new User();
        update.setId(userId);
        update.setRole(role);
        return userMapper.updateById(update) > 0;
    }

    /**
     * 删除用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteUser(Long userId) {
        if (userId == null) {
            return false;
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }

        if (user.getRole() == User.Role.student) {
            QueryWrapper<Application> appWrapper = new QueryWrapper<>();
            appWrapper.eq("student_id", userId);
            applicationMapper.delete(appWrapper);

            QueryWrapper<com.example.recruitment.entity.Resume> resumeWrapper = new QueryWrapper<>();
            resumeWrapper.eq("student_id", userId);
            resumeMapper.delete(resumeWrapper);
        } else if (user.getRole() == User.Role.company) {
            QueryWrapper<Job> jobWrapper = new QueryWrapper<>();
            jobWrapper.eq("company_id", userId);
            List<Job> jobs = jobMapper.selectList(jobWrapper);
            if (!jobs.isEmpty()) {
                List<Long> jobIds = jobs.stream().map(Job::getId).collect(Collectors.toList());
                QueryWrapper<Application> appWrapper = new QueryWrapper<>();
                appWrapper.in("job_id", jobIds);
                applicationMapper.delete(appWrapper);
                jobMapper.delete(jobWrapper);
            }
        }

        return userMapper.deleteById(userId) > 0;
    }

    /**
     * 更新用户基础信息
     */
    @Override
    public boolean updateUser(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }
        return userMapper.updateById(user) > 0;
    }
}

