-- ============================================================
-- 在线课程学习平台 增量更新脚本
-- 用途: 在已有数据库基础上补充缺失的表、字段和数据
-- 执行前提: 已执行过 init.sql 初始化脚本
-- ============================================================

USE `online_learning`;

-- ============================================================
-- 一、新增表
-- ============================================================

-- 1. 轮播图表
CREATE TABLE IF NOT EXISTS `banner` (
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

-- 2. 题库表
CREATE TABLE IF NOT EXISTS `question_bank` (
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
-- 二、exam_record 表新增字段
-- ============================================================

-- 客观题得分
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = 'online_learning' AND TABLE_NAME = 'exam_record' AND COLUMN_NAME = 'objective_score');
SET @sql = IF(@col_exists = 0,
  'ALTER TABLE `exam_record` ADD COLUMN `objective_score` int DEFAULT 0 COMMENT ''客观题得分'' AFTER `score`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 主观题得分
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = 'online_learning' AND TABLE_NAME = 'exam_record' AND COLUMN_NAME = 'subjective_score');
SET @sql = IF(@col_exists = 0,
  'ALTER TABLE `exam_record` ADD COLUMN `subjective_score` int DEFAULT 0 COMMENT ''主观题得分'' AFTER `objective_score`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 教师评语
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = 'online_learning' AND TABLE_NAME = 'exam_record' AND COLUMN_NAME = 'comment');
SET @sql = IF(@col_exists = 0,
  'ALTER TABLE `exam_record` ADD COLUMN `comment` varchar(500) DEFAULT NULL COMMENT ''教师评语'' AFTER `answers`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 将已有考试记录的 objective_score 同步为 score（历史数据均为纯客观题）
UPDATE `exam_record` SET `objective_score` = `score` WHERE `objective_score` = 0 AND `score` > 0;

-- ============================================================
-- 三、新增菜单
-- ============================================================

-- 试题库菜单
INSERT INTO `menu` (`id`, `parent_id`, `name`, `path`, `component`, `icon`, `sort_order`, `type`, `visible`, `status`, `create_time`)
SELECT 22, 14, '试题库', '/exam-manage/question-bank', 'exam/QuestionBankManage', 'Collection', 3, 2, 1, 1, '2025-09-01 10:00:00'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `menu` WHERE `id` = 22);

-- 考试批改菜单
INSERT INTO `menu` (`id`, `parent_id`, `name`, `path`, `component`, `icon`, `sort_order`, `type`, `visible`, `status`, `create_time`)
SELECT 23, 14, '考试批改', '/exam-manage/grading', 'exam/ExamGradingManage', 'Checked', 4, 2, 1, 1, '2025-09-01 10:00:00'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `menu` WHERE `id` = 23);

-- 轮播图管理菜单
INSERT INTO `menu` (`id`, `parent_id`, `name`, `path`, `component`, `icon`, `sort_order`, `type`, `visible`, `status`, `create_time`)
SELECT 24, 2, '轮播图管理', '/system/banner', 'system/BannerManage', 'Picture', 4, 2, 1, 1, '2025-09-01 10:00:00'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `menu` WHERE `id` = 24);

-- ============================================================
-- 四、新增角色菜单权限
-- ============================================================

-- 管理员 → 试题库、考试批改、轮播图管理
INSERT IGNORE INTO `role_menu` (`role_id`, `menu_id`) VALUES (1, 22), (1, 23), (1, 24);

-- 教师 → 试题库、考试批改
INSERT IGNORE INTO `role_menu` (`role_id`, `menu_id`) VALUES (2, 22), (2, 23);

-- ============================================================
-- 五、轮播图初始数据
-- ============================================================

INSERT INTO `banner` (`id`, `title`, `description`, `image_url`, `link_url`, `bg_color`, `sort_order`, `status`, `create_time`)
SELECT 1, '欢迎来到在线学习平台', '开启你的学习之旅，海量课程等你来', '/banners/banner1.jpg', NULL, '#409EFF', 1, 1, '2025-09-01 09:00:00'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `banner` WHERE `id` = 1);

INSERT INTO `banner` (`id`, `title`, `description`, `image_url`, `link_url`, `bg_color`, `sort_order`, `status`, `create_time`)
SELECT 2, 'Java程序设计基础', '零基础入门Java，从HelloWorld到企业级开发', '/banners/banner2.jpg', NULL, '#67C23A', 2, 1, '2025-09-15 09:00:00'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `banner` WHERE `id` = 2);

INSERT INTO `banner` (`id`, `title`, `description`, `image_url`, `link_url`, `bg_color`, `sort_order`, `status`, `create_time`)
SELECT 3, 'Python数据分析实战', '用Python处理真实数据，掌握数据分析核心技能', '/banners/banner3.jpg', NULL, '#E6A23C', 3, 1, '2025-10-01 09:00:00'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `banner` WHERE `id` = 3);

-- ============================================================
-- 六、题库初始数据（INSERT IGNORE 防重复）
-- ============================================================

INSERT IGNORE INTO `question_bank` (`id`, `course_id`, `type`, `question`, `options`, `answer`, `explanation`, `score`, `difficulty`, `create_time`) VALUES
(1, 1, 1, 'Java中哪个关键字用于定义类？', '["class","struct","define","type"]', 'A', 'Java使用class关键字定义类。', 5, 1, '2025-10-01 09:00:00'),
(2, 1, 1, 'Java默认的父类是？', '["Object","Class","Base","Super"]', 'A', '所有Java类默认继承java.lang.Object。', 5, 1, '2025-10-01 09:10:00'),
(3, 1, 3, 'Java支持多重继承。', '["正确","错误"]', 'B', 'Java类不支持多重继承，但接口可以。', 5, 2, '2025-10-01 09:20:00'),
(4, 1, 1, 'String对象创建后能否修改内容？', '["能","不能"]', 'B', 'String是不可变类，内容创建后不能修改。', 5, 2, '2025-10-01 09:30:00'),
(5, 1, 4, 'Java中用于实现接口的关键字是____。', NULL, 'implements', 'implements关键字用于类实现接口。', 5, 1, '2025-10-01 09:40:00'),
(6, 1, 5, '请简述Java中抽象类和接口的区别。', NULL, '抽象类可以有构造方法和成员变量，接口不能有构造方法；一个类只能继承一个抽象类，但可以实现多个接口；抽象类可以有非抽象方法，接口中的方法默认是抽象的。', '抽象类是对类的抽象，接口是对行为的抽象。', 10, 3, '2025-10-01 09:50:00'),
(7, 1, 2, '以下哪些是Java的基本数据类型？', '["int","String","boolean","double","Integer"]', 'A,C,D', 'String和Integer是引用类型，不是基本数据类型。', 5, 2, '2025-10-01 10:00:00'),
(8, 2, 1, 'Python中用什么关键字定义函数？', '["function","def","func","define"]', 'B', 'Python使用def关键字定义函数。', 5, 1, '2025-10-15 09:00:00'),
(9, 2, 1, 'NumPy中创建全零数组的函数是？', '["np.zeros()","np.empty()","np.ones()","np.null()"]', 'A', 'np.zeros()创建指定形状的全零数组。', 5, 1, '2025-10-15 09:10:00'),
(10, 2, 4, 'Python中用于导入模块的关键字是____。', NULL, 'import', '使用import关键字导入模块。', 5, 1, '2025-10-15 09:20:00'),
(11, 3, 1, 'Vue3中哪个函数用于创建响应式对象？', '["ref()","reactive()","computed()","watch()"]', 'B', 'reactive()用于创建响应式对象，ref()用于创建响应式基本类型。', 5, 1, '2025-11-01 09:00:00'),
(12, 3, 1, 'Vue组件的生命周期钩子不包括？', '["onMounted","onCreated","onBeforeUnmount","onConstructor"]', 'D', 'Vue3没有onConstructor钩子。', 5, 2, '2025-11-01 09:10:00'),
(13, 4, 1, '@RestController注解等价于哪两个注解的组合？', '["@Controller + @ResponseBody","@Service + @ResponseBody","@Component + @RequestBody","@Controller + @RequestMapping"]', 'A', '@RestController = @Controller + @ResponseBody。', 5, 2, '2025-11-15 09:00:00'),
(14, 4, 5, '请简述Spring Boot中依赖注入的三种方式。', NULL, '1.构造器注入：通过构造方法注入依赖；2.Setter注入：通过setter方法注入；3.字段注入：通过@Autowired注解直接标注在字段上。推荐使用构造器注入。', 'Spring推荐使用构造器注入方式。', 10, 3, '2025-11-15 09:10:00'),
(15, 5, 1, 'SQL中哪个关键字用于去重查询？', '["UNIQUE","DISTINCT","DIFFERENT","SINGLE"]', 'B', 'SELECT DISTINCT用于返回不重复的结果。', 5, 1, '2025-12-01 09:00:00');

-- ============================================================
-- 完成提示
-- ============================================================
SELECT '增量更新执行完成' AS result,
  (SELECT COUNT(*) FROM `banner`) AS banner_count,
  (SELECT COUNT(*) FROM `question_bank`) AS question_bank_count,
  (SELECT COUNT(*) FROM `menu` WHERE `id` IN (22,23,24)) AS new_menu_count;
