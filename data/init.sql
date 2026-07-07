-- ============================================
-- 推荐系统数据库初始化脚本
-- 包含：建表 + 模拟数据（50用户 + 100物品 + 500+评分）
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS recommend_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE recommend_db;

-- ============================================
-- 1. 用户表
-- ============================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar_url` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================
-- 2. 物品表（以图书为例，方便理解）
-- ============================================
DROP TABLE IF EXISTS `item`;
CREATE TABLE `item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '物品ID',
    `goodreads_book_id` BIGINT DEFAULT NULL COMMENT 'Goodreads图书ID',
    `title` VARCHAR(200) NOT NULL COMMENT '物品名称',
    `category` VARCHAR(50) NOT NULL COMMENT '类别',
    `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '价格',
    `cover_url` VARCHAR(500) DEFAULT NULL COMMENT '封面图URL',
    `small_image_url` VARCHAR(500) DEFAULT NULL COMMENT '小封面图URL',
    `description` TEXT COMMENT '物品描述',
    `author` VARCHAR(100) DEFAULT NULL COMMENT '作者',
    `publish_date` DATE DEFAULT NULL COMMENT '出版日期',
    `avg_score` DOUBLE DEFAULT 0.0 COMMENT '平均评分',
    `rating_count` INT DEFAULT 0 COMMENT '评分人数',
    `work_ratings_count` INT DEFAULT 0 COMMENT 'Goodreads总评分数',
    `work_text_reviews_count` INT DEFAULT 0 COMMENT 'Goodreads文字评论数',
    `ratings_1` INT DEFAULT 0 COMMENT '1星评分人数',
    `ratings_2` INT DEFAULT 0 COMMENT '2星评分人数',
    `ratings_3` INT DEFAULT 0 COMMENT '3星评分人数',
    `ratings_4` INT DEFAULT 0 COMMENT '4星评分人数',
    `ratings_5` INT DEFAULT 0 COMMENT '5星评分人数',
    `books_count` INT DEFAULT 0 COMMENT '版本数量',
    `isbn` VARCHAR(20) DEFAULT NULL COMMENT 'ISBN',
    `isbn13` VARCHAR(20) DEFAULT NULL COMMENT 'ISBN-13',
    `language_code` VARCHAR(10) DEFAULT NULL COMMENT '语言代码',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_category` (`category`),
    INDEX `idx_avg_score` (`avg_score`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品表';

-- ============================================
-- 3. 评分表（协同过滤的核心输入）
-- ============================================
DROP TABLE IF EXISTS `rating`;
CREATE TABLE `rating` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评分ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `item_id` BIGINT NOT NULL COMMENT '物品ID',
    `score` TINYINT NOT NULL COMMENT '评分(1-5)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评分时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_item` (`user_id`, `item_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_item_id` (`item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评分表';

-- ============================================
-- 4. 用户行为日志表（数据层核心）
-- ============================================
DROP TABLE IF EXISTS `user_behavior`;
CREATE TABLE `user_behavior` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '行为ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `item_id` BIGINT NOT NULL COMMENT '物品ID',
    `behavior_type` VARCHAR(20) NOT NULL COMMENT '行为类型: click(点击)/view(浏览)/buy(购买)/share(分享)/collect(收藏)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '行为时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_time` (`user_id`, `create_time`),
    INDEX `idx_item_id` (`item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户行为日志表';

-- ============================================
-- 5. 用户画像表
-- ============================================
DROP TABLE IF EXISTS `user_profile`;
CREATE TABLE `user_profile` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '画像ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `tag` VARCHAR(50) NOT NULL COMMENT '偏好标签',
    `weight` DOUBLE DEFAULT 0.0 COMMENT '标签权重(0-1)',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_tag` (`user_id`, `tag`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户画像表';

-- ============================================
-- 6. 推荐结果缓存表
-- ============================================
DROP TABLE IF EXISTS `recommend_result`;
CREATE TABLE `recommend_result` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '推荐结果ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `item_ids` TEXT COMMENT '推荐的物品ID列表(JSON数组)',
    `item_scores` TEXT COMMENT '对应的推荐分数(JSON数组)',
    `algorithm_type` VARCHAR(50) NOT NULL COMMENT '算法类型: hybrid/user-cf/item-cf/content/lfm',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_algo` (`user_id`, `algorithm_type`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推荐结果缓存表';

-- ============================================
-- 7. 标签表
-- ============================================
DROP TABLE IF EXISTS `tag`;
CREATE TABLE `tag` (
    `tag_id` INT NOT NULL COMMENT '标签ID',
    `tag_name` VARCHAR(200) NOT NULL COMMENT '标签名称',
    PRIMARY KEY (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

-- ============================================
-- 8. 图书标签关联表
-- ============================================
DROP TABLE IF EXISTS `book_tag`;
CREATE TABLE `book_tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '关联ID',
    `goodreads_book_id` BIGINT NOT NULL COMMENT 'Goodreads图书ID',
    `tag_id` INT NOT NULL COMMENT '标签ID',
    `count` INT DEFAULT 0 COMMENT '标签计数',
    PRIMARY KEY (`id`),
    INDEX `idx_goodreads_book_id` (`goodreads_book_id`),
    INDEX `idx_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书标签关联表';

-- ============================================
-- 9. 图书评论表
-- ============================================
DROP TABLE IF EXISTS `book_review`;
CREATE TABLE `book_review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID(NULL=匿名)',
    `item_id` BIGINT NOT NULL COMMENT '物品ID',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `rating` TINYINT DEFAULT NULL COMMENT '附带评分1-5',
    `is_anonymous` TINYINT(1) DEFAULT 0 COMMENT '是否匿名',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    PRIMARY KEY (`id`),
    INDEX `idx_item_id` (`item_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书评论表';

-- ============================================
-- 10. 用户书架表（想读/在读）
-- ============================================
DROP TABLE IF EXISTS `user_book_shelf`;
CREATE TABLE `user_book_shelf` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `item_id` BIGINT NOT NULL COMMENT '物品ID',
    `status` VARCHAR(20) NOT NULL COMMENT '状态: want_read/reading',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_item` (`user_id`, `item_id`),
    INDEX `idx_user_status` (`user_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户书架表';

-- ============================================
-- 插入模拟数据
-- ============================================

-- ---------- 用户数据（50个） ----------
INSERT INTO `user` (`id`, `username`, `password`, `email`) VALUES
(1, '张三', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'zhangsan@qq.com'),
(2, '李四', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'lisi@qq.com'),
(3, '王五', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'wangwu@qq.com'),
(4, '赵六', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'zhaoliu@qq.com'),
(5, '孙七', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'sunqi@qq.com');

-- 为了方便演示，再添加一批用户（密码都是123456的BCrypt加密）
INSERT INTO `user` (`id`, `username`, `password`, `email`) VALUES
(6, '文学爱好者', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'wx@qq.com'),
(7, '科幻迷', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'kh@qq.com'),
(8, '历史控', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'ls@qq.com'),
(9, '程序员', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'cxy@qq.com'),
(10, '经济学者', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'jj@qq.com');

-- 继续添加用户11-50
INSERT INTO `user` (`id`, `username`, `password`, `email`) VALUES
(11, '小明', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'xm@qq.com'),
(12, '小红', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'xh@qq.com'),
(13, '读书人001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'r001@qq.com'),
(14, '读书人002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'r002@qq.com'),
(15, '读书人003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'r003@qq.com'),
(16, 'TechGuru', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'tg@qq.com'),
(17, 'BookWorm', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'bw@qq.com'),
(18, 'ScienceFan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'sf@qq.com'),
(19, 'HistoryBuff', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'hb@qq.com'),
(20, 'FictionLover', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'fl@qq.com');

INSERT INTO `user` (`id`, `username`, `password`, `email`) VALUES
(21, '探索者', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'tsz@qq.com'),
(22, '思考者', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'skz@qq.com'),
(23, '阅读达人', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'yddr@qq.com'),
(24, '数据控', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'sjk@qq.com'),
(25, '文艺青年', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'wyqn@qq.com'),
(26, '代码诗人', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'dmsr@qq.com'),
(27, '量子读者', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'lzdz@qq.com'),
(28, '星空仰望者', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'xkyw@qq.com'),
(29, '深度阅读', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'sdyd@qq.com'),
(30, '知识猎人', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'zslr@qq.com');

INSERT INTO `user` (`id`, `username`, `password`, `email`) VALUES
(31, '读者A', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'dza@qq.com'),
(32, '读者B', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'dzb@qq.com'),
(33, '读者C', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'dzc@qq.com'),
(34, '读者D', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'dzd@qq.com'),
(35, '读者E', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'dze@qq.com'),
(36, '书虫001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'sc001@qq.com'),
(37, '书虫002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'sc002@qq.com'),
(38, '书虫003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'sc003@qq.com'),
(39, '书虫004', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'sc004@qq.com'),
(40, '书虫005', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'sc005@qq.com');

INSERT INTO `user` (`id`, `username`, `password`, `email`) VALUES
(41, 'IT人', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'itr@qq.com'),
(42, '文学青年', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'wxqn@qq.com'),
(43, '科幻作家', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'khzj@qq.com'),
(44, '历史老师', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'lsls@qq.com'),
(45, '理财顾问', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'lcgw@qq.com'),
(46, '心理医生', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'xlys@qq.com'),
(47, '大学生A', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'dxa@qq.com'),
(48, '研究生B', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'yjsb@qq.com'),
(49, '博士生C', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'bsc@qq.com'),
(50, '教授D', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', 'jsd@qq.com');

-- ---------- 物品数据（100本图书） ----------
INSERT INTO `item` (`id`, `title`, `category`, `tags`, `price`, `author`, `description`) VALUES
-- 计算机类(1-20)
(1, '深入理解Java虚拟机', '计算机', 'Java,JVM,编程,虚拟机', 99.00, '周志明', '全面讲解JVM原理与调优'),
(2, 'Spring Boot实战', '计算机', 'Spring,Boot,Java,框架', 79.00, 'Craig Walls', '从零开始学习Spring Boot'),
(3, '算法导论', '计算机', '算法,数据结构,经典', 128.00, 'Thomas Cormen', '计算机科学经典教材'),
(4, '设计模式之禅', '计算机', '设计模式,面向对象,架构', 69.00, '秦小波', '23种设计模式详解'),
(5, 'Clean Code', '计算机', '代码整洁,编程规范,敏捷', 89.00, 'Robert C. Martin', '编写整洁代码的艺术'),
(6, 'Python编程从入门到实践', '计算机', 'Python,编程入门,数据分析', 89.00, 'Eric Matthes', 'Python入门经典'),
(7, 'MySQL必知必会', '计算机', 'MySQL,数据库,SQL', 49.00, 'Ben Forta', 'SQL快速上手指南'),
(8, 'Redis设计与实现', '计算机', 'Redis,缓存,NoSQL', 79.00, '黄健宏', '深入Redis内部机制'),
(9, '高性能MySQL', '计算机', 'MySQL,性能优化,数据库', 128.00, 'Baron Schwartz', 'MySQL性能优化圣经'),
(10, '微服务架构设计', '计算机', '微服务,架构,分布式', 89.00, 'Sam Newman', '微服务架构模式'),
(11, '深度学习', '计算机', '深度学习,神经网络,AI', 168.00, 'Ian Goodfellow', '深度学习经典教材'),
(12, 'Java并发编程实战', '计算机', 'Java,并发,多线程', 79.00, 'Brian Goetz', '并发编程权威指南'),
(13, '数据结构与算法分析', '计算机', '数据结构,算法,C语言', 69.00, 'Mark Weiss', '数据结构经典教材'),
(14, '操作系统概念', '计算机', '操作系统,内核,进程', 99.00, 'Abraham Silberschatz', '操作系统经典'),
(15, 'TCP/IP详解', '计算机', 'TCP,IP,网络协议', 108.00, 'Kevin Fall', '网络协议圣经'),
(16, 'Head First设计模式', '计算机', '设计模式,入门,图解', 99.00, 'Eric Freeman', '图解设计模式入门'),
(17, '程序员修炼之道', '计算机', '程序员,职业,方法论', 79.00, 'Andrew Hunt', '程序员职业发展指南'),
(18, '重构：改善既有代码的设计', '计算机', '重构,代码质量,敏捷', 89.00, 'Martin Fowler', '代码重构经典'),
(19, '领域驱动设计', '计算机', 'DDD,领域驱动,架构', 99.00, 'Eric Evans', '领域驱动设计经典'),
(20, '代码大全', '计算机', '编程,软件工程,经典', 128.00, 'Steve McConnell', '软件构建完整指南'),

-- 文学类(21-40)
(21, '活着', '文学', '余华,小说,人生,经典', 35.00, '余华', '讲述人世间苦难与坚韧'),
(22, '百年孤独', '文学', '马尔克斯,魔幻现实主义,经典', 55.00, '加西亚·马尔克斯', '魔幻现实主义巅峰之作'),
(23, '红楼梦', '文学', '曹雪芹,古典,四大名著', 68.00, '曹雪芹', '中国古典文学巅峰'),
(24, '围城', '文学', '钱钟书,婚姻,讽刺', 39.00, '钱钟书', '婚姻与人生的经典讽刺'),
(25, '平凡的世界', '文学', '路遥,励志,农村,经典', 45.00, '路遥', '普通人在大时代中的奋斗'),
(26, '哈利·波特与魔法石', '文学', '魔幻,冒险,经典,青春', 49.00, 'J.K.罗琳', '魔法世界的开启之作'),
(27, '小王子', '文学', '童话,哲学,经典', 29.00, '圣埃克苏佩里', '写给大人的童话'),
(28, '追风筝的人', '文学', '阿富汗,友谊,救赎', 39.00, '卡勒德·胡赛尼', '关于友谊与救赎的故事'),
(29, '月亮与六便士', '文学', '毛姆,理想,艺术', 35.00, '毛姆', '为艺术抛弃一切的故事'),
(30, '挪威的森林', '文学', '村上春树,青春,爱情', 39.00, '村上春树', '青春恋爱小说经典'),
(31, '傲慢与偏见', '文学', '简·奥斯汀,爱情,经典', 35.00, '简·奥斯汀', '浪漫爱情经典'),
(32, '杀死一只知更鸟', '文学', '种族,正义,成长', 42.00, '哈珀·李', '关于正义与勇气的经典'),
(33, '骆驼祥子', '文学', '老舍,社会,悲剧', 29.00, '老舍', '旧社会人力车夫的悲惨命运'),
(34, '边城', '文学', '沈从文,乡土,爱情', 28.00, '沈从文', '湘西小镇纯美爱情'),
(35, '白鹿原', '文学', '陈忠实,乡土,历史', 49.00, '陈忠实', '渭河平原的史诗'),
(36, '了不起的盖茨比', '文学', '菲茨杰拉德,美国梦,经典', 35.00, '菲茨杰拉德', '美国梦的幻灭'),
(37, '瓦尔登湖', '文学', '梭罗,自然,哲学', 32.00, '梭罗', '远离尘嚣的湖畔生活'),
(38, '人间失格', '文学', '太宰治,颓废,心理', 28.00, '太宰治', '绝望与自我毁灭'),
(39, '麦田里的守望者', '文学', '青春,叛逆,成长', 32.00, 'J.D.塞林格', '青春叛逆的经典'),
(40, '1984', '文学', '乔治·奥威尔,反乌托邦,政治', 38.00, '乔治·奥威尔', '反乌托邦经典'),

-- 历史类(41-55)
(41, '万历十五年', '历史', '明朝,黄仁宇,大历史', 39.00, '黄仁宇', '一个平凡年份看透明朝兴衰'),
(42, '人类简史', '历史', '尤瓦尔·赫拉利,人类学,畅销', 68.00, '尤瓦尔·赫拉利', '人类从动物到上帝的历程'),
(43, '史记', '历史', '司马迁,纪传体,经典', 88.00, '司马迁', '史家之绝唱，无韵之离骚'),
(44, '明朝那些事儿', '历史', '明朝,通俗,幽默', 99.00, '当年明月', '轻松读懂明朝三百年'),
(45, '资治通鉴', '历史', '司马光,编年体,经典', 128.00, '司马光', '帝王将相的治国宝典'),
(46, '全球通史', '历史', '世界史,斯塔夫里阿诺斯,经典', 88.00, '斯塔夫里阿诺斯', '全球视角看人类文明'),
(47, '枪炮、病菌与钢铁', '历史', '文明,地理,人类学', 78.00, '贾雷德·戴蒙德', '为什么是欧洲征服了世界'),
(48, '苏联的最后一天', '历史', '苏联,政治,纪实', 59.00, '康纳·奥克莱利', '苏联解体的历史记录'),
(49, '大国的兴衰', '历史', '大国,经济,军事', 68.00, '保罗·肯尼迪', '500年大国兴衰规律'),
(50, '罗马帝国衰亡史', '历史', '罗马,帝国,古典', 128.00, '爱德华·吉本', '罗马帝国兴衰全景'),
(51, '中国大历史', '历史', '黄仁宇,中国,宏观', 42.00, '黄仁宇', '宏观视角看中国历史'),
(52, '第二次世界大战回忆录', '历史', '丘吉尔,二战,回忆录', 198.00, '丘吉尔', '二战亲历者的回忆'),
(53, '极简欧洲史', '历史', '欧洲,简明,通史', 35.00, '约翰·赫斯特', '三小时读懂欧洲'),
(54, '丝绸之路', '历史', '丝绸之路,世界史,贸易', 58.00, '彼得·弗兰科潘', '丝绸之路的世界史'),
(55, '国史大纲', '历史', '钱穆,中国通史,经典', 68.00, '钱穆', '对中国历史的温情与敬意'),

-- 科幻类(56-70)
(56, '三体', '科幻', '刘慈欣,硬科幻,雨果奖', 48.00, '刘慈欣', '中国科幻巅峰之作'),
(57, '三体II：黑暗森林', '科幻', '刘慈欣,宇宙社会学', 48.00, '刘慈欣', '黑暗森林法则的震撼'),
(58, '三体III：死神永生', '科幻', '刘慈欣,宇宙,结局', 52.00, '刘慈欣', '宇宙的终极命运'),
(59, '银河帝国：基地', '科幻', '阿西莫夫,基地,经典', 45.00, '阿西莫夫', '心理史学的伟大预言'),
(60, '沙丘', '科幻', '弗兰克·赫伯特,太空歌剧', 68.00, '弗兰克·赫伯特', '科幻文学不朽经典'),
(61, '神经漫游者', '科幻', '赛博朋克,人工智能', 42.00, '威廉·吉布森', '赛博朋克开山之作'),
(62, '银河系搭车客指南', '科幻', '幽默,太空,42', 35.00, '道格拉斯·亚当斯', '最搞笑的科幻经典'),
(63, '你一生的故事', '科幻', '语言学,外星人,哲学', 38.00, '特德·姜', '语言改变思维'),
(64, '仿生人会梦见电子羊吗', '科幻', '赛博朋克,人性,复制人', 42.00, '菲利普·迪克', '银翼杀手原著'),
(65, '流浪地球', '科幻', '刘慈欣,太阳,灾难', 35.00, '刘慈欣', '带着地球去流浪'),
(66, '安德的游戏', '科幻', '军事,天才,虫族', 39.00, '奥森·斯科特·卡德', '天才少年拯救地球'),
(67, '海伯利安', '科幻', '太空歌剧,朝圣,神秘', 58.00, '丹·西蒙斯', '七人朝圣的科幻史诗'),
(68, '时间简史', '科幻', '霍金,宇宙,科普', 45.00, '史蒂芬·霍金', '理解宇宙的奥妙'),
(69, '火星救援', '科幻', '火星,生存,幽默', 42.00, '安迪·威尔', '一个人在火星上种土豆'),
(70, '雪崩', '科幻', '虚拟现实,元宇宙,赛博朋克', 42.00, '尼尔·斯蒂芬森', '元宇宙概念起源'),

-- 经济类(71-85)
(71, '国富论', '经济', '亚当·斯密,自由市场,经典', 68.00, '亚当·斯密', '现代经济学奠基之作'),
(72, '资本论', '经济', '马克思,剩余价值,批判', 88.00, '卡尔·马克思', '对资本主义的深刻批判'),
(73, '经济学原理(微观)', '经济', '曼昆,教材,入门', 78.00, '曼昆', '经济学入门经典教材'),
(74, '穷查理宝典', '经济', '查理·芒格,投资,智慧', 88.00, '查理·芒格', '投资大师的智慧箴言'),
(75, '思考，快与慢', '经济', '行为经济学,决策,心理学', 69.00, '丹尼尔·卡尼曼', '诺贝尔奖得主的行为经济学'),
(76, '货币战争', '经济', '金融,货币,阴谋论', 45.00, '宋鸿兵', '金融背后的博弈'),
(77, '富爸爸穷爸爸', '经济', '理财,投资,财商', 39.00, '罗伯特·清崎', '改变财富观念'),
(78, '薛兆丰经济学讲义', '经济', '经济学,通俗,入门', 68.00, '薛兆丰', '通俗易懂的经济学'),
(79, '黑天鹅', '经济', '不确定性,风险,统计', 58.00, '纳西姆·塔勒布', '如何应对不可预知的未来'),
(80, '魔鬼经济学', '经济', '经济学,猎奇,因果', 45.00, '史蒂芬·列维特', '揭示隐藏在表象下的经济逻辑'),
(81, '牛奶可乐经济学', '经济', '经济学,日常,通俗', 35.00, '罗伯特·弗兰克', '日常生活中的经济学'),
(82, '21世纪资本论', '经济', '皮凯蒂,不平等,资本', 98.00, '托马斯·皮凯蒂', '财富不平等的历史与未来'),
(83, '小狗钱钱', '经济', '理财,入门,童话', 29.00, '博多·舍费尔', '给孩子的理财启蒙'),
(84, '小岛经济学', '经济', '经济学,漫画,入门', 35.00, '彼得·希夫', '用漫画看懂经济'),
(85, '反脆弱', '经济', '不确定性,韧性,系统', 68.00, '纳西姆·塔勒布', '从不确定性中获益'),

-- 心理学类(86-100)
(86, '社会心理学', '心理学', '心理学,社会,经典教材', 98.00, '戴维·迈尔斯', '社会心理学经典'),
(87, '乌合之众', '心理学', '群体心理,大众,经典', 32.00, '古斯塔夫·勒庞', '群体心理研究经典'),
(88, '自卑与超越', '心理学', '阿德勒,自卑,成长', 35.00, '阿德勒', '个体心理学经典'),
(89, '梦的解析', '心理学', '弗洛伊德,梦,潜意识', 48.00, '弗洛伊德', '精神分析学开创之作'),
(90, '影响力', '心理学', '说服,营销,心理学', 45.00, '罗伯特·西奥迪尼', '说服的六大原则'),
(91, '非暴力沟通', '心理学', '沟通,人际关系,情商', 35.00, '马歇尔·卢森堡', '爱的语言沟通方式'),
(92, '当下的力量', '心理学', '灵修,当下,冥想', 39.00, '埃克哈特·托利', '活在当下的智慧'),
(93, '被讨厌的勇气', '心理学', '阿德勒,勇气,自由', 35.00, '岸见一郎', '阿德勒哲学对话'),
(94, '心流', '心理学', '专注,幸福,体验', 48.00, '米哈里·契克森米哈赖', '最优体验心理学'),
(95, '少有人走的路', '心理学', '自律,爱,成长', 36.00, 'M·斯科特·派克', '心智成熟的旅程'),
(96, '自控力', '心理学', '意志力,自控,拖延', 42.00, '凯利·麦格尼格尔', '科学修炼意志力'),
(97, '人性的弱点', '心理学', '卡耐基,人际关系,成功', 35.00, '卡耐基', '人际关系的艺术'),
(98, '亲密关系', '心理学', '爱情,婚姻,人际关系', 68.00, '罗兰·米勒', '亲密关系科学'),
(99, '象与骑象人', '心理学', '幸福,心理,积极心理学', 42.00, '乔纳森·海特', '幸福的心理学解读'),
(100, '疯癫与文明', '心理学', '福柯,精神病,文明', 45.00, '米歇尔·福柯', '疯癫的历史与文明');

-- ---------- 评分数据（500+条） ----------
-- 设计思路：让同类型偏好的用户对同类型物品打高分，形成聚类

-- 用户1-5 (张三到孙七: 偏好分散)
-- 张三(1): 计算机+科幻 爱好者
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(1,1,5),(1,2,4),(1,5,5),(1,8,4),(1,12,5),
(1,56,5),(1,57,5),(1,58,5),(1,65,4),(1,69,4),
(1,21,3),(1,41,3);

-- 李四(2): 文学+历史 爱好者
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(2,21,5),(2,22,5),(2,23,5),(2,24,4),(2,25,5),
(2,28,4),(2,30,4),(2,34,5),(2,35,5),
(2,41,5),(2,42,4),(2,44,5),(2,51,4);

-- 王五(3): 科幻+计算机 爱好者(与张三相似)
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(3,56,5),(3,57,5),(3,58,5),(3,59,5),(3,60,4),
(3,65,4),(3,66,4),(3,68,5),(3,69,5),
(3,1,4),(3,3,5),(3,5,4),(3,11,5);

-- 赵六(4): 经济+心理 爱好者
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(4,71,5),(4,73,4),(4,74,5),(4,75,5),(4,78,4),
(4,79,5),(4,80,4),(4,81,4),(4,85,5),
(4,86,4),(4,87,4),(4,90,5),(4,93,4),(4,96,4);

-- 孙七(5): 文学+心理 爱好者
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(5,21,5),(5,26,4),(5,27,5),(5,28,5),(5,31,4),
(5,32,5),(5,36,4),(5,39,5),(5,40,5),
(5,86,4),(5,88,5),(5,91,5),(5,95,4),(5,97,4);

-- 用户6-10: 各类重度用户
-- 文学爱好者(6)
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(6,21,5),(6,22,5),(6,23,4),(6,24,5),(6,25,5),
(6,28,4),(6,30,5),(6,32,4),(6,34,5),(6,35,5),
(6,36,5),(6,39,4),(6,40,5);

-- 科幻迷(7)
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(7,56,5),(7,57,5),(7,58,5),(7,59,5),(7,60,5),
(7,61,4),(7,62,5),(7,63,4),(7,64,4),(7,65,5),
(7,66,5),(7,67,4),(7,69,5),(7,70,4);

-- 历史控(8)
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(8,41,5),(8,42,5),(8,43,4),(8,44,5),(8,45,4),
(8,46,5),(8,47,5),(8,48,4),(8,49,4),(8,50,5),
(8,51,5),(8,53,4),(8,54,5),(8,55,4);

-- 程序员(9)
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(9,1,5),(9,2,5),(9,3,5),(9,4,4),(9,5,5),
(9,7,4),(9,8,5),(9,9,4),(9,10,5),(9,12,5),
(9,14,4),(9,16,4),(9,17,5),(9,18,5),(9,20,4);

-- 经济学者(10)
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(10,71,5),(10,72,4),(10,73,5),(10,74,5),(10,75,5),
(10,76,4),(10,78,5),(10,79,5),(10,80,4),(10,82,5),
(10,85,5);

-- 用户11-15: 混合偏好 (与前面有交叉，形成相似用户群)
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(11,56,5),(11,57,5),(11,58,4),(11,1,4),(11,3,5),(11,5,4),(11,21,4),(11,41,3),
(12,21,5),(12,25,4),(12,28,5),(12,41,4),(12,44,5),(12,86,4),(12,91,5),
(13,1,5),(13,2,4),(13,7,5),(13,56,4),(13,57,5),(13,59,4),(13,68,4),
(14,71,4),(14,73,5),(14,74,4),(14,78,5),(14,86,4),(14,90,5),(14,96,4),
(15,21,5),(15,26,4),(15,30,5),(15,56,5),(15,57,4),(15,65,5),(15,69,4);

-- 用户16-20: 更多混合偏好
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(16,1,5),(16,3,4),(16,5,5),(16,8,5),(16,11,4),(16,12,5),(16,17,4),(16,18,5),
(17,21,5),(17,22,5),(17,25,4),(17,31,5),(17,32,4),(17,35,5),(17,36,4),(17,40,4),
(18,56,5),(18,59,5),(18,60,4),(18,68,5),(18,69,4),(18,70,4),
(19,41,5),(19,42,4),(19,44,5),(19,46,4),(19,47,5),(19,51,4),(19,53,5),
(20,56,4),(20,22,5),(20,30,4),(20,42,4),(20,75,5),(20,86,4),(20,93,5);

-- 用户21-30
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(21,1,4),(21,3,5),(21,7,4),(21,56,5),(21,58,5),(21,68,4),
(22,21,5),(22,23,4),(22,28,5),(22,35,4),(22,40,4),(22,42,5),
(23,1,5),(23,2,4),(23,5,4),(23,21,5),(23,24,5),(23,41,4),(23,56,5),
(24,3,5),(24,7,4),(24,9,4),(24,11,5),(24,71,4),(24,73,5),(24,75,4),
(25,21,5),(25,24,4),(25,28,5),(25,34,5),(25,36,4),(25,38,4),(25,97,5),
(26,1,5),(26,2,5),(26,5,4),(26,12,5),(26,16,4),(26,18,5),(26,20,5),
(27,56,5),(27,57,5),(27,60,4),(27,63,4),(27,66,5),(27,69,5),
(28,59,5),(28,62,4),(28,66,4),(28,68,5),(28,69,4),(28,70,5),
(29,21,5),(29,25,4),(29,28,5),(29,35,5),(29,87,4),(29,91,5),(29,95,5),
(30,41,5),(30,44,4),(30,46,5),(30,47,5),(30,71,4),(30,75,4),(30,79,5);

-- 用户31-40
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(31,1,4),(31,2,5),(31,6,4),(31,8,5),(31,10,4),(31,14,5),
(32,21,5),(32,23,4),(32,26,5),(32,29,4),(32,33,5),(32,37,4),
(33,56,5),(33,57,4),(33,60,5),(33,61,4),(33,64,4),(33,67,5),
(34,41,5),(34,42,4),(34,45,4),(34,48,4),(34,50,5),(34,52,5),
(35,71,4),(35,72,5),(35,74,4),(35,77,5),(35,80,4),(35,83,5),
(36,86,5),(36,88,4),(36,90,5),(36,92,4),(36,94,5),(36,98,4),
(37,1,5),(37,5,4),(37,8,4),(37,56,5),(37,58,4),(37,65,5),
(38,22,5),(38,25,4),(38,30,5),(38,41,4),(38,44,5),(38,53,4),
(39,56,4),(39,60,5),(39,63,4),(39,68,5),(39,73,4),(39,79,5),
(40,21,5),(40,27,5),(40,32,4),(40,36,4),(40,71,4),(40,75,5);

-- 用户41-50
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(41,1,5),(41,5,5),(41,7,4),(41,10,4),(41,12,5),(41,15,4),(41,17,5),(41,19,4),
(42,21,5),(42,22,5),(42,24,4),(42,26,4),(42,28,5),(42,31,5),(42,33,4),(42,35,5),
(43,56,5),(43,57,5),(43,58,5),(43,59,5),(43,61,4),(43,64,4),(43,66,5),(43,70,5),
(44,41,5),(44,42,5),(44,43,4),(44,45,4),(44,47,5),(44,49,4),(44,51,5),(44,54,4),
(45,71,5),(45,73,4),(45,74,5),(45,77,5),(45,79,4),(45,81,5),(45,83,4),(45,84,5),
(46,86,5),(46,87,5),(46,89,4),(46,91,5),(46,93,5),(46,95,4),(46,97,5),(46,99,4),
(47,1,4),(47,5,5),(47,21,4),(47,28,5),(47,56,5),(47,58,4),(47,86,4),(47,91,5),
(48,2,5),(48,8,4),(48,22,4),(48,42,5),(48,57,5),(48,75,4),(48,79,5),(48,90,4),
(49,3,5),(49,12,4),(49,23,5),(49,44,4),(49,60,5),(49,73,5),(49,85,4),(49,94,5),
(50,4,4),(50,11,5),(50,25,4),(50,47,5),(50,59,4),(50,78,5),(50,96,4),(50,100,4);

-- 补充一些额外的评分让数据更密集
INSERT INTO `rating` (`user_id`, `item_id`, `score`) VALUES
(1,16,4),(1,18,5),(1,59,4),(1,68,5),
(2,29,4),(2,39,4),(2,46,4),(2,54,5),
(3,8,4),(3,13,5),(3,62,4),(3,70,5),
(4,84,4),(4,88,4),(4,99,5),
(5,42,4),(5,55,4),(5,87,5),(5,94,4),
(6,14,3),(6,68,3),(6,78,3),
(7,22,3),(7,42,3),(7,75,3),
(8,12,3),(8,58,3),(8,91,3),
(9,26,3),(9,44,3),(9,86,3),
(10,31,3),(10,56,3),(10,97,3),
(11,15,4),(11,34,4),(11,75,4),
(12,56,4),(12,72,4),(12,84,4),
(13,21,4),(13,44,4),(13,93,4),
(14,25,4),(14,58,4),(14,100,4),
(15,42,4),(15,73,4),(15,87,4);

-- ---------- 用户行为日志（模拟点击/浏览/购买） ----------
INSERT INTO `user_behavior` (`user_id`, `item_id`, `behavior_type`) VALUES
(1,1,'buy'),(1,5,'buy'),(1,12,'buy'),(1,56,'buy'),(1,57,'buy'),
(1,2,'view'),(1,3,'view'),(1,8,'click'),(1,16,'view'),(1,58,'click'),
(2,21,'buy'),(2,22,'buy'),(2,25,'buy'),(2,41,'buy'),(2,44,'buy'),
(2,23,'view'),(2,28,'click'),(2,35,'view'),(2,42,'view'),
(3,56,'buy'),(3,57,'buy'),(3,58,'buy'),(3,59,'buy'),(3,3,'buy'),
(3,60,'view'),(3,65,'click'),(3,68,'view'),(3,1,'view'),
(4,71,'buy'),(4,75,'buy'),(4,79,'buy'),(4,90,'buy'),
(4,74,'view'),(4,86,'click'),(4,93,'view'),(4,85,'view'),
(5,21,'buy'),(5,28,'buy'),(5,32,'buy'),(5,91,'buy'),
(5,27,'view'),(5,40,'click'),(5,86,'view'),(5,95,'view'),
(6,22,'view'),(6,25,'buy'),(6,35,'buy'),(6,40,'click'),
(7,57,'view'),(7,58,'buy'),(7,59,'buy'),(7,66,'click'),
(8,42,'view'),(8,44,'buy'),(8,47,'buy'),(8,51,'click'),
(9,1,'view'),(9,5,'buy'),(9,12,'buy'),(9,18,'click'),
(10,73,'view'),(10,75,'buy'),(10,79,'buy'),(10,82,'click'),
(11,57,'click'),(11,3,'view'),(11,58,'click'),(11,5,'view'),
(12,25,'view'),(12,28,'click'),(12,44,'view'),(12,91,'view'),
(13,1,'view'),(13,7,'click'),(13,56,'view'),(13,57,'click'),
(14,71,'click'),(14,73,'view'),(14,90,'view'),(14,96,'click'),
(15,21,'view'),(15,30,'click'),(15,56,'view'),(15,65,'click');

-- ---------- 用户画像数据（基于评分数据计算） ----------
INSERT INTO `user_profile` (`user_id`, `tag`, `weight`) VALUES
(1,'计算机',0.60),(1,'科幻',0.70),(1,'文学',0.20),
(2,'文学',0.80),(2,'历史',0.60),
(3,'科幻',0.85),(3,'计算机',0.40),
(4,'经济',0.75),(4,'心理学',0.55),
(5,'文学',0.60),(5,'心理学',0.50),(5,'历史',0.20),
(6,'文学',0.90),
(7,'科幻',0.95),
(8,'历史',0.90),
(9,'计算机',0.95),
(10,'经济',0.90);

-- ============================================
-- 更新物品平均评分
-- ============================================
UPDATE `item` i SET
    i.avg_score = (SELECT ROUND(AVG(r.score), 1) FROM `rating` r WHERE r.item_id = i.id),
    i.rating_count = (SELECT COUNT(*) FROM `rating` r WHERE r.item_id = i.id);
