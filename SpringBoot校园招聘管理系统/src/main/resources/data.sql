-- 用户表
CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    name VARCHAR(50),
    role ENUM('student','company','admin') DEFAULT 'student',
    email VARCHAR(100),
    phone VARCHAR(20),
    avatar_url VARCHAR(255) COMMENT '头像URL',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 职位表
CREATE TABLE job (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL COMMENT '公司用户ID',
    title VARCHAR(100) NOT NULL COMMENT '职位名称',
    description TEXT COMMENT '职位描述',
    requirements TEXT COMMENT '职位要求',
    salary_min DECIMAL(10,2) COMMENT '最低薪资',
    salary_max DECIMAL(10,2) COMMENT '最高薪资',
    location VARCHAR(100) COMMENT '工作地点',
    work_type VARCHAR(20) COMMENT '工作类型(全职/兼职/实习)',
    status TINYINT DEFAULT 1 COMMENT '状态(1:发布 0:下架)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 简历表
CREATE TABLE resume (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL COMMENT '学生用户ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender VARCHAR(10) COMMENT '性别',
    birth_date DATE COMMENT '出生日期',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    education VARCHAR(50) COMMENT '学历',
    school VARCHAR(100) COMMENT '学校',
    major VARCHAR(100) COMMENT '专业',
    graduation_date DATE COMMENT '毕业时间',
    experience TEXT COMMENT '实习/工作经历',
    skills TEXT COMMENT '技能',
    self_introduction TEXT COMMENT '自我介绍',
    attachment_url VARCHAR(255) COMMENT '附件URL',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 申请表
CREATE TABLE application (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL COMMENT '学生用户ID',
    job_id BIGINT NOT NULL COMMENT '职位ID',
    resume_id BIGINT NOT NULL COMMENT '简历ID',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '申请状态(pending/approved/rejected/interviewed/offered)',
    apply_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    review_time DATETIME COMMENT '审核时间',
    remark TEXT COMMENT '备注',
    FOREIGN KEY (student_id) REFERENCES user(id),
    FOREIGN KEY (job_id) REFERENCES job(id),
    FOREIGN KEY (resume_id) REFERENCES resume(id),
    UNIQUE KEY uk_student_job (student_id, job_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================
-- 测试数据（增量，不清空原有数据）
-- 说明：
-- 1) 使用 INSERT IGNORE 避免重复执行时报错
-- 2) 覆盖管理员/企业/学生、岗位、简历、投递全流程
-- =========================

-- 用户测试数据（账号密码均为 123456）
INSERT IGNORE INTO user (username, password, name, role, email, phone, avatar_url, create_time) VALUES
('admin', '123456', '系统管理员', 'admin', 'admin@campus.com', '13800000001', NULL, NOW()),
('company1', '123456', '阿里招聘', 'company', 'hr-alibaba@campus.com', '13800000002', NULL, NOW()),
('company2', '123456', '腾讯招聘', 'company', 'hr-tencent@campus.com', '13800000003', NULL, NOW()),
('stu001', '123456', '张三', 'student', 'stu001@campus.com', '13800000004', NULL, NOW()),
('stu002', '123456', '李四', 'student', 'stu002@campus.com', '13800000005', NULL, NOW()),
('stu003', '123456', '王五', 'student', 'stu003@campus.com', '13800000006', NULL, NOW());

-- 岗位测试数据（确保岗位列表、岗位管理、统计有数据）
INSERT IGNORE INTO job (company_id, title, description, requirements, salary_min, salary_max, location, work_type, status, create_time, update_time)
SELECT u.id, 'Java后端开发实习生', '参与招聘系统后端接口开发与维护', '熟悉Java/SpringBoot/MySQL，良好编码习惯', 8, 12, '杭州', '实习', 1, NOW(), NOW()
FROM user u WHERE u.username = 'company1';

INSERT IGNORE INTO job (company_id, title, description, requirements, salary_min, salary_max, location, work_type, status, create_time, update_time)
SELECT u.id, '前端开发工程师', '负责Vue3前端页面开发与性能优化', '熟悉Vue3/TypeScript/Element Plus', 12, 20, '杭州', '全职', 1, NOW(), NOW()
FROM user u WHERE u.username = 'company1';

INSERT IGNORE INTO job (company_id, title, description, requirements, salary_min, salary_max, location, work_type, status, create_time, update_time)
SELECT u.id, '测试开发工程师', '负责自动化测试与质量平台建设', '熟悉Java或Python，了解CI/CD流程', 10, 18, '深圳', '全职', 1, NOW(), NOW()
FROM user u WHERE u.username = 'company2';

INSERT IGNORE INTO job (company_id, title, description, requirements, salary_min, salary_max, location, work_type, status, create_time, update_time)
SELECT u.id, '产品助理', '协助产品需求整理和原型设计', '沟通表达清晰，熟悉原型工具优先', 7, 10, '深圳', '实习', 1, NOW(), NOW()
FROM user u WHERE u.username = 'company2';

-- 简历测试数据（确保简历管理、投递弹窗有数据）
INSERT IGNORE INTO resume (student_id, name, gender, birth_date, phone, email, education, school, major, graduation_date, experience, skills, self_introduction, attachment_url, create_time, update_time)
SELECT u.id, '张三', '男', '2002-03-10', '13800000004', 'stu001@campus.com', '本科', 'XX大学', '软件工程', '2026-06-30',
       '在互联网公司实习3个月，负责后端接口开发', 'Java, SpringBoot, MySQL, Redis', '学习能力强，责任心强', NULL, NOW(), NOW()
FROM user u WHERE u.username = 'stu001';

INSERT IGNORE INTO resume (student_id, name, gender, birth_date, phone, email, education, school, major, graduation_date, experience, skills, self_introduction, attachment_url, create_time, update_time)
SELECT u.id, '李四', '女', '2001-11-20', '13800000005', 'stu002@campus.com', '本科', 'YY大学', '计算机科学与技术', '2025-06-30',
       '参与校园项目，负责前端开发与联调', 'Vue3, TypeScript, Axios, Element Plus', '注重用户体验，执行力强', NULL, NOW(), NOW()
FROM user u WHERE u.username = 'stu002';

INSERT IGNORE INTO resume (student_id, name, gender, birth_date, phone, email, education, school, major, graduation_date, experience, skills, self_introduction, attachment_url, create_time, update_time)
SELECT u.id, '王五', '男', '2002-08-15', '13800000006', 'stu003@campus.com', '本科', 'ZZ大学', '信息安全', '2026-06-30',
       '参与实验室安全项目，负责漏洞扫描脚本开发', 'Python, Linux, MySQL, 网络安全基础', '做事细致，善于问题排查', NULL, NOW(), NOW()
FROM user u WHERE u.username = 'stu003';

-- 投递测试数据（覆盖待处理/通过/拒绝/面试/录用状态）
INSERT IGNORE INTO application (student_id, job_id, resume_id, status, apply_time, review_time, remark)
SELECT s.id, j.id, r.id, 'pending', NOW(), NULL, NULL
FROM user s
JOIN resume r ON r.student_id = s.id
JOIN job j ON j.title = 'Java后端开发实习生'
WHERE s.username = 'stu001';

INSERT IGNORE INTO application (student_id, job_id, resume_id, status, apply_time, review_time, remark)
SELECT s.id, j.id, r.id, 'approved', NOW(), NOW(), '简历通过，等待面试安排'
FROM user s
JOIN resume r ON r.student_id = s.id
JOIN job j ON j.title = '前端开发工程师'
WHERE s.username = 'stu002';

INSERT IGNORE INTO application (student_id, job_id, resume_id, status, apply_time, review_time, remark)
SELECT s.id, j.id, r.id, 'rejected', NOW(), NOW(), '岗位匹配度不足'
FROM user s
JOIN resume r ON r.student_id = s.id
JOIN job j ON j.title = '测试开发工程师'
WHERE s.username = 'stu003';

INSERT IGNORE INTO application (student_id, job_id, resume_id, status, apply_time, review_time, remark)
SELECT s.id, j.id, r.id, 'interviewed', NOW(), NOW(), '已完成一面，等待结果'
FROM user s
JOIN resume r ON r.student_id = s.id
JOIN job j ON j.title = '产品助理'
WHERE s.username = 'stu001';

INSERT IGNORE INTO application (student_id, job_id, resume_id, status, apply_time, review_time, remark)
SELECT s.id, j.id, r.id, 'offered', NOW(), NOW(), '已发放 offer'
FROM user s
JOIN resume r ON r.student_id = s.id
JOIN job j ON j.title = '测试开发工程师'
WHERE s.username = 'stu002';

-- 招聘会表（用于招聘会管理页面）
CREATE TABLE IF NOT EXISTS job_fair (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL COMMENT '招聘会名称',
    fair_date DATE NOT NULL COMMENT '举办日期',
    location VARCHAR(200) NOT NULL COMMENT '举办地点',
    capacity INT DEFAULT 300 COMMENT '容量',
    company_count INT DEFAULT 0 COMMENT '参会企业数',
    status VARCHAR(20) DEFAULT 'draft' COMMENT '状态(draft/published)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 招聘会测试数据（避免重复插入）
INSERT INTO job_fair (name, fair_date, location, capacity, company_count, status, create_time, update_time)
SELECT '2026春季校园双选会', '2026-04-20', '体育馆A区', 5000, 120, 'published', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM job_fair WHERE name = '2026春季校园双选会');

INSERT INTO job_fair (name, fair_date, location, capacity, company_count, status, create_time, update_time)
SELECT '智能制造专场招聘会', '2026-05-08', '创新中心1层', 1200, 36, 'draft', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM job_fair WHERE name = '智能制造专场招聘会');

-- 补充更多岗位测试数据（避免重复插入）
INSERT INTO job (company_id, title, description, requirements, salary_min, salary_max, location, work_type, status, create_time, update_time)
SELECT u.id, '数据分析实习生', '协助构建招聘数据看板，输出可视化报表', '熟悉SQL，了解Python数据分析优先', 7, 10, '上海', '实习', 1, NOW(), NOW()
FROM user u
WHERE u.username = 'company1'
  AND NOT EXISTS (
      SELECT 1 FROM job j WHERE j.company_id = u.id AND j.title = '数据分析实习生'
  );

INSERT INTO job (company_id, title, description, requirements, salary_min, salary_max, location, work_type, status, create_time, update_time)
SELECT u.id, '运维开发工程师', '负责部署自动化与系统稳定性保障', '熟悉Linux、Shell、Docker、CI/CD', 13, 22, '北京', '全职', 1, NOW(), NOW()
FROM user u
WHERE u.username = 'company2'
  AND NOT EXISTS (
      SELECT 1 FROM job j WHERE j.company_id = u.id AND j.title = '运维开发工程师'
  );

