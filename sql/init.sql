-- ============================================================
-- 在线课程学习平台 数据库初始化脚本
-- 数据库名: online_learning
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `online_learning` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `online_learning`;

-- ============================================================
-- 1. 角色表
-- ============================================================
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `name` varchar(50) NOT NULL COMMENT '角色名称',
  `code` varchar(50) NOT NULL COMMENT '角色编码',
  `description` varchar(200) DEFAULT NULL COMMENT '角色描述',
  `status` tinyint DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB COMMENT='角色表';

-- ============================================================
-- 2. 菜单表
-- ============================================================
DROP TABLE IF EXISTS `menu`;
CREATE TABLE `menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint DEFAULT 0 COMMENT '父菜单ID，0表示顶级',
  `name` varchar(50) NOT NULL COMMENT '菜单名称',
  `path` varchar(200) DEFAULT NULL COMMENT '路由路径',
  `component` varchar(200) DEFAULT NULL COMMENT '组件路径',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `sort_order` int DEFAULT 0 COMMENT '排序号',
  `type` tinyint DEFAULT 1 COMMENT '类型 1-目录 2-菜单',
  `visible` tinyint DEFAULT 1 COMMENT '是否可见 0-隐藏 1-显示',
  `status` tinyint DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='菜单表';

-- ============================================================
-- 3. 角色菜单关联表
-- ============================================================
DROP TABLE IF EXISTS `role_menu`;
CREATE TABLE `role_menu` (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`, `menu_id`)
) ENGINE=InnoDB COMMENT='角色菜单关联表';

-- ============================================================
-- 4. 用户表
-- ============================================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码(MD5加密)',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像路径',
  `gender` tinyint DEFAULT 0 COMMENT '性别 0-未知 1-男 2-女',
  `role_id` bigint DEFAULT NULL COMMENT '角色ID',
  `status` tinyint DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB COMMENT='用户表';

-- ============================================================
-- 5. 课程分类表
-- ============================================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `sort_order` int DEFAULT 0 COMMENT '排序号',
  `status` tinyint DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='课程分类表';

-- ============================================================
-- 6. 课程表
-- ============================================================
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '课程ID',
  `title` varchar(200) NOT NULL COMMENT '课程标题',
  `cover` varchar(255) DEFAULT NULL COMMENT '课程封面',
  `description` text COMMENT '课程描述',
  `category_id` bigint DEFAULT NULL COMMENT '分类ID',
  `teacher_id` bigint DEFAULT NULL COMMENT '教师ID',
  `status` tinyint DEFAULT 0 COMMENT '状态 0-草稿 1-已发布 2-已下架',
  `student_count` int DEFAULT 0 COMMENT '学习人数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='课程表';

-- ============================================================
-- 7. 课程选修记录表
-- ============================================================
DROP TABLE IF EXISTS `course_enrollment`;
CREATE TABLE `course_enrollment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_course` (`user_id`, `course_id`)
) ENGINE=InnoDB COMMENT='课程选修记录表';

-- ============================================================
-- 8. 章节表
-- ============================================================
DROP TABLE IF EXISTS `chapter`;
CREATE TABLE `chapter` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '章节ID',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `title` varchar(200) NOT NULL COMMENT '章节标题',
  `sort_order` int DEFAULT 0 COMMENT '排序号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='章节表';

-- ============================================================
-- 9. 视频表
-- ============================================================
DROP TABLE IF EXISTS `video`;
CREATE TABLE `video` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '视频ID',
  `chapter_id` bigint NOT NULL COMMENT '章节ID',
  `title` varchar(200) NOT NULL COMMENT '视频标题',
  `url` varchar(500) NOT NULL COMMENT '视频文件路径',
  `duration` int DEFAULT 0 COMMENT '视频时长(秒)',
  `sort_order` int DEFAULT 0 COMMENT '排序号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='视频表';

-- ============================================================
-- 10. 弹幕表
-- ============================================================
DROP TABLE IF EXISTS `danmaku`;
CREATE TABLE `danmaku` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '弹幕ID',
  `video_id` bigint NOT NULL COMMENT '视频ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `content` varchar(200) NOT NULL COMMENT '弹幕内容',
  `video_time` double NOT NULL COMMENT '视频时间点(秒)',
  `color` varchar(20) DEFAULT '#FFFFFF' COMMENT '弹幕颜色',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_video_id` (`video_id`)
) ENGINE=InnoDB COMMENT='弹幕表';

-- ============================================================
-- 11. 视频关联测试题表
-- ============================================================
DROP TABLE IF EXISTS `video_quiz`;
CREATE TABLE `video_quiz` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '测试题ID',
  `video_id` bigint NOT NULL COMMENT '视频ID',
  `trigger_time` int NOT NULL COMMENT '触发时间点(秒)',
  `question` text NOT NULL COMMENT '题目内容',
  `type` tinyint DEFAULT 1 COMMENT '题目类型 1-单选 2-多选 3-判断',
  `options` text COMMENT '选项(JSON格式)',
  `answer` varchar(50) NOT NULL COMMENT '正确答案',
  `explanation` text COMMENT '答案解析',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_video_id` (`video_id`)
) ENGINE=InnoDB COMMENT='视频关联测试题表';

-- ============================================================
-- 12. 答题记录表
-- ============================================================
DROP TABLE IF EXISTS `quiz_answer_log`;
CREATE TABLE `quiz_answer_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `quiz_id` bigint NOT NULL COMMENT '测试题ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `video_id` bigint NOT NULL COMMENT '视频ID',
  `selected_answer` varchar(50) DEFAULT NULL COMMENT '所选答案',
  `is_correct` tinyint DEFAULT 0 COMMENT '是否正确 0-错误 1-正确',
  `attempt_count` int DEFAULT 1 COMMENT '尝试次数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='答题记录表';

-- ============================================================
-- 13. 练习题表
-- ============================================================
DROP TABLE IF EXISTS `exercise`;
CREATE TABLE `exercise` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '练习题ID',
  `chapter_id` bigint NOT NULL COMMENT '章节ID',
  `type` tinyint DEFAULT 1 COMMENT '题型 1-单选 2-多选 3-判断 4-填空',
  `question` text NOT NULL COMMENT '题目内容',
  `options` text COMMENT '选项(JSON格式)',
  `answer` varchar(200) NOT NULL COMMENT '正确答案',
  `explanation` text COMMENT '答案解析',
  `sort_order` int DEFAULT 0 COMMENT '排序号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='练习题表';

-- ============================================================
-- 14. 练习记录表
-- ============================================================
DROP TABLE IF EXISTS `exercise_record`;
CREATE TABLE `exercise_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `exercise_id` bigint NOT NULL COMMENT '练习题ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `selected_answer` varchar(200) DEFAULT NULL COMMENT '所选答案',
  `is_correct` tinyint DEFAULT 0 COMMENT '是否正确 0-错误 1-正确',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='练习记录表';

-- ============================================================
-- 15. 考试表
-- ============================================================
DROP TABLE IF EXISTS `exam`;
CREATE TABLE `exam` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '考试ID',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `title` varchar(200) NOT NULL COMMENT '考试标题',
  `duration` int NOT NULL COMMENT '考试时长(分钟)',
  `total_score` int DEFAULT 100 COMMENT '总分',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `status` tinyint DEFAULT 0 COMMENT '状态 0-未开始 1-进行中 2-已结束',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='考试表';

-- ============================================================
-- 16. 考试题目表
-- ============================================================
DROP TABLE IF EXISTS `exam_question`;
CREATE TABLE `exam_question` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '题目ID',
  `exam_id` bigint NOT NULL COMMENT '考试ID',
  `type` tinyint DEFAULT 1 COMMENT '题型 1-单选 2-多选 3-判断',
  `question` text NOT NULL COMMENT '题目内容',
  `options` text COMMENT '选项(JSON格式)',
  `answer` varchar(200) NOT NULL COMMENT '正确答案',
  `score` int DEFAULT 5 COMMENT '分值',
  `sort_order` int DEFAULT 0 COMMENT '排序号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='考试题目表';

-- ============================================================
-- 17. 考试记录表
-- ============================================================
DROP TABLE IF EXISTS `exam_record`;
CREATE TABLE `exam_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `exam_id` bigint NOT NULL COMMENT '考试ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `score` int DEFAULT 0 COMMENT '总得分',
  `objective_score` int DEFAULT 0 COMMENT '客观题得分',
  `subjective_score` int DEFAULT 0 COMMENT '主观题得分',
  `answers` text COMMENT '答案(JSON格式)',
  `comment` varchar(500) DEFAULT NULL COMMENT '教师评语',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `submit_time` datetime DEFAULT NULL COMMENT '提交时间',
  `status` tinyint DEFAULT 0 COMMENT '状态 0-进行中 1-已完成(已批改) 2-待批改(含主观题)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='考试记录表';

-- ============================================================
-- 18. 学习进度表
-- ============================================================
DROP TABLE IF EXISTS `learning_progress`;
CREATE TABLE `learning_progress` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `video_id` bigint NOT NULL COMMENT '视频ID',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `last_position` int DEFAULT 0 COMMENT '最后观看位置(秒)',
  `is_completed` tinyint DEFAULT 0 COMMENT '是否完成 0-未完成 1-已完成',
  `total_duration` int DEFAULT 0 COMMENT '总观看时长(秒)',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_video` (`user_id`, `video_id`)
) ENGINE=InnoDB COMMENT='学习进度表';

-- ============================================================
-- 19. 讲义表
-- ============================================================
DROP TABLE IF EXISTS `lecture_note`;
CREATE TABLE `lecture_note` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '讲义ID',
  `chapter_id` bigint NOT NULL COMMENT '章节ID',
  `title` varchar(200) NOT NULL COMMENT '讲义标题',
  `file_url` varchar(500) DEFAULT NULL COMMENT '文件路径',
  `file_type` varchar(20) DEFAULT NULL COMMENT '文件类型',
  `file_size` bigint DEFAULT 0 COMMENT '文件大小(字节)',
  `download_count` int DEFAULT 0 COMMENT '下载次数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='讲义表';

-- ============================================================
-- 20. 实验资源表
-- ============================================================
DROP TABLE IF EXISTS `experiment`;
CREATE TABLE `experiment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '实验ID',
  `chapter_id` bigint NOT NULL COMMENT '章节ID',
  `title` varchar(200) NOT NULL COMMENT '实验标题',
  `description` text COMMENT '实验描述',
  `file_url` varchar(500) DEFAULT NULL COMMENT '文件路径',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='实验资源表';

-- ============================================================
-- 21. 轮播图表
-- ============================================================
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
  `title` varchar(200) DEFAULT NULL COMMENT '标题',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `image_url` varchar(500) DEFAULT NULL COMMENT '图片路径',
  `link_url` varchar(500) DEFAULT NULL COMMENT '链接地址',
  `bg_color` varchar(20) DEFAULT NULL COMMENT '背景颜色',
  `sort_order` int DEFAULT 0 COMMENT '排序号',
  `status` tinyint DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='轮播图表';

-- ============================================================
-- 22. 题库表
-- ============================================================
DROP TABLE IF EXISTS `question_bank`;
CREATE TABLE `question_bank` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '题目ID',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `type` tinyint DEFAULT 1 COMMENT '题型 1-单选 2-多选 3-判断 4-填空 5-简答',
  `question` text NOT NULL COMMENT '题目内容',
  `options` text COMMENT '选项(JSON格式)',
  `answer` text COMMENT '正确答案',
  `explanation` text COMMENT '答案解析',
  `score` int DEFAULT 5 COMMENT '默认分值',
  `difficulty` tinyint DEFAULT 1 COMMENT '难度 1-简单 2-中等 3-困难',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_course_id` (`course_id`)
) ENGINE=InnoDB COMMENT='题库表';


-- ============================================================
-- ==================== 初始化数据 ============================
-- ============================================================

-- ============================================================
-- 角色数据
-- ============================================================
INSERT INTO `role` (`id`, `name`, `code`, `description`, `status`, `create_time`) VALUES
(1, '管理员', 'admin', '系统管理员，拥有所有权限', 1, '2025-09-01 09:00:00'),
(2, '教师', 'teacher', '教师角色，管理课程与教学', 1, '2025-09-01 09:00:00'),
(3, '学生', 'student', '学生角色，学习课程', 1, '2025-09-01 09:00:00');

-- ============================================================
-- 菜单数据
-- ============================================================
INSERT INTO `menu` (`id`, `parent_id`, `name`, `path`, `component`, `icon`, `sort_order`, `type`, `visible`, `status`, `create_time`) VALUES
-- 仪表盘
(1, 0, '仪表盘', '/dashboard', 'Dashboard', 'Odometer', 1, 2, 1, 1, '2025-09-01 10:00:00'),
-- 系统管理目录
(2, 0, '系统管理', '/system', NULL, 'Setting', 2, 1, 1, 1, '2025-09-01 10:00:00'),
(3, 2, '用户管理', '/system/user', 'system/UserManage', 'User', 1, 2, 1, 1, '2025-09-01 10:00:00'),
(4, 2, '角色管理', '/system/role', 'system/RoleManage', 'UserFilled', 2, 2, 1, 1, '2025-09-01 10:00:00'),
(5, 2, '菜单管理', '/system/menu', 'system/MenuManage', 'Menu', 3, 2, 0, 1, '2025-09-01 10:00:00'),
-- 课程管理目录
(6, 0, '课程管理', '/course-manage', NULL, 'Reading', 3, 1, 1, 1, '2025-09-01 10:00:00'),
(7, 6, '分类管理', '/course-manage/category', 'course/CategoryManage', 'Files', 1, 2, 1, 1, '2025-09-01 10:00:00'),
(8, 6, '课程列表', '/course-manage/list', 'course/CourseManage', 'Notebook', 2, 2, 1, 1, '2025-09-01 10:00:00'),
(9, 6, '章节管理', '/course-manage/chapter', 'course/ChapterManage', 'Document', 3, 2, 1, 1, '2025-09-01 10:00:00'),
(10, 6, '视频管理', '/course-manage/video', 'course/VideoManage', 'VideoCamera', 4, 2, 1, 1, '2025-09-01 10:00:00'),
-- 教学互动目录
(11, 0, '教学互动', '/interaction', NULL, 'ChatDotRound', 4, 1, 1, 1, '2025-09-01 10:00:00'),
(12, 11, '弹幕管理', '/interaction/danmaku', 'interaction/DanmakuManage', 'Comment', 1, 2, 1, 1, '2025-09-01 10:00:00'),
(13, 11, '视频测试题', '/interaction/quiz', 'interaction/VideoQuizManage', 'QuestionFilled', 2, 2, 1, 1, '2025-09-01 10:00:00'),
-- 练习考试目录
(14, 0, '练习考试', '/exam-manage', NULL, 'EditPen', 5, 1, 1, 1, '2025-09-01 10:00:00'),
(15, 14, '练习题管理', '/exam-manage/exercise', 'exam/ExerciseManage', 'List', 1, 2, 1, 1, '2025-09-01 10:00:00'),
(16, 14, '考试管理', '/exam-manage/exam', 'exam/ExamManage', 'Timer', 2, 2, 1, 1, '2025-09-01 10:00:00'),
-- 资源管理目录
(17, 0, '资源管理', '/resource', NULL, 'FolderOpened', 6, 1, 1, 1, '2025-09-01 10:00:00'),
(18, 17, '讲义管理', '/resource/lecture', 'resource/LectureManage', 'DocumentCopy', 1, 2, 1, 1, '2025-09-01 10:00:00'),
(19, 17, '实验资源', '/resource/experiment', 'resource/ExperimentManage', 'Cpu', 2, 2, 1, 1, '2025-09-01 10:00:00'),
-- 学习数据目录
(20, 0, '学习数据', '/learning', NULL, 'DataLine', 7, 1, 1, 1, '2025-09-01 10:00:00'),
(21, 20, '学习进度', '/learning/progress', 'learning/ProgressManage', 'TrendCharts', 1, 2, 1, 1, '2025-09-01 10:00:00'),
-- 试题库菜单
(22, 14, '试题库', '/exam-manage/question-bank', 'exam/QuestionBankManage', 'Collection', 3, 2, 1, 1, '2025-09-01 10:00:00'),
-- 考试批改菜单
(23, 14, '考试批改', '/exam-manage/grading', 'exam/ExamGradingManage', 'Checked', 4, 2, 1, 1, '2025-09-01 10:00:00'),
-- 轮播图管理菜单
(24, 2, '轮播图管理', '/system/banner', 'system/BannerManage', 'Picture', 4, 2, 1, 1, '2025-09-01 10:00:00');

-- ============================================================
-- 角色菜单关联 - 管理员拥有所有菜单
-- ============================================================
INSERT INTO `role_menu` (`role_id`, `menu_id`) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),
(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18),(1,19),(1,20),(1,21),
(1,22),(1,23),(1,24);

-- 教师角色菜单
INSERT INTO `role_menu` (`role_id`, `menu_id`) VALUES
(2,1),(2,6),(2,7),(2,8),(2,9),(2,10),(2,11),(2,12),(2,13),(2,14),(2,15),(2,16),(2,17),(2,18),(2,19),(2,20),(2,21),
(2,22),(2,23);

-- 学生角色菜单(仅仪表盘和学习数据)
INSERT INTO `role_menu` (`role_id`, `menu_id`) VALUES
(3,1),(3,20),(3,21);

-- ============================================================
-- 用户数据 (密码均为123456的MD5: e10adc3949ba59abbe56e057f20f883e)
-- ============================================================
INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `email`, `phone`, `gender`, `role_id`, `status`, `create_time`) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 'admin@learning.com', '13800000001', 1, 1, 1, '2025-09-01 08:30:00'),
(2, 'teacher1', 'e10adc3949ba59abbe56e057f20f883e', '张老师', 'zhang@learning.com', '13800000002', 1, 2, 1, '2025-09-05 10:15:00'),
(3, 'teacher2', 'e10adc3949ba59abbe56e057f20f883e', '李老师', 'li@learning.com', '13800000003', 2, 2, 1, '2025-09-10 14:20:00'),
(4, 'teacher3', 'e10adc3949ba59abbe56e057f20f883e', '王老师', 'wang@learning.com', '13800000004', 1, 2, 1, '2025-10-02 09:00:00'),
(5, 'student1', 'e10adc3949ba59abbe56e057f20f883e', '陈同学', 'chen@student.com', '13900000001', 1, 3, 1, '2025-09-15 16:30:00'),
(6, 'student2', 'e10adc3949ba59abbe56e057f20f883e', '刘同学', 'liu@student.com', '13900000002', 2, 3, 1, '2025-09-20 08:45:00'),
(7, 'student3', 'e10adc3949ba59abbe56e057f20f883e', '赵同学', 'zhao@student.com', '13900000003', 1, 3, 1, '2025-10-08 11:00:00'),
(8, 'student4', 'e10adc3949ba59abbe56e057f20f883e', '孙同学', 'sun@student.com', '13900000004', 2, 3, 1, '2025-10-15 13:20:00'),
(9, 'student5', 'e10adc3949ba59abbe56e057f20f883e', '周同学', 'zhou@student.com', '13900000005', 1, 3, 1, '2025-11-01 09:10:00'),
(10, 'student6', 'e10adc3949ba59abbe56e057f20f883e', '吴同学', 'wu@student.com', '13900000006', 2, 3, 1, '2025-11-12 15:40:00'),
(11, 'student7', 'e10adc3949ba59abbe56e057f20f883e', '郑同学', 'zheng@student.com', '13900000007', 1, 3, 1, '2025-12-03 10:00:00'),
(12, 'student8', 'e10adc3949ba59abbe56e057f20f883e', '钱同学', 'qian@student.com', '13900000008', 2, 3, 1, '2026-01-08 08:30:00');

-- ============================================================
-- 课程分类数据
-- ============================================================
INSERT INTO `category` (`id`, `name`, `sort_order`, `status`, `create_time`) VALUES
(1, '计算机科学', 1, 1, '2025-09-01 09:00:00'),
(2, '人工智能', 2, 1, '2025-09-01 09:00:00'),
(3, '前端开发', 3, 1, '2025-09-05 10:00:00'),
(4, '后端开发', 4, 1, '2025-09-05 10:00:00'),
(5, '数据库技术', 5, 1, '2025-09-10 14:00:00'),
(6, '移动开发', 6, 1, '2025-10-01 09:00:00'),
(7, '网络安全', 7, 1, '2025-10-15 11:00:00');

-- ============================================================
-- 课程数据
-- ============================================================
INSERT INTO `course` (`id`, `title`, `cover`, `description`, `category_id`, `teacher_id`, `status`, `student_count`, `create_time`) VALUES
(1, 'Java程序设计基础', NULL, 'Java语言入门到精通，涵盖面向对象编程、集合框架、多线程、IO流等核心知识点。适合零基础学生学习。', 1, 2, 1, 45, '2025-09-15 09:00:00'),
(2, 'Python数据分析实战', NULL, '使用Python进行数据分析，学习NumPy、Pandas、Matplotlib等工具库，实战处理真实数据集。', 2, 3, 1, 38, '2025-09-28 10:30:00'),
(3, 'Vue.js前端开发', NULL, '系统学习Vue3框架，包括组合式API、路由、状态管理、组件化开发等内容。', 3, 2, 1, 52, '2025-10-10 14:00:00'),
(4, 'Spring Boot后端开发', NULL, '深入学习Spring Boot框架，掌握RESTful API设计、MyBatis集成、安全认证等企业级开发技术。', 4, 4, 1, 41, '2025-10-25 08:45:00'),
(5, 'MySQL数据库原理', NULL, '学习关系型数据库原理，掌握SQL语法、索引优化、事务管理、存储过程等核心技术。', 5, 3, 1, 33, '2025-11-05 11:00:00'),
(6, '机器学习入门', NULL, '从零开始学习机器学习算法，包括线性回归、决策树、SVM、神经网络等经典算法。', 2, 4, 0, 0, '2025-12-01 09:30:00');

-- ============================================================
-- 章节数据
-- ============================================================
INSERT INTO `chapter` (`id`, `course_id`, `title`, `sort_order`, `create_time`) VALUES
-- Java课程章节
(1, 1, '第一章 Java概述与环境搭建', 1, '2025-09-16 09:00:00'),
(2, 1, '第二章 数据类型与运算符', 2, '2025-09-18 10:00:00'),
(3, 1, '第三章 面向对象编程', 3, '2025-09-22 11:00:00'),
(4, 1, '第四章 集合框架', 4, '2025-09-28 14:00:00'),
-- Python课程章节
(5, 2, '第一章 Python基础语法', 1, '2025-09-30 09:00:00'),
(6, 2, '第二章 NumPy数组操作', 2, '2025-10-05 10:00:00'),
(7, 2, '第三章 Pandas数据处理', 3, '2025-10-12 11:00:00'),
-- Vue课程章节
(8, 3, '第一章 Vue3入门', 1, '2025-10-11 09:00:00'),
(9, 3, '第二章 组合式API', 2, '2025-10-18 10:00:00'),
(10, 3, '第三章 Vue Router路由', 3, '2025-10-25 14:00:00'),
-- Spring Boot课程章节
(11, 4, '第一章 Spring Boot概述', 1, '2025-10-26 09:00:00'),
(12, 4, '第二章 RESTful API设计', 2, '2025-11-02 10:00:00'),
(13, 4, '第三章 MyBatis数据访问', 3, '2025-11-10 11:00:00'),
-- MySQL课程章节
(14, 5, '第一章 数据库基础', 1, '2025-11-06 09:00:00'),
(15, 5, '第二章 SQL语法进阶', 2, '2025-11-15 10:00:00'),
(16, 5, '第三章 索引与优化', 3, '2025-11-22 14:00:00');

-- ============================================================
-- 视频数据
-- ============================================================
INSERT INTO `video` (`id`, `chapter_id`, `title`, `url`, `duration`, `sort_order`, `create_time`) VALUES
-- Java课程视频
(1, 1, 'Java发展历史与特点', '/videos/java_ch1_01.mp4', 1200, 1, '2025-09-16 10:00:00'),
(2, 1, 'JDK安装与环境配置', '/videos/java_ch1_02.mp4', 900, 2, '2025-09-16 11:00:00'),
(3, 2, '基本数据类型详解', '/videos/java_ch2_01.mp4', 1500, 1, '2025-09-19 09:00:00'),
(4, 2, '运算符与表达式', '/videos/java_ch2_02.mp4', 1100, 2, '2025-09-19 10:30:00'),
(5, 3, '类与对象', '/videos/java_ch3_01.mp4', 1800, 1, '2025-09-23 09:00:00'),
(6, 3, '继承与多态', '/videos/java_ch3_02.mp4', 1600, 2, '2025-09-24 10:00:00'),
-- Python课程视频
(7, 5, 'Python环境搭建', '/videos/python_ch1_01.mp4', 800, 1, '2025-10-01 09:00:00'),
(8, 5, '变量与数据类型', '/videos/python_ch1_02.mp4', 1000, 2, '2025-10-01 10:30:00'),
(9, 6, 'NumPy数组创建', '/videos/python_ch2_01.mp4', 1300, 1, '2025-10-06 09:00:00'),
(10, 7, 'Pandas DataFrame操作', '/videos/python_ch3_01.mp4', 1700, 1, '2025-10-13 09:00:00'),
-- Vue课程视频
(11, 8, 'Vue3项目创建', '/videos/vue_ch1_01.mp4', 900, 1, '2025-10-12 09:00:00'),
(12, 8, '模板语法', '/videos/vue_ch1_02.mp4', 1200, 2, '2025-10-12 10:30:00'),
(13, 9, 'ref与reactive', '/videos/vue_ch2_01.mp4', 1400, 1, '2025-10-19 09:00:00'),
(14, 10, '路由配置与导航', '/videos/vue_ch3_01.mp4', 1100, 1, '2025-10-26 09:00:00'),
-- Spring Boot课程视频
(15, 11, 'Spring Boot快速入门', '/videos/sb_ch1_01.mp4', 1000, 1, '2025-10-27 09:00:00'),
(16, 12, 'RESTful接口设计', '/videos/sb_ch2_01.mp4', 1500, 1, '2025-11-03 09:00:00'),
(17, 13, 'MyBatis基础配置', '/videos/sb_ch3_01.mp4', 1300, 1, '2025-11-11 09:00:00'),
-- MySQL课程视频
(18, 14, '数据库基本概念', '/videos/mysql_ch1_01.mp4', 1100, 1, '2025-11-07 09:00:00'),
(19, 15, '高级查询语法', '/videos/mysql_ch2_01.mp4', 1600, 1, '2025-11-16 09:00:00'),
(20, 16, '索引原理与创建', '/videos/mysql_ch3_01.mp4', 1400, 1, '2025-11-23 09:00:00');

-- ============================================================
-- 弹幕数据(分布在不同日期)
-- ============================================================
INSERT INTO `danmaku` (`video_id`, `user_id`, `content`, `video_time`, `color`, `create_time`) VALUES
(1, 5, '讲得真好，终于理解Java了', 120.5, '#FFFFFF', '2025-10-01 10:02:00'),
(1, 6, '这个知识点很重要', 180.3, '#00FF00', '2025-10-02 14:15:00'),
(1, 7, 'Java是世界上最好的语言吗？', 300.0, '#FFFFFF', '2025-10-05 09:30:00'),
(1, 8, '前排打卡', 10.0, '#FF0000', '2025-10-08 16:20:00'),
(1, 9, '老师讲得很详细', 500.0, '#FFFFFF', '2025-10-12 11:00:00'),
(3, 5, '基本类型终于搞明白了', 200.0, '#FFFFFF', '2025-10-15 09:10:00'),
(3, 6, 'int和Integer的区别记住了', 450.5, '#00FF00', '2025-10-18 13:40:00'),
(3, 10, '这部分需要多练习', 800.0, '#FFFFFF', '2025-10-22 10:30:00'),
(5, 5, '面向对象是Java的核心', 100.0, '#FFFFFF', '2025-10-28 09:00:00'),
(5, 7, '类和对象的关系搞清楚了', 350.0, '#FFFFFF', '2025-11-02 14:20:00'),
(5, 9, '封装继承多态！', 600.0, '#FF0000', '2025-11-05 11:15:00'),
(7, 6, 'Python太好学了', 50.0, '#FFFFFF', '2025-11-10 09:30:00'),
(7, 8, '环境搭建遇到问题了', 200.0, '#FFFFFF', '2025-11-12 15:00:00'),
(11, 5, 'Vue3比Vue2好用多了', 100.0, '#00FF00', '2025-11-20 10:00:00'),
(11, 9, '前端框架真好玩', 300.0, '#FFFFFF', '2025-11-25 14:30:00'),
(11, 10, '打卡学习Vue', 5.0, '#FFFFFF', '2025-12-01 08:50:00'),
(15, 7, 'Spring Boot简化了开发', 150.0, '#FFFFFF', '2025-12-10 09:20:00'),
(15, 11, '企业级框架学起来', 400.0, '#FFFFFF', '2025-12-15 11:00:00'),
(18, 5, '数据库是后端的基础', 80.0, '#FFFFFF', '2026-01-05 10:00:00'),
(18, 12, 'MySQL用的最多', 250.0, '#FFFFFF', '2026-01-10 14:30:00');

-- ============================================================
-- 视频关联测试题数据(创新点)
-- ============================================================
INSERT INTO `video_quiz` (`id`, `video_id`, `trigger_time`, `question`, `type`, `options`, `answer`, `explanation`, `create_time`) VALUES
(1, 1, 300, 'Java是哪一年发布的？', 1, '["1990年","1995年","2000年","2005年"]', 'B', 'Java由Sun公司在1995年正式发布。', '2025-09-20 09:00:00'),
(2, 1, 600, 'Java的特点不包括以下哪项？', 1, '["跨平台","面向对象","指针操作","自动垃圾回收"]', 'C', 'Java不支持指针操作，这是与C/C++的重要区别。', '2025-09-20 09:30:00'),
(3, 3, 400, 'int类型占几个字节？', 1, '["1","2","4","8"]', 'C', 'int类型在Java中占4个字节，即32位。', '2025-09-21 10:00:00'),
(4, 5, 500, '面向对象的三大特征是什么？', 1, '["封装、继承、多态","抽象、封装、多态","封装、继承、抽象","继承、多态、泛型"]', 'A', '面向对象的三大特征是封装、继承和多态。', '2025-09-25 11:00:00'),
(5, 7, 200, 'Python是什么类型的语言？', 1, '["编译型","解释型","汇编型","机器语言"]', 'B', 'Python是一种解释型脚本语言。', '2025-10-03 09:00:00'),
(6, 11, 250, 'Vue3使用什么作为构建工具？', 1, '["Webpack","Gulp","Vite","Grunt"]', 'C', 'Vue3官方推荐使用Vite作为构建工具。', '2025-10-14 10:00:00'),
(7, 15, 300, 'Spring Boot的核心注解是？', 1, '["@Component","@SpringBootApplication","@Service","@RestController"]', 'B', '@SpringBootApplication是Spring Boot的核心启动注解。', '2025-10-28 09:00:00'),
(8, 18, 200, 'SQL中用于查询数据的关键字是？', 1, '["INSERT","UPDATE","SELECT","DELETE"]', 'C', 'SELECT语句用于从数据库中查询数据。', '2025-11-08 10:00:00');

-- ============================================================
-- 答题记录数据
-- ============================================================
INSERT INTO `quiz_answer_log` (`quiz_id`, `user_id`, `video_id`, `selected_answer`, `is_correct`, `attempt_count`, `create_time`) VALUES
(1, 5, 1, 'B', 1, 1, '2025-10-01 10:05:00'),
(1, 6, 1, 'A', 0, 1, '2025-10-02 14:20:00'),
(1, 6, 1, 'B', 1, 2, '2025-10-02 14:21:00'),
(2, 5, 1, 'C', 1, 1, '2025-10-01 10:10:00'),
(2, 7, 1, 'B', 0, 1, '2025-10-05 09:35:00'),
(2, 7, 1, 'C', 1, 2, '2025-10-05 09:36:00'),
(3, 5, 3, 'C', 1, 1, '2025-10-15 09:15:00'),
(4, 5, 5, 'A', 1, 1, '2025-10-28 09:10:00'),
(5, 6, 7, 'B', 1, 1, '2025-11-10 09:35:00'),
(6, 5, 11, 'C', 1, 1, '2025-11-20 10:05:00'),
(7, 7, 15, 'B', 1, 1, '2025-12-10 09:25:00');

-- ============================================================
-- 练习题数据
-- ============================================================
INSERT INTO `exercise` (`id`, `chapter_id`, `type`, `question`, `options`, `answer`, `explanation`, `sort_order`, `create_time`) VALUES
-- Java第一章练习
(1, 1, 1, 'JDK与JRE的关系是？', '["JDK包含JRE","JRE包含JDK","两者相同","两者无关"]', 'A', 'JDK(Java Development Kit)包含JRE(Java Runtime Environment)以及开发工具。', 1, '2025-09-17 09:00:00'),
(2, 1, 3, 'Java是一种解释型语言。', '["正确","错误"]', 'A', 'Java是编译+解释型语言，源码先编译为字节码，再由JVM解释执行。', 2, '2025-09-17 09:30:00'),
(3, 1, 1, 'Java源文件的扩展名是？', '[".java",".class",".jar",".jdk"]', 'A', 'Java源文件使用.java扩展名，编译后生成.class文件。', 3, '2025-09-17 10:00:00'),
-- Java第二章练习
(4, 2, 1, 'byte类型的取值范围是？', '["-128~127","-256~255","0~255","-127~128"]', 'A', 'byte是8位有符号整数，范围为-128到127。', 1, '2025-09-20 09:00:00'),
(5, 2, 1, '以下哪个是合法的变量名？', '["2name","_value","class","int"]', 'B', '变量名可以以字母、下划线或$开头，不能是关键字。', 2, '2025-09-20 09:30:00'),
-- Python第一章练习
(6, 5, 1, 'Python中用什么函数输出内容？', '["printf()","echo()","print()","console.log()"]', 'C', 'Python使用print()函数输出内容。', 1, '2025-10-02 09:00:00'),
(7, 5, 3, 'Python使用缩进区分代码块。', '["正确","错误"]', 'A', 'Python使用缩进（通常4个空格）来区分代码块，而不是大括号。', 2, '2025-10-02 09:30:00'),
-- Vue第一章练习
(8, 8, 1, 'Vue3的组合式API使用哪个函数定义组件？', '["defineComponent()","createComponent()","newComponent()","buildComponent()"]', 'A', 'Vue3使用defineComponent()函数来定义组件。', 1, '2025-10-13 09:00:00'),
-- Spring Boot第一章练习
(9, 11, 1, 'Spring Boot默认端口号是？', '["80","3000","8080","8081"]', 'C', 'Spring Boot默认使用8080端口。', 1, '2025-10-28 09:00:00'),
-- MySQL第一章练习
(10, 14, 1, '以下哪个是关系型数据库？', '["MongoDB","Redis","MySQL","Elasticsearch"]', 'C', 'MySQL是典型的关系型数据库管理系统。', 1, '2025-11-07 09:00:00');

-- ============================================================
-- 练习记录数据
-- ============================================================
INSERT INTO `exercise_record` (`exercise_id`, `user_id`, `selected_answer`, `is_correct`, `create_time`) VALUES
(1, 5, 'A', 1, '2025-10-03 10:00:00'),
(2, 5, 'A', 1, '2025-10-03 10:05:00'),
(3, 5, 'A', 1, '2025-10-03 10:10:00'),
(1, 6, 'B', 0, '2025-10-05 14:00:00'),
(2, 6, 'A', 1, '2025-10-05 14:05:00'),
(4, 5, 'A', 1, '2025-10-16 09:00:00'),
(5, 5, 'B', 1, '2025-10-16 09:05:00'),
(6, 6, 'C', 1, '2025-11-12 10:00:00'),
(7, 6, 'A', 1, '2025-11-12 10:05:00'),
(8, 5, 'A', 1, '2025-11-22 09:00:00'),
(9, 7, 'C', 1, '2025-12-12 10:00:00'),
(10, 5, 'C', 1, '2026-01-06 14:00:00');

-- ============================================================
-- 考试数据
-- ============================================================
INSERT INTO `exam` (`id`, `course_id`, `title`, `duration`, `total_score`, `start_time`, `end_time`, `status`, `create_time`) VALUES
(1, 1, 'Java基础期中测试', 60, 100, '2025-11-01 09:00:00', '2025-11-01 10:00:00', 2, '2025-10-20 09:00:00'),
(2, 2, 'Python数据分析测试', 90, 100, '2025-12-01 14:00:00', '2025-12-01 15:30:00', 2, '2025-11-20 10:00:00'),
(3, 3, 'Vue前端开发测试', 60, 100, '2026-01-15 09:00:00', '2026-01-15 10:00:00', 2, '2025-12-25 09:00:00'),
(4, 4, 'Spring Boot期末测试', 90, 100, '2026-04-20 09:00:00', '2026-04-20 10:30:00', 0, '2026-03-15 10:00:00');

-- ============================================================
-- 考试题目数据
-- ============================================================
INSERT INTO `exam_question` (`exam_id`, `type`, `question`, `options`, `answer`, `score`, `sort_order`) VALUES
-- Java期中测试题目
(1, 1, 'Java的创始人是？', '["Bill Gates","James Gosling","Linus Torvalds","Dennis Ritchie"]', 'B', 10, 1),
(1, 1, 'main方法的返回值类型是？', '["int","String","void","boolean"]', 'C', 10, 2),
(1, 1, 'String是基本数据类型吗？', '["是","不是"]', 'B', 10, 3),
(1, 1, '数组的下标从几开始？', '["0","1","-1","任意"]', 'A', 10, 4),
(1, 1, 'final关键字的作用不包括？', '["修饰常量","修饰方法不可重写","修饰类不可继承","修饰变量可改变"]', 'D', 10, 5),
-- Python测试题目
(2, 1, 'Python中列表用什么符号？', '["()","[]","{}","<>"]', 'B', 10, 1),
(2, 1, 'NumPy的核心数据结构是？', '["List","Array","DataFrame","Dict"]', 'B', 10, 2),
(2, 1, 'Pandas读取CSV文件的函数是？', '["read_csv()","load_csv()","open_csv()","import_csv()"]', 'A', 10, 3),
-- Vue测试题目
(3, 1, 'Vue3的响应式API是？', '["data()","ref()和reactive()","state()","observable()"]', 'B', 10, 1),
(3, 1, 'Vue Router的导航守卫不包括？', '["beforeEach","afterEach","beforeCreate","beforeResolve"]', 'C', 10, 2);

-- ============================================================
-- 考试记录数据
-- ============================================================
INSERT INTO `exam_record` (`exam_id`, `user_id`, `score`, `objective_score`, `subjective_score`, `answers`, `comment`, `start_time`, `submit_time`, `status`, `create_time`) VALUES
(1, 5, 90, 90, 0, '{"1":"B","2":"C","3":"B","4":"A","5":"D"}', NULL, '2025-11-01 09:01:00', '2025-11-01 09:45:00', 1, '2025-11-01 09:01:00'),
(1, 6, 70, 70, 0, '{"1":"B","2":"C","3":"A","4":"A","5":"B"}', NULL, '2025-11-01 09:02:00', '2025-11-01 09:50:00', 1, '2025-11-01 09:02:00'),
(1, 7, 80, 80, 0, '{"1":"B","2":"A","3":"B","4":"A","5":"D"}', NULL, '2025-11-01 09:03:00', '2025-11-01 09:48:00', 1, '2025-11-01 09:03:00'),
(2, 6, 85, 85, 0, '{"1":"B","2":"B","3":"A"}', NULL, '2025-12-01 14:01:00', '2025-12-01 15:00:00', 1, '2025-12-01 14:01:00'),
(2, 8, 75, 75, 0, '{"1":"B","2":"A","3":"A"}', NULL, '2025-12-01 14:02:00', '2025-12-01 15:10:00', 1, '2025-12-01 14:02:00'),
(3, 5, 90, 90, 0, '{"1":"B","2":"C"}', NULL, '2026-01-15 09:01:00', '2026-01-15 09:30:00', 1, '2026-01-15 09:01:00');

-- ============================================================
-- 课程选修记录
-- ============================================================
INSERT INTO `course_enrollment` (`user_id`, `course_id`, `create_time`) VALUES
(5, 1, '2025-09-20 10:00:00'),
(5, 2, '2025-10-05 14:00:00'),
(5, 3, '2025-10-15 09:00:00'),
(5, 5, '2025-11-10 10:00:00'),
(6, 1, '2025-09-22 11:00:00'),
(6, 2, '2025-10-08 13:00:00'),
(7, 1, '2025-10-01 09:00:00'),
(7, 4, '2025-11-01 10:00:00'),
(8, 2, '2025-10-20 14:00:00'),
(8, 3, '2025-11-05 11:00:00'),
(9, 1, '2025-11-05 09:00:00'),
(9, 3, '2025-11-15 10:00:00'),
(10, 3, '2025-11-25 14:00:00'),
(10, 5, '2025-12-05 09:00:00'),
(11, 4, '2025-12-10 10:00:00'),
(12, 5, '2026-01-12 09:00:00');

-- ============================================================
-- 学习进度数据
-- ============================================================
INSERT INTO `learning_progress` (`user_id`, `video_id`, `course_id`, `last_position`, `is_completed`, `total_duration`, `update_time`) VALUES
(5, 1, 1, 1200, 1, 1200, '2025-10-01 11:00:00'),
(5, 2, 1, 900, 1, 900, '2025-10-02 10:00:00'),
(5, 3, 1, 1500, 1, 1500, '2025-10-16 10:00:00'),
(5, 4, 1, 800, 0, 800, '2025-10-18 11:00:00'),
(5, 5, 1, 1800, 1, 1800, '2025-10-28 10:00:00'),
(5, 11, 3, 900, 1, 900, '2025-11-20 11:00:00'),
(5, 12, 3, 600, 0, 600, '2025-11-22 10:00:00'),
(6, 1, 1, 1200, 1, 1200, '2025-10-03 14:00:00'),
(6, 3, 1, 1000, 0, 1000, '2025-10-19 15:00:00'),
(6, 7, 2, 800, 1, 800, '2025-11-10 10:00:00'),
(6, 8, 2, 500, 0, 500, '2025-11-15 14:00:00'),
(7, 1, 1, 1200, 1, 1200, '2025-10-06 10:00:00'),
(7, 2, 1, 900, 1, 900, '2025-10-08 11:00:00'),
(7, 15, 4, 700, 0, 700, '2025-12-10 10:00:00'),
(8, 7, 2, 800, 1, 800, '2025-11-12 15:00:00'),
(9, 1, 1, 600, 0, 600, '2025-11-08 10:00:00'),
(9, 11, 3, 900, 1, 900, '2025-11-25 15:00:00'),
(10, 11, 3, 400, 0, 400, '2025-12-01 09:00:00'),
(10, 18, 5, 500, 0, 500, '2025-12-08 10:00:00'),
(11, 15, 4, 1000, 1, 1000, '2025-12-15 11:00:00');

-- ============================================================
-- 讲义数据
-- ============================================================
INSERT INTO `lecture_note` (`chapter_id`, `title`, `file_url`, `file_type`, `file_size`, `download_count`, `create_time`) VALUES
(1, 'Java概述讲义', '/lectures/java_ch1.pdf', 'pdf', 2048000, 35, '2025-09-16 12:00:00'),
(2, '数据类型讲义', '/lectures/java_ch2.pdf', 'pdf', 1536000, 28, '2025-09-19 12:00:00'),
(3, '面向对象讲义', '/lectures/java_ch3.pptx', 'pptx', 3072000, 42, '2025-09-23 12:00:00'),
(5, 'Python基础讲义', '/lectures/python_ch1.pdf', 'pdf', 1024000, 22, '2025-10-01 12:00:00'),
(6, 'NumPy操作手册', '/lectures/python_ch2.pdf', 'pdf', 1792000, 18, '2025-10-06 12:00:00'),
(8, 'Vue3入门指南', '/lectures/vue_ch1.pdf', 'pdf', 2560000, 30, '2025-10-12 12:00:00'),
(11, 'Spring Boot指南', '/lectures/sb_ch1.pdf', 'pdf', 2048000, 25, '2025-10-27 12:00:00'),
(14, 'MySQL基础教程', '/lectures/mysql_ch1.pdf', 'pdf', 1536000, 20, '2025-11-07 12:00:00');

-- ============================================================
-- 实验资源数据
-- ============================================================
INSERT INTO `experiment` (`chapter_id`, `title`, `description`, `file_url`, `create_time`) VALUES
(1, 'Java环境搭建实验', '完成JDK安装、环境变量配置，编写并运行HelloWorld程序。', '/experiments/java_lab1.zip', '2025-09-17 14:00:00'),
(3, '面向对象编程实验', '设计一个学生管理系统，运用类、继承、多态等面向对象特性。', '/experiments/java_lab2.zip', '2025-09-24 14:00:00'),
(5, 'Python基础实验', '完成Python环境搭建，练习变量定义、条件判断和循环语句。', '/experiments/python_lab1.zip', '2025-10-02 14:00:00'),
(7, 'Pandas数据分析实验', '使用Pandas读取真实数据集，完成数据清洗和统计分析任务。', '/experiments/python_lab2.zip', '2025-10-14 14:00:00'),
(8, 'Vue组件开发实验', '创建Vue3项目，开发一个TodoList组件，练习组合式API使用。', '/experiments/vue_lab1.zip', '2025-10-13 14:00:00'),
(11, 'Spring Boot项目实验', '创建Spring Boot项目，实现简单的增删改查RESTful接口。', '/experiments/sb_lab1.zip', '2025-10-28 14:00:00');

-- ============================================================
-- 轮播图数据
-- ============================================================
INSERT INTO `banner` (`id`, `title`, `description`, `image_url`, `link_url`, `bg_color`, `sort_order`, `status`, `create_time`) VALUES
(1, '欢迎来到在线学习平台', '开启你的学习之旅，海量课程等你来', '/banners/banner1.jpg', NULL, '#409EFF', 1, 1, '2025-09-01 09:00:00'),
(2, 'Java程序设计基础', '零基础入门Java，从HelloWorld到企业级开发', '/banners/banner2.jpg', NULL, '#67C23A', 2, 1, '2025-09-15 09:00:00'),
(3, 'Python数据分析实战', '用Python处理真实数据，掌握数据分析核心技能', '/banners/banner3.jpg', NULL, '#E6A23C', 3, 1, '2025-10-01 09:00:00');

-- ============================================================
-- 题库数据
-- ============================================================
INSERT INTO `question_bank` (`id`, `course_id`, `type`, `question`, `options`, `answer`, `explanation`, `score`, `difficulty`, `create_time`) VALUES
-- Java题库
(1, 1, 1, 'Java中哪个关键字用于定义类？', '["class","struct","define","type"]', 'A', 'Java使用class关键字定义类。', 5, 1, '2025-10-01 09:00:00'),
(2, 1, 1, 'Java默认的父类是？', '["Object","Class","Base","Super"]', 'A', '所有Java类默认继承java.lang.Object。', 5, 1, '2025-10-01 09:10:00'),
(3, 1, 3, 'Java支持多重继承。', '["正确","错误"]', 'B', 'Java类不支持多重继承，但接口可以。', 5, 2, '2025-10-01 09:20:00'),
(4, 1, 1, 'String对象创建后能否修改内容？', '["能","不能"]', 'B', 'String是不可变类，内容创建后不能修改。', 5, 2, '2025-10-01 09:30:00'),
(5, 1, 4, 'Java中用于实现接口的关键字是____。', NULL, 'implements', 'implements关键字用于类实现接口。', 5, 1, '2025-10-01 09:40:00'),
(6, 1, 5, '请简述Java中抽象类和接口的区别。', NULL, '抽象类可以有构造方法和成员变量，接口不能有构造方法；一个类只能继承一个抽象类，但可以实现多个接口；抽象类可以有非抽象方法，接口中的方法默认是抽象的。', '抽象类是对类的抽象，接口是对行为的抽象。', 10, 3, '2025-10-01 09:50:00'),
(7, 1, 2, '以下哪些是Java的基本数据类型？', '["int","String","boolean","double","Integer"]', 'A,C,D', 'String和Integer是引用类型，不是基本数据类型。', 5, 2, '2025-10-01 10:00:00'),
-- Python题库
(8, 2, 1, 'Python中用什么关键字定义函数？', '["function","def","func","define"]', 'B', 'Python使用def关键字定义函数。', 5, 1, '2025-10-15 09:00:00'),
(9, 2, 1, 'NumPy中创建全零数组的函数是？', '["np.zeros()","np.empty()","np.ones()","np.null()"]', 'A', 'np.zeros()创建指定形状的全零数组。', 5, 1, '2025-10-15 09:10:00'),
(10, 2, 4, 'Python中用于导入模块的关键字是____。', NULL, 'import', '使用import关键字导入模块。', 5, 1, '2025-10-15 09:20:00'),
-- Vue题库
(11, 3, 1, 'Vue3中哪个函数用于创建响应式对象？', '["ref()","reactive()","computed()","watch()"]', 'B', 'reactive()用于创建响应式对象，ref()用于创建响应式基本类型。', 5, 1, '2025-11-01 09:00:00'),
(12, 3, 1, 'Vue组件的生命周期钩子不包括？', '["onMounted","onCreated","onBeforeUnmount","onConstructor"]', 'D', 'Vue3没有onConstructor钩子。', 5, 2, '2025-11-01 09:10:00'),
-- Spring Boot题库
(13, 4, 1, '@RestController注解等价于哪两个注解的组合？', '["@Controller + @ResponseBody","@Service + @ResponseBody","@Component + @RequestBody","@Controller + @RequestMapping"]', 'A', '@RestController = @Controller + @ResponseBody。', 5, 2, '2025-11-15 09:00:00'),
(14, 4, 5, '请简述Spring Boot中依赖注入的三种方式。', NULL, '1.构造器注入：通过构造方法注入依赖；2.Setter注入：通过setter方法注入；3.字段注入：通过@Autowired注解直接标注在字段上。推荐使用构造器注入。', 'Spring推荐使用构造器注入方式。', 10, 3, '2025-11-15 09:10:00'),
-- MySQL题库
(15, 5, 1, 'SQL中哪个关键字用于去重查询？', '["UNIQUE","DISTINCT","DIFFERENT","SINGLE"]', 'B', 'SELECT DISTINCT用于返回不重复的结果。', 5, 1, '2025-12-01 09:00:00');
