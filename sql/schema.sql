/*
 * BlogSpring 数据库初始化脚本
 * 基于需求文档设计的完整表结构
 */

-- 创建数据库
CREATE DATABASE IF NOT EXISTS blog_spring DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE blog_spring;

-- ----------------------------
-- Table structure for user (用户表)
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`
(
    `id`           bigint       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`     varchar(50)  NOT NULL UNIQUE COMMENT '用户名',
    `password`     varchar(100) NOT NULL COMMENT '加密密码',
    `email`        varchar(100) UNIQUE COMMENT '邮箱',
    `avatar`       varchar(255) COMMENT '头像URL',
    `role`         varchar(20)  NOT NULL DEFAULT 'ROLE_USER' COMMENT '角色：ROLE_USER, ROLE_ADMIN',
    `status`       tinyint      NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `created_time` datetime              DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `updated_time` datetime              DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_username` (`username`),
    INDEX `idx_email` (`email`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='用户表';

-- ----------------------------
-- Table structure for category (分类表)
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`
(
    `id`           bigint      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name`         varchar(50) NOT NULL UNIQUE COMMENT '分类名称',
    `description`  varchar(200) COMMENT '分类描述',
    `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_name` (`name`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='分类表';

-- ----------------------------
-- Table structure for tag (标签表)
-- ----------------------------
DROP TABLE IF EXISTS `tag`;
CREATE TABLE `tag`
(
    `id`           bigint      NOT NULL AUTO_INCREMENT COMMENT '标签ID',
    `name`         varchar(50) NOT NULL UNIQUE COMMENT '标签名称',
    `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_name` (`name`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='标签表';

-- ----------------------------
-- Table structure for article (文章表)
-- ----------------------------
DROP TABLE IF EXISTS `article`;
CREATE TABLE `article`
(
    `id`           bigint       NOT NULL AUTO_INCREMENT COMMENT '文章ID',
    `title`        varchar(200) NOT NULL COMMENT '标题',
    `content`      longtext     NOT NULL COMMENT '正文（Markdown格式）',
    `summary`      varchar(500) COMMENT '摘要，自动截取或手动填写',
    `cover_image`  varchar(255) COMMENT '封面图URL',
    `user_id`      bigint       NOT NULL COMMENT '作者ID',
    `category_id`  bigint COMMENT '分类ID',
    `view_count`   int          NOT NULL DEFAULT 0 COMMENT '阅读数',
    `like_count`   int          NOT NULL DEFAULT 0 COMMENT '点赞数',
    `status`       tinyint      NOT NULL DEFAULT 0 COMMENT '0-草稿，1-已发布',
    `is_top`       tinyint      NOT NULL DEFAULT 0 COMMENT '是否置顶',
    `created_time` datetime              DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` datetime              DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_category_id` (`category_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_created_time` (`created_time`),
    FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE SET NULL
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='文章表';

-- ----------------------------
-- Table structure for article_tag (文章-标签关联表)
-- ----------------------------
DROP TABLE IF EXISTS `article_tag`;
CREATE TABLE `article_tag`
(
    `id`           bigint NOT NULL AUTO_INCREMENT COMMENT '文章-标签ID',
    `article_id`   bigint NOT NULL COMMENT '文章ID',
    `tag_id`       bigint NOT NULL COMMENT '标签ID',
    `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_article_tag` (`article_id`, `tag_id`),
    INDEX `idx_article_id` (`article_id`),
    INDEX `idx_tag_id` (`tag_id`),
    FOREIGN KEY (`article_id`) REFERENCES `article` (`id`) ON DELETE CASCADE,
    FOREIGN KEY (`tag_id`) REFERENCES `tag` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='文章-标签关联表';

-- ----------------------------
-- Table structure for comment (评论表)
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment`
(
    `id`               bigint        NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `content`          varchar(1000) NOT NULL COMMENT '评论内容',
    `article_id`       bigint        NOT NULL COMMENT '所属文章ID',
    `user_id`          bigint        NOT NULL COMMENT '评论用户ID',
    `parent_id`        bigint COMMENT '父评论ID',
    `status`           tinyint       NOT NULL DEFAULT 0 COMMENT '0-待审核，1-已审核',
    `like_count`       int           NOT NULL DEFAULT 0 COMMENT '点赞数',
    `created_time`     datetime               DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    'root_id'          bigint                 DEFAULT NULL COMMENT '根评论ID',
    'reply_to_user_id' bigint                 DEFAULT NULL COMMENT '回复的用户ID',
    PRIMARY KEY (`id`),
    INDEX `idx_article_id` (`article_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_parent_id` (`parent_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_created_time` (`created_time`),
    FOREIGN KEY (`article_id`) REFERENCES `article` (`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    FOREIGN KEY (`parent_id`) REFERENCES `comment` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='评论表';

-- ----------------------------
-- 初始化数据
-- ----------------------------

-- 插入默认分类
INSERT INTO `category` (`name`, `description`)
VALUES ('技术分享', '技术相关的文章分享'),
       ('生活随笔', '日常生活感悟和记录'),
       ('学习笔记', '学习过程中的笔记总结');

-- 插入默认标签
INSERT INTO `tag` (`name`)
VALUES ('Java'),
       ('Spring'),
       ('MySQL'),
       ('Vue'),
       ('前端'),
       ('后端'),
       ('数据库'),
       ('框架');

-- 插入默认管理员用户 (密码: admin123)
INSERT INTO `user` (`username`, `password`, `email`, `role`, `status`)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb0bta/OauRxaOKSr.QhqyD2R5FKvMQjmHoLkm5Sy', 'admin@example.com', 'ROLE_ADMIN', 1);

-- 插入测试用户 (密码: user123)
INSERT INTO `user` (`username`, `password`, `email`, `role`, `status`)
VALUES ('testuser', '$2a$10$N.zmdr9k7uOCQb0bta/OauRxaOKSr.QhqyD2R5FKvMQjmHoLkm5Sy', 'user@example.com', 'ROLE_USER', 1);

-- 插入测试文章
INSERT INTO `article` (`title`, `content`, `summary`, `user_id`, `category_id`, `status`)
VALUES ('欢迎使用BlogSpring博客系统',
        '# 欢迎使用\n\n这是您的第一篇博客文章！\n\n## 系统特点\n\n- 基于Spring框架的传统架构\n- 前后端分离设计\n- 支持Markdown格式\n- 完善的权限管理',
        '欢迎使用BlogSpring博客系统的介绍文章', 1, 1, 1);

-- 插入文章标签关联
INSERT INTO `article_tag` (`article_id`, `tag_id`)
VALUES (1, 1),
       (1, 2);

-- 插入测试评论
INSERT INTO `comment` (`content`, `article_id`, `user_id`, `status`)
VALUES ('感谢分享，很有帮助！', 1, 2, 1);

COMMIT;