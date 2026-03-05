/*
 * BlogSpring 测试数据插入脚本
 * 包含文章、评论、用户、文章标签关联的测试数据
 * 注意：此脚本假设基础数据表结构已存在
 */

USE blog_spring;

-- ----------------------------
-- 插入测试用户数据
-- ----------------------------
INSERT INTO `user` (`username`, `password`, `email`, `avatar`, `role`, `status`) VALUES 
('author1', '$2a$10$N.zmdr9k7uOCQb0bta/OauRxaOKSr.QhqyD2R5FKvMQjmHoLkm5Sy', 'author1@example.com', '', 'ROLE_USER', 1),
('author2', '$2a$10$N.zmdr9k7uOCQb0bta/OauRxaOKSr.QhqyD2R5FKvMQjmHoLkm5Sy', 'author2@example.com', '', 'ROLE_USER', 1),
('reader1', '$2a$10$N.zmdr9k7uOCQb0bta/OauRxaOKSr.QhqyD2R5FKvMQjmHoLkm5Sy', 'reader1@example.com', '', 'ROLE_USER', 1),
('reader2', '$2a$10$N.zmdr9k7uOCQb0bta/OauRxaOKSr.QhqyD2R5FKvMQjmHoLkm5Sy', 'reader2@example.com', '', 'ROLE_USER', 1);

-- ----------------------------
-- 插入测试文章数据
-- ----------------------------
INSERT INTO `article` (`title`, `content`, `summary`, `cover_image`, `user_id`, `category_id`, `view_count`, `like_count`, `status`, `is_top`) VALUES 
('Spring Boot实战入门指南', '# Spring Boot入门\n\n## 什么是Spring Boot\nSpring Boot是Spring框架的一个扩展，它简化了Spring应用的初始搭建以及开发过程。\n\n## 核心特性\n- 自动配置\n- 起步依赖\n- 内嵌服务器\n- 生产就绪', 'Spring Boot入门教程，详细介绍Spring Boot的核心概念和使用方法', '', 6, 1, 156, 23, 1, 1),
('Vue3 Composition API详解', '# Vue3 Composition API\n\n## 什么是Composition API\nVue3引入的Composition API是一种全新的API风格，提供了更灵活的组件逻辑组织方式。\n\n## 核心概念\n- setup函数\n- reactive\n- ref\n- computed', '深入讲解Vue3 Composition API的使用方法和最佳实践', '', 7, 1, 89, 15, 1, 0),
('MySQL性能优化实战', '# MySQL性能优化\n\n## 索引优化\n合理的索引设计是提升查询性能的关键。\n\n## 查询优化\n- 避免全表扫描\n- 合理使用JOIN\n- 优化WHERE条件', 'MySQL数据库性能优化的实用技巧和案例分析', '', 2, 3, 234, 45, 1, 1),
('Java并发编程核心技术', '# Java并发编程\n\n## 线程基础\nJava中的线程创建和管理方式。\n\n## 同步机制\n- synchronized关键字\n- Lock接口\n- volatile关键字', 'Java并发编程的核心技术和实践经验分享', '', 4, 1, 178, 32, 1, 0),
('前端工程化实践', '# 前端工程化\n\n## 构建工具\n现代化前端构建工具的使用。\n\n## 代码规范\n团队协作中的代码质量管理。', '前端工程化的完整解决方案和实施经验', '', 9, 2, 95, 18, 1, 0);

-- ----------------------------
-- 插入测试标签数据
-- ----------------------------
INSERT INTO `tag` (`name`) VALUES 
('Spring Boot'),
('Vue3'),
('MySQL优化'),
('Java并发'),
('前端工程化'),
('微服务'),
('Docker'),
('Redis');

-- ----------------------------
-- 插入文章标签关联数据
-- ----------------------------
INSERT INTO `article_tag` (`article_id`, `tag_id`) VALUES 
(1, 1), (1, 6),  -- 文章1关联Spring Boot和微服务标签
(2, 2), (2, 5),  -- 文章2关联Vue3和前端工程化标签
(3, 3), (3, 8),  -- 文章3关联MySQL优化和Redis标签
(4, 4), (4, 7),  -- 文章4关联Java并发和Docker标签
(5, 5), (5, 2);  -- 文章5关联前端工程化和Vue3标签

