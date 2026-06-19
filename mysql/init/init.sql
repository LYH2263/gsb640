-- 高效教学管理平台数据库初始化脚本
-- 兼容 MySQL 5.7

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `gender` tinyint(1) DEFAULT '1' COMMENT '性别 1男 2女',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态 0禁用 1正常',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除 0否 1是',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 角色表
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态 0禁用 1正常',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ----------------------------
-- 用户角色关联表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ----------------------------
-- 权限表
-- ----------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `parent_id` bigint(20) DEFAULT '0' COMMENT '父ID',
  `name` varchar(50) NOT NULL COMMENT '权限名称',
  `path` varchar(255) DEFAULT NULL COMMENT '路由路径',
  `component` varchar(255) DEFAULT NULL COMMENT '组件路径',
  `perms` varchar(100) DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `type` tinyint(1) DEFAULT '1' COMMENT '类型 1菜单 2按钮',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- ----------------------------
-- 角色权限关联表
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `permission_id` bigint(20) NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ----------------------------
-- 科目表
-- ----------------------------
DROP TABLE IF EXISTS `tb_subject`;
CREATE TABLE `tb_subject` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '科目ID',
  `name` varchar(50) NOT NULL COMMENT '科目名称',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科目表';

-- ----------------------------
-- 题目表
-- ----------------------------
DROP TABLE IF EXISTS `tb_question`;
CREATE TABLE `tb_question` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '题目ID',
  `subject_id` bigint(20) NOT NULL COMMENT '科目ID',
  `teacher_id` bigint(20) NOT NULL COMMENT '创建教师ID',
  `type` tinyint(1) NOT NULL COMMENT '题型 1单选 2多选 3判断 4填空',
  `content` text NOT NULL COMMENT '题目内容',
  `options` text COMMENT '选项JSON',
  `answer` varchar(500) NOT NULL COMMENT '答案',
  `analysis` text COMMENT '解析',
  `difficulty` tinyint(1) DEFAULT '1' COMMENT '难度 1简单 2中等 3困难',
  `score` int(11) DEFAULT '5' COMMENT '默认分值',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_teacher_id` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- ----------------------------
-- 考试表
-- ----------------------------
DROP TABLE IF EXISTS `tb_exam`;
CREATE TABLE `tb_exam` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '考试ID',
  `name` varchar(100) NOT NULL COMMENT '考试名称',
  `subject_id` bigint(20) NOT NULL COMMENT '科目ID',
  `teacher_id` bigint(20) NOT NULL COMMENT '创建教师ID',
  `total_score` int(11) DEFAULT '100' COMMENT '总分',
  `pass_score` int(11) DEFAULT '60' COMMENT '及格分',
  `duration` int(11) NOT NULL COMMENT '考试时长(分钟)',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` tinyint(1) DEFAULT '0' COMMENT '状态 0草稿 1已发布',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_teacher_id` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试表';

-- ----------------------------
-- 考试题目关联表
-- ----------------------------
DROP TABLE IF EXISTS `tb_exam_question`;
CREATE TABLE `tb_exam_question` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `exam_id` bigint(20) NOT NULL COMMENT '考试ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `score` int(11) NOT NULL COMMENT '分值',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  PRIMARY KEY (`id`),
  KEY `idx_exam_id` (`exam_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试题目关联表';

-- ----------------------------
-- 考试记录表
-- ----------------------------
DROP TABLE IF EXISTS `tb_exam_record`;
CREATE TABLE `tb_exam_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `exam_id` bigint(20) NOT NULL COMMENT '考试ID',
  `student_id` bigint(20) NOT NULL COMMENT '学生ID',
  `score` int(11) DEFAULT NULL COMMENT '得分',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态 1进行中 2已完成',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `submit_time` datetime DEFAULT NULL COMMENT '提交时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_exam_id` (`exam_id`),
  KEY `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试记录表';

-- ----------------------------
-- 答题详情表
-- ----------------------------
DROP TABLE IF EXISTS `tb_answer_detail`;
CREATE TABLE `tb_answer_detail` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `record_id` bigint(20) NOT NULL COMMENT '考试记录ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `answer` varchar(500) DEFAULT NULL COMMENT '学生答案',
  `score` int(11) DEFAULT '0' COMMENT '得分',
  `is_correct` tinyint(1) DEFAULT '0' COMMENT '是否正确',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_record_id` (`record_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题详情表';

-- ----------------------------
-- 练习记录表
-- ----------------------------
DROP TABLE IF EXISTS `tb_practice_record`;
CREATE TABLE `tb_practice_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `student_id` bigint(20) NOT NULL COMMENT '学生ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `answer` varchar(500) DEFAULT NULL COMMENT '学生答案',
  `is_correct` tinyint(1) DEFAULT '0' COMMENT '是否正确',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='练习记录表';

-- ----------------------------
-- 错题本表
-- ----------------------------
DROP TABLE IF EXISTS `tb_wrong_question`;
CREATE TABLE `tb_wrong_question` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `student_id` bigint(20) NOT NULL COMMENT '学生ID',
  `question_id` bigint(20) NOT NULL COMMENT '题目ID',
  `wrong_count` int(11) DEFAULT '1' COMMENT '错误次数',
  `last_answer` varchar(500) DEFAULT NULL COMMENT '最后一次答案',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='错题本表';

-- ----------------------------
-- 讨论表
-- ----------------------------
DROP TABLE IF EXISTS `tb_discussion`;
CREATE TABLE `tb_discussion` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '讨论ID',
  `user_id` bigint(20) NOT NULL COMMENT '发布用户ID',
  `subject_id` bigint(20) DEFAULT NULL COMMENT '科目ID',
  `title` varchar(200) NOT NULL COMMENT '标题',
  `content` text NOT NULL COMMENT '内容',
  `view_count` int(11) DEFAULT '0' COMMENT '浏览次数',
  `reply_count` int(11) DEFAULT '0' COMMENT '回复数',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_subject_id` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论表';

-- ----------------------------
-- 讨论回复表
-- ----------------------------
DROP TABLE IF EXISTS `tb_discussion_reply`;
CREATE TABLE `tb_discussion_reply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `discussion_id` bigint(20) NOT NULL COMMENT '讨论ID',
  `user_id` bigint(20) NOT NULL COMMENT '回复用户ID',
  `parent_id` bigint(20) DEFAULT NULL COMMENT '父回复ID',
  `content` text NOT NULL COMMENT '回复内容',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_discussion_id` (`discussion_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论回复表';

-- ----------------------------
-- 资源表
-- ----------------------------
DROP TABLE IF EXISTS `tb_resource`;
CREATE TABLE `tb_resource` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '资源ID',
  `teacher_id` bigint(20) NOT NULL COMMENT '上传教师ID',
  `subject_id` bigint(20) DEFAULT NULL COMMENT '科目ID',
  `title` varchar(200) NOT NULL COMMENT '资源标题',
  `description` text COMMENT '描述',
  `type` varchar(20) DEFAULT 'doc' COMMENT '类型 doc/video/link',
  `url` varchar(500) NOT NULL COMMENT '资源链接',
  `download_count` int(11) DEFAULT '0' COMMENT '下载次数',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_teacher_id` (`teacher_id`),
  KEY `idx_subject_id` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源表';

-- ----------------------------
-- 初始化数据
-- ----------------------------

-- 角色数据
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `description`) VALUES
(1, '学生', 'student', '学生角色'),
(2, '教师', 'teacher', '教师角色'),
(3, '管理员', 'admin', '管理员角色');

-- 用户数据 (密码都是123456)
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `email`, `phone`, `gender`, `status`) VALUES
(1, 'admin', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGM/TEZyj1J6', '系统管理员', 'admin@example.com', '13800000001', 1, 1),
(2, 'teacher', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGM/TEZyj1J6', '张老师', 'teacher@example.com', '13800000002', 1, 1),
(3, 'student', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGM/TEZyj1J6', '李同学', 'student@example.com', '13800000003', 1, 1);

-- 用户角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 3),
(2, 2),
(3, 1);

-- 权限数据
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `path`, `perms`, `type`, `sort`, `status`) VALUES
(1, 0, '系统管理', '/admin', 'system', 1, 1, 1),
(2, 0, '题库管理', '/teacher/questions', 'question', 1, 2, 1),
(3, 0, '考试管理', '/teacher/exams', 'exam', 1, 3, 1),
(4, 0, '在线考试', '/student/exams', 'student:exam', 1, 4, 1),
(5, 0, '日常练习', '/student/practice', 'student:practice', 1, 5, 1),
(6, 0, '互动讨论', '/discussion', 'discussion', 1, 6, 1);

-- 角色权限关联
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(1, 4), (1, 5), (1, 6),
(2, 2), (2, 3), (2, 6),
(3, 1);

-- 科目数据
INSERT INTO `tb_subject` (`id`, `name`, `description`, `sort`, `status`) VALUES
(1, '高等数学', '大学高等数学课程', 1, 1),
(2, '大学英语', '大学英语课程', 2, 1),
(3, '计算机基础', '计算机基础知识', 3, 1),
(4, '数据结构', '数据结构与算法', 4, 1);

-- 题目数据
INSERT INTO `tb_question` (`id`, `subject_id`, `teacher_id`, `type`, `content`, `options`, `answer`, `analysis`, `difficulty`, `score`, `status`) VALUES
(1, 1, 2, 1, '函数 f(x) = x^2 在 x = 0 处的导数是多少？', '["0", "1", "2", "不存在"]', 'A', '根据导数定义，f''(x) = 2x，所以 f''(0) = 0', 1, 5, 1),
(2, 1, 2, 1, '下列哪个是 sin(x) 的导数？', '["cos(x)", "-cos(x)", "sin(x)", "-sin(x)"]', 'A', 'sin(x) 的导数是 cos(x)', 1, 5, 1),
(3, 1, 2, 3, '∫x dx = x^2/2 + C', NULL, 'T', '这是正确的不定积分公式', 1, 5, 1),
(4, 2, 2, 1, 'What is the past tense of "go"?', '["goed", "went", "gone", "going"]', 'B', '"go"的过去式是"went"', 1, 5, 1),
(5, 2, 2, 2, 'Which of the following are auxiliary verbs?', '["is", "run", "have", "walk"]', 'AC', '"is"和"have"是助动词', 2, 10, 1),
(6, 3, 2, 1, '1KB 等于多少字节？', '["100", "1000", "1024", "2048"]', 'C', '1KB = 1024字节', 1, 5, 1),
(7, 3, 2, 3, 'CPU是计算机的核心部件', NULL, 'T', 'CPU（中央处理器）是计算机的核心部件', 1, 5, 1),
(8, 4, 2, 1, '下列哪种排序算法的平均时间复杂度为 O(nlogn)？', '["冒泡排序", "快速排序", "选择排序", "插入排序"]', 'B', '快速排序的平均时间复杂度为 O(nlogn)', 2, 5, 1),
(9, 4, 2, 1, '栈的特点是？', '["先进先出", "先进后出", "随机存取", "顺序存取"]', 'B', '栈是先进后出（LIFO）的数据结构', 1, 5, 1),
(10, 4, 2, 3, '二叉树的前序遍历顺序是：根-左-右', NULL, 'T', '前序遍历确实是先访问根节点，再访问左子树，最后访问右子树', 1, 5, 1);

SET FOREIGN_KEY_CHECKS = 1;
