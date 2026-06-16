-- Carrer Briage / Career Bridge database initialization script.
-- Target: MySQL 8.x
-- Usage: Open this file in Navicat and run all statements.
-- This script recreates the database, tables, constraints, indexes, views, and demo data.

CREATE DATABASE IF NOT EXISTS carrer_briage_system
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE carrer_briage_system;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP VIEW IF EXISTS v_referral_application_detail;
DROP TABLE IF EXISTS career_consultation_record;
DROP TABLE IF EXISTS verify_code_record;
DROP TABLE IF EXISTS referral_application;
DROP TABLE IF EXISTS referral_batch;
DROP TABLE IF EXISTS enterprise_position;
DROP TABLE IF EXISTS alumni_referrer;
DROP TABLE IF EXISTS enterprise_company;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS internship_category;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE internship_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '实习方向ID',
  category_code VARCHAR(30) NOT NULL COMMENT '方向编码',
  category_name VARCHAR(80) NOT NULL COMMENT '方向名称',
  scene VARCHAR(120) DEFAULT NULL COMMENT '主要企业/岗位场景',
  description VARCHAR(500) DEFAULT NULL COMMENT '方向介绍',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序号',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_internship_category_code (category_code),
  KEY idx_internship_category_status_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='实习方向表';

CREATE TABLE student (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '学生ID',
  student_no VARCHAR(30) NOT NULL COMMENT '学生编号/学号',
  real_name VARCHAR(50) NOT NULL COMMENT '学生姓名',
  gender CHAR(1) NOT NULL DEFAULT 'U' COMMENT '性别：M男，F女，U未知',
  phone VARCHAR(20) NOT NULL COMMENT '手机号',
  email VARCHAR(120) DEFAULT NULL COMMENT '邮箱',
  college VARCHAR(100) DEFAULT NULL COMMENT '学院',
  major VARCHAR(100) DEFAULT NULL COMMENT '专业',
  grade VARCHAR(20) DEFAULT NULL COMMENT '年级',
  resume_url VARCHAR(300) DEFAULT NULL COMMENT '简历地址',
  skills VARCHAR(500) DEFAULT NULL COMMENT '技能标签',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1正常，0停用',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_student_no (student_no),
  UNIQUE KEY uk_student_phone (phone),
  KEY idx_student_real_name (real_name),
  KEY idx_student_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生信息表';

CREATE TABLE enterprise_company (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '企业ID',
  company_code VARCHAR(30) NOT NULL COMMENT '企业编码',
  company_name VARCHAR(120) NOT NULL COMMENT '企业名称',
  industry VARCHAR(80) DEFAULT NULL COMMENT '所属行业',
  city VARCHAR(80) DEFAULT NULL COMMENT '所在城市',
  company_scale VARCHAR(50) DEFAULT NULL COMMENT '企业规模',
  description VARCHAR(800) DEFAULT NULL COMMENT '企业介绍',
  official_website VARCHAR(200) DEFAULT NULL COMMENT '官网',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1合作中，0停用',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_enterprise_company_code (company_code),
  KEY idx_enterprise_company_name (company_name),
  KEY idx_enterprise_company_industry (industry),
  KEY idx_enterprise_company_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='校友企业表';

CREATE TABLE alumni_referrer (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '校友内推人ID',
  alumni_no VARCHAR(30) NOT NULL COMMENT '校友编号',
  real_name VARCHAR(50) NOT NULL COMMENT '校友姓名',
  company_id BIGINT NOT NULL COMMENT '所属企业ID',
  department VARCHAR(100) DEFAULT NULL COMMENT '所在部门',
  job_title VARCHAR(80) DEFAULT NULL COMMENT '当前职位',
  graduation_year INT DEFAULT NULL COMMENT '毕业年份',
  college VARCHAR(100) DEFAULT NULL COMMENT '毕业学院',
  phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  email VARCHAR(120) DEFAULT NULL COMMENT '邮箱',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1可内推，0停用',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_alumni_referrer_no (alumni_no),
  KEY idx_alumni_referrer_company (company_id),
  KEY idx_alumni_referrer_status (status),
  CONSTRAINT fk_alumni_referrer_company
    FOREIGN KEY (company_id) REFERENCES enterprise_company (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='校友内推人表';

CREATE TABLE enterprise_position (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '岗位ID',
  position_code VARCHAR(30) NOT NULL COMMENT '岗位编码',
  company_id BIGINT NOT NULL COMMENT '企业ID',
  category_id BIGINT NOT NULL COMMENT '实习方向ID',
  referrer_id BIGINT DEFAULT NULL COMMENT '校友内推人ID',
  position_name VARCHAR(100) NOT NULL COMMENT '岗位名称',
  work_city VARCHAR(80) DEFAULT NULL COMMENT '工作城市',
  work_mode VARCHAR(50) DEFAULT NULL COMMENT '实习方式：现场/远程/混合',
  education_requirement VARCHAR(100) DEFAULT NULL COMMENT '学历/年级要求',
  skill_requirement VARCHAR(800) DEFAULT NULL COMMENT '能力要求',
  position_description VARCHAR(1000) DEFAULT NULL COMMENT '岗位描述',
  referral_bonus DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '内推补贴或奖励金额',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1开放，0下线',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_enterprise_position_code (position_code),
  KEY idx_enterprise_position_company (company_id),
  KEY idx_enterprise_position_category (category_id),
  KEY idx_enterprise_position_referrer (referrer_id),
  KEY idx_enterprise_position_status (status),
  CONSTRAINT fk_enterprise_position_company
    FOREIGN KEY (company_id) REFERENCES enterprise_company (id),
  CONSTRAINT fk_enterprise_position_category
    FOREIGN KEY (category_id) REFERENCES internship_category (id),
  CONSTRAINT fk_enterprise_position_referrer
    FOREIGN KEY (referrer_id) REFERENCES alumni_referrer (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='企业实习岗位表';

CREATE TABLE referral_batch (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '内推批次ID',
  batch_no VARCHAR(40) NOT NULL COMMENT '批次编号',
  position_id BIGINT NOT NULL COMMENT '岗位ID',
  batch_date DATE NOT NULL COMMENT '批次日期',
  period VARCHAR(20) NOT NULL COMMENT '时段：AM上午，PM下午，EVENING晚上',
  start_time TIME NOT NULL COMMENT '开始时间',
  end_time TIME NOT NULL COMMENT '结束时间',
  total_quota INT NOT NULL COMMENT '总名额数',
  available_quota INT NOT NULL COMMENT '剩余名额数',
  channel VARCHAR(80) DEFAULT NULL COMMENT '沟通方式/投递渠道',
  deadline_time DATETIME DEFAULT NULL COMMENT '申请截止时间',
  status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT '状态：AVAILABLE可申请，FULL已满，CLOSED关闭',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_referral_batch_no (batch_no),
  UNIQUE KEY uk_referral_batch_position_date_period (position_id, batch_date, period),
  KEY idx_referral_batch_date_status (batch_date, status),
  CONSTRAINT fk_referral_batch_position
    FOREIGN KEY (position_id) REFERENCES enterprise_position (id),
  CONSTRAINT chk_referral_batch_quota
    CHECK (total_quota >= 0 AND available_quota >= 0 AND available_quota <= total_quota)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='内推批次表';

CREATE TABLE referral_application (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申请ID',
  application_no VARCHAR(40) NOT NULL COMMENT '申请编号',
  student_id BIGINT NOT NULL COMMENT '学生ID',
  category_id BIGINT NOT NULL COMMENT '实习方向ID',
  company_id BIGINT NOT NULL COMMENT '企业ID',
  position_id BIGINT NOT NULL COMMENT '岗位ID',
  batch_id BIGINT NOT NULL COMMENT '内推批次ID',
  application_date DATE NOT NULL COMMENT '申请日期',
  period VARCHAR(20) NOT NULL COMMENT '申请时段：AM/PM/EVENING',
  review_time TIME DEFAULT NULL COMMENT '建议沟通时间',
  queue_no INT DEFAULT NULL COMMENT '批次内申请序号',
  advantage_note VARCHAR(800) DEFAULT NULL COMMENT '个人优势/内推备注',
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING待筛选，REFERRED已内推，INTERVIEW面试中，OFFERED已录用，REJECTED未通过，CANCELLED已取消',
  audit_remark VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_referral_application_no (application_no),
  UNIQUE KEY uk_referral_application_batch_queue (batch_id, queue_no),
  KEY idx_referral_application_student_date (student_id, application_date),
  KEY idx_referral_application_position_date (position_id, application_date),
  KEY idx_referral_application_status (status),
  CONSTRAINT fk_referral_application_student
    FOREIGN KEY (student_id) REFERENCES student (id),
  CONSTRAINT fk_referral_application_category
    FOREIGN KEY (category_id) REFERENCES internship_category (id),
  CONSTRAINT fk_referral_application_company
    FOREIGN KEY (company_id) REFERENCES enterprise_company (id),
  CONSTRAINT fk_referral_application_position
    FOREIGN KEY (position_id) REFERENCES enterprise_position (id),
  CONSTRAINT fk_referral_application_batch
    FOREIGN KEY (batch_id) REFERENCES referral_batch (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='内推申请表';

CREATE TABLE verify_code_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '验证码记录ID',
  phone VARCHAR(20) NOT NULL COMMENT '手机号',
  code VARCHAR(10) DEFAULT NULL COMMENT '验证码',
  biz_type VARCHAR(30) NOT NULL DEFAULT 'LOGIN' COMMENT '业务类型：LOGIN登录，APPLICATION申请确认',
  request_id VARCHAR(80) DEFAULT NULL COMMENT '短信服务请求ID',
  send_status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS' COMMENT '发送状态：SUCCESS/FAIL',
  verify_result VARCHAR(20) DEFAULT NULL COMMENT '校验结果：PASS/FAIL',
  used TINYINT NOT NULL DEFAULT 0 COMMENT '是否已使用：1是，0否',
  expire_time DATETIME DEFAULT NULL COMMENT '过期时间',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_verify_code_phone_created (phone, created_at),
  KEY idx_verify_code_expire_time (expire_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='短信验证码记录表';

CREATE TABLE career_consultation_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '职业咨询记录ID',
  student_id BIGINT DEFAULT NULL COMMENT '学生ID，未登录时可为空',
  phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  question VARCHAR(1000) NOT NULL COMMENT '用户问题',
  answer TEXT DEFAULT NULL COMMENT '助手回复',
  model_name VARCHAR(100) DEFAULT NULL COMMENT '模型名称',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_career_consultation_student (student_id),
  KEY idx_career_consultation_phone_created (phone, created_at),
  CONSTRAINT fk_career_consultation_student
    FOREIGN KEY (student_id) REFERENCES student (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='职业咨询记录表';

INSERT INTO internship_category (id, category_code, category_name, scene, description, sort_order, status) VALUES
(1, 'CAT001', '互联网技术', '互联网/云计算企业', '面向后端、前端、测试开发、云平台等技术类实习岗位。', 1, 1),
(2, 'CAT002', '智能制造', '先进制造/新能源企业', '面向嵌入式、自动化、工艺工程、质量工程等岗位。', 2, 1),
(3, 'CAT003', '数据分析', '数据中台/商业分析团队', '面向数据分析、BI、算法助理、运营分析等岗位。', 3, 1),
(4, 'CAT004', '产品运营', '平台产品/用户运营团队', '面向产品助理、内容运营、用户增长、项目运营等岗位。', 4, 1),
(5, 'CAT005', '金融科技', '银行/证券/保险科技团队', '面向风控建模、金融系统开发、数据治理等岗位。', 5, 1),
(6, 'CAT006', '设计与体验', '交互设计/用户研究团队', '面向UI设计、交互设计、用户研究等岗位。', 6, 1);

INSERT INTO student (id, student_no, real_name, gender, phone, email, college, major, grade, resume_url, skills, status) VALUES
(1, '2022100101', '王小明', 'M', '13800000001', 'wangxm@example.com', '计算机学院', '软件工程', '2022级', 'https://example.com/resume/wangxm.pdf', 'Java,Spring Boot,MySQL', 1),
(2, '2022100202', '李婷婷', 'F', '13800000002', 'litingting@example.com', '经济管理学院', '信息管理与信息系统', '2022级', 'https://example.com/resume/ltt.pdf', 'SQL,Excel,数据分析', 1),
(3, '2021100303', '张伟', 'M', '13800000003', 'zhangwei@example.com', '电子信息学院', '物联网工程', '2021级', 'https://example.com/resume/zw.pdf', 'C,STM32,嵌入式', 1),
(4, '2022100404', '赵敏', 'F', '13800000004', 'zhaomin@example.com', '艺术设计学院', '数字媒体艺术', '2022级', 'https://example.com/resume/zm.pdf', 'Figma,交互设计,用户研究', 1),
(5, '2021100505', '陈晨', 'M', '13800000005', 'chenchen@example.com', '机械工程学院', '自动化', '2021级', 'https://example.com/resume/cc.pdf', '自动化,PLC,质量工程', 1),
(6, '2022100606', '刘佳', 'F', '13800000006', 'liujia@example.com', '计算机学院', '数据科学与大数据技术', '2022级', 'https://example.com/resume/lj.pdf', 'Python,SQL,可视化', 1);

INSERT INTO enterprise_company (id, company_code, company_name, industry, city, company_scale, description, official_website, status) VALUES
(1, 'COM001', '字节跳动', '互联网', '北京', '10000人以上', '内容平台与互联网技术公司，开放后端、算法、客户端等实习岗位。', 'https://www.bytedance.com', 1),
(2, 'COM002', '阿里云', '云计算', '杭州', '10000人以上', '云计算与企业数字化服务平台，开放前端、后端、产品等岗位。', 'https://www.aliyun.com', 1),
(3, 'COM003', '腾讯云', '云计算', '深圳', '10000人以上', '云服务与企业协作平台，适合测试开发、云平台开发方向。', 'https://cloud.tencent.com', 1),
(4, 'COM004', '宁德时代', '新能源', '宁德', '10000人以上', '新能源动力电池企业，开放嵌入式、工艺、质量方向实习。', 'https://www.catl.com', 1),
(5, 'COM005', '京东零售', '电子商务', '北京', '10000人以上', '电商与供应链平台，开放产品运营、用户增长、数据分析岗位。', 'https://www.jd.com', 1),
(6, 'COM006', '平安科技', '金融科技', '上海', '5000-10000人', '金融科技公司，开放风控数据、金融系统、数据治理相关岗位。', 'https://tech.pingan.com', 1),
(7, 'COM007', '蔚来汽车', '智能汽车', '上海', '10000人以上', '智能电动汽车企业，开放用户体验、产品、智能座舱方向岗位。', 'https://www.nio.cn', 1);

INSERT INTO alumni_referrer (id, alumni_no, real_name, company_id, department, job_title, graduation_year, college, phone, email, status) VALUES
(1, 'ALU2018001', '周航', 1, '商业化技术部', '后端开发工程师', 2018, '计算机学院', '13900001001', 'zhouhang@example.com', 1),
(2, 'ALU2019002', '林悦', 2, '云产品体验部', '前端工程师', 2019, '计算机学院', '13900001002', 'linyue@example.com', 1),
(3, 'ALU2020003', '孙强', 4, '控制软件部', '嵌入式工程师', 2020, '电子信息学院', '13900001003', 'sunqiang@example.com', 1),
(4, 'ALU2017004', '陈露', 5, '用户运营部', '产品运营经理', 2017, '经济管理学院', '13900001004', 'chenlu@example.com', 1),
(5, 'ALU2016005', '吴昊', 6, '风控数据部', '数据分析师', 2016, '计算机学院', '13900001005', 'wuhao@example.com', 1),
(6, 'ALU2021006', '高倩', 7, '用户体验部', '交互设计师', 2021, '艺术设计学院', '13900001006', 'gaoqian@example.com', 1);

INSERT INTO enterprise_position (
  id, position_code, company_id, category_id, referrer_id, position_name,
  work_city, work_mode, education_requirement, skill_requirement,
  position_description, referral_bonus, status
) VALUES
(1, 'POS001', 1, 1, 1, 'Java 后端开发实习生', '北京', '现场/混合', '本科大三及以上', 'Java、Spring Boot、MySQL，熟悉接口设计和基础算法', '参与内容平台服务端模块开发、接口联调和基础性能优化。', 300.00, 1),
(2, 'POS002', 2, 1, 2, '前端开发实习生', '杭州', '现场/远程', '本科大二及以上', 'Vue/React、TypeScript、组件化开发，具备良好工程化意识', '参与云产品控制台页面开发与用户体验优化。', 300.00, 1),
(3, 'POS003', 3, 1, NULL, '测试开发实习生', '深圳', '现场', '本科大三及以上', 'Python、接口测试、自动化测试，了解CI流程优先', '参与云服务质量保障、自动化测试脚本和测试平台建设。', 200.00, 1),
(4, 'POS004', 4, 2, 3, '嵌入式软件实习生', '宁德', '现场', '本科大三及以上', 'C语言、单片机、通信协议，熟悉Keil或STM32优先', '参与新能源控制器基础软件开发与调试。', 200.00, 1),
(5, 'POS005', 5, 4, 4, '产品运营实习生', '北京', '混合', '本科大二及以上', '用户调研、数据复盘、活动运营，有电商项目经验优先', '协助业务活动策划、用户行为分析和产品需求整理。', 150.00, 1),
(6, 'POS006', 6, 5, 5, '金融数据分析实习生', '上海', '现场/远程', '本科大三及以上', 'SQL、Python、统计分析，了解金融业务或风控模型优先', '参与业务数据看板、指标体系建设和风险策略分析。', 250.00, 1),
(7, 'POS007', 7, 6, 6, '用户体验设计实习生', '上海', '混合', '本科大二及以上', 'Figma、交互原型、用户访谈，有作品集优先', '参与智能座舱和移动端产品体验设计。', 200.00, 1);

INSERT INTO referral_batch (
  id, batch_no, position_id, batch_date, period, start_time, end_time,
  total_quota, available_quota, channel, deadline_time, status
) VALUES
(1, 'BAT20260616001', 1, '2026-06-16', 'AM', '09:00:00', '11:30:00', 8, 6, '校友微信群', '2026-06-16 08:30:00', 'AVAILABLE'),
(2, 'BAT20260616002', 1, '2026-06-16', 'PM', '14:00:00', '17:00:00', 8, 7, '线上简历评估', '2026-06-16 13:30:00', 'AVAILABLE'),
(3, 'BAT20260617001', 2, '2026-06-17', 'AM', '09:00:00', '11:30:00', 6, 5, '钉钉沟通', '2026-06-17 08:30:00', 'AVAILABLE'),
(4, 'BAT20260617002', 3, '2026-06-17', 'PM', '14:00:00', '17:00:00', 5, 4, '腾讯会议', '2026-06-17 13:30:00', 'AVAILABLE'),
(5, 'BAT20260618001', 4, '2026-06-18', 'AM', '09:00:00', '11:30:00', 6, 5, '学院就业办', '2026-06-18 08:30:00', 'AVAILABLE'),
(6, 'BAT20260619001', 5, '2026-06-19', 'AM', '09:00:00', '11:30:00', 10, 9, '校友企业群', '2026-06-19 08:30:00', 'AVAILABLE'),
(7, 'BAT20260619002', 6, '2026-06-19', 'PM', '14:00:00', '17:00:00', 6, 5, '线上测评', '2026-06-19 13:30:00', 'AVAILABLE'),
(8, 'BAT20260620001', 7, '2026-06-20', 'AM', '09:00:00', '11:30:00', 5, 5, '作品集邮箱', '2026-06-20 08:30:00', 'AVAILABLE');

INSERT INTO referral_application (
  id, application_no, student_id, category_id, company_id, position_id, batch_id,
  application_date, period, review_time, queue_no, advantage_note, status, audit_remark
) VALUES
(1, 'CB202606160001', 1, 1, 1, 1, 1, '2026-06-16', 'AM', '09:00:00', 1, '熟悉Spring Boot和MySQL，完成过校园二手交易平台后端项目，希望校友协助优化简历。', 'REFERRED', '已推送给校友周航'),
(2, 'CB202606160002', 2, 1, 1, 1, 1, '2026-06-16', 'AM', '09:10:00', 2, '有Java课程设计经历，计划投递后端开发岗位，需确认岗位匹配度。', 'PENDING', NULL),
(3, 'CB202606160003', 3, 1, 1, 1, 2, '2026-06-16', 'PM', '14:00:00', 1, '有接口测试和Linux基础，希望积累服务端项目经验。', 'REFERRED', '建议补充项目压测说明'),
(4, 'CB202606170001', 4, 6, 7, 7, 8, '2026-06-20', 'AM', '09:00:00', 1, '已准备移动端作品集，希望校友给出交互设计岗位修改建议。', 'PENDING', NULL),
(5, 'CB202606180001', 5, 2, 4, 4, 5, '2026-06-18', 'AM', '09:00:00', 1, '熟悉STM32和串口通信，参与过烟雾报警器课程项目。', 'CANCELLED', '学生改投其他批次'),
(6, 'CB202606190001', 6, 5, 6, 6, 7, '2026-06-19', 'PM', '14:00:00', 1, '完成Python数据分析课程项目，具备SQL基础，想申请金融数据分析实习。', 'INTERVIEW', '已进入线上测评');

INSERT INTO verify_code_record (phone, code, biz_type, request_id, send_status, verify_result, used, expire_time) VALUES
('13800000001', '123456', 'LOGIN', 'REQ-DEMO-001', 'SUCCESS', 'PASS', 1, DATE_SUB(NOW(), INTERVAL 1 DAY)),
('13800000002', '654321', 'LOGIN', 'REQ-DEMO-002', 'SUCCESS', NULL, 0, DATE_ADD(NOW(), INTERVAL 5 MINUTE)),
('13800000003', '888888', 'APPLICATION', 'REQ-DEMO-003', 'SUCCESS', NULL, 0, DATE_ADD(NOW(), INTERVAL 10 MINUTE)),
('13800000009', NULL, 'LOGIN', 'REQ-DEMO-004', 'FAIL', 'FAIL', 0, DATE_SUB(NOW(), INTERVAL 10 MINUTE));

INSERT INTO career_consultation_record (student_id, phone, question, answer, model_name) VALUES
(1, '13800000001', '互联网技术方向有哪些岗位？', '当前开放字节跳动Java后端、阿里云前端和腾讯云测试开发等岗位，建议根据项目经历选择匹配岗位。', 'database-assistant'),
(6, '13800000006', '我适合申请金融数据分析实习吗？', '如果具备SQL、Python和统计分析基础，可以优先关注平安科技金融数据分析实习，并准备数据分析项目说明。', 'database-assistant');

CREATE VIEW v_referral_application_detail AS
SELECT
  a.id,
  a.application_no,
  s.student_no,
  s.real_name AS student_name,
  s.phone AS student_phone,
  s.college,
  s.major,
  c.category_name,
  co.company_name,
  p.position_name,
  ar.real_name AS referrer_name,
  a.application_date,
  a.period,
  a.review_time,
  a.queue_no,
  a.advantage_note,
  a.status,
  a.audit_remark,
  a.created_at
FROM referral_application a
JOIN student s ON a.student_id = s.id
JOIN internship_category c ON a.category_id = c.id
JOIN enterprise_company co ON a.company_id = co.id
JOIN enterprise_position p ON a.position_id = p.id
LEFT JOIN alumni_referrer ar ON p.referrer_id = ar.id
JOIN referral_batch b ON a.batch_id = b.id;

-- Useful verification queries:
-- SELECT * FROM internship_category ORDER BY sort_order;
-- SELECT * FROM enterprise_company ORDER BY id;
-- SELECT * FROM enterprise_position WHERE status = 1 ORDER BY category_id, id;
-- SELECT * FROM referral_batch WHERE batch_date >= '2026-06-16' AND status = 'AVAILABLE';
-- SELECT * FROM v_referral_application_detail ORDER BY application_date DESC, review_time DESC;