-- ----------------------------
-- 插入测试评论数据（包含父子评论关系）
-- ----------------------------
-- 第一篇文章的评论
INSERT INTO `comment` (`content`, `article_id`, `user_id`, `parent_id`, `status`) VALUES 
('这篇文章写得很详细，对我帮助很大！', 1, 3, NULL, 1),  -- 一级评论1
('确实不错，Spring Boot的自动配置原理讲得很清楚', 1, 4, NULL, 1),  -- 一级评论2
('感谢分享，期待更多Spring相关的文章', 1, 2, 1, 1),  -- 二级评论1（回复一级评论1）
('有个小问题，关于starter的原理能详细说说吗？', 1, 3, 2, 1),  -- 二级评论2（回复一级评论2）
('@reader1 starter其实就是一组约定好的依赖组合', 1, 4, 4, 1),  -- 三级评论1（回复二级评论2）
('明白了，谢谢解答！', 1, 3, 5, 1);  -- 三级评论2（回复三级评论1）

-- 第二篇文章的评论
INSERT INTO `comment` (`content`, `article_id`, `user_id`, `parent_id`, `status`) VALUES 
('Composition API确实比Options API更灵活', 2, 2, NULL, 1),  -- 一级评论1
('reactive和ref的区别在哪里？', 2, 4, NULL, 1),  -- 一级评论2
('简单说，ref用于基本类型，reactive用于对象', 2, 3, 2, 1),  -- 二级评论1（回复一级评论2）
('还有一个问题是setup函数的执行时机是什么时候？', 2, 4, NULL, 1),  -- 一级评论3
('setup在beforeCreate之后，created之前执行', 2, 2, 4, 1);  -- 二级评论2（回复一级评论3）

-- 第三篇文章的评论
INSERT INTO `comment` (`content`, `article_id`, `user_id`, `parent_id`, `status`) VALUES 
('索引优化那部分很实用', 3, 4, NULL, 1),  -- 一级评论1
('有没有关于分库分表的优化建议？', 3, 2, NULL, 1),  -- 一级评论2
('分库分表确实很重要，后续可以专门写一篇', 3, 3, 2, 1);  -- 二级评论1（回复一级评论2）

-- 第四篇文章的评论
INSERT INTO `comment` (`content`, `article_id`, `user_id`, `parent_id`, `status`) VALUES 
('Java并发一直是难点，这篇文章讲得挺透彻', 4, 3, NULL, 1),  -- 一级评论1
('volatile关键字的内存语义能再详细解释一下吗？', 4, 4, NULL, 1),  -- 一级评论2
('volatile主要保证可见性和禁止指令重排序', 4, 2, 2, 1);  -- 二级评论1（回复一级评论2）

-- 第五篇文章的评论
INSERT INTO `comment` (`content`, `article_id`, `user_id`, `parent_id`, `status`) VALUES 
('前端工程化确实很重要', 5, 2, NULL, 1),  -- 一级评论1
('Webpack和Vite有什么区别？', 5, 4, NULL, 1),  -- 一级评论2
('Vite基于ES modules，构建速度更快', 5, 3, 2, 1);  -- 二级评论1（回复一级评论2）

-- ----------------------------
-- 更新用户信息（添加头像和更新时间）
-- ----------------------------
# UPDATE `user` SET
#     `avatar` = CASE
#         WHEN `username` = 'author1' THEN 'avatar_author1.jpg'
#         WHEN `username` = 'author2' THEN 'avatar_author2.jpg'
#         WHEN `username` = 'reader1' THEN 'avatar_reader1.jpg'
#         WHEN `username` = 'reader2' THEN 'avatar_reader2.jpg'
#         ELSE `avatar`
#     END,
#     `updated_time` = NOW();

-- ----------------------------
-- 更新文章信息（添加封面图和更新时间）
-- ----------------------------
# UPDATE `article` SET
#     `cover_image` = CASE
#         WHEN `id` = 1 THEN 'springboot_cover.jpg'
#         WHEN `id` = 2 THEN 'vue3_cover.jpg'
#         WHEN `id` = 3 THEN 'mysql_cover.jpg'
#         WHEN `id` = 4 THEN 'java_concurrent_cover.jpg'
#         WHEN `id` = 5 THEN 'frontend_engineering_cover.jpg'
#         ELSE `cover_image`
#     END,
#     `updated_time` = NOW();
#
# COMMIT;

-- ----------------------------
-- 验证数据插入结果
-- ----------------------------
SELECT '=== 用户数据统计 ===' AS info;
SELECT COUNT(*) as user_count FROM `user`;

SELECT '=== 文章数据统计 ===' AS info;
SELECT COUNT(*) as article_count FROM `article`;

SELECT '=== 评论数据统计 ===' AS info;
SELECT COUNT(*) as comment_count FROM `comment`;
SELECT COUNT(*) as parent_comment_count FROM `comment` WHERE `parent_id` IS NULL;
SELECT COUNT(*) as child_comment_count FROM `comment` WHERE `parent_id` IS NOT NULL;

SELECT '=== 文章标签关联统计 ===' AS info;
SELECT COUNT(*) as article_tag_count FROM `article_tag`;