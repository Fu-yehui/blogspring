package com.roger.blogspring.entity;

import lombok.Data;

import java.util.Date;

/*
CREATE TABLE `comment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `content` varchar(1000) NOT NULL COMMENT '评论内容',
  `article_id` bigint NOT NULL COMMENT '所属文章ID',
  `user_id` bigint NOT NULL COMMENT '评论用户ID',
  `parent_id` bigint COMMENT '父评论ID（支持嵌套）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0-待审核，1-已审核',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`id`),
  INDEX `idx_article_id` (`article_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_parent_id` (`parent_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_created_time` (`created_time`),
  FOREIGN KEY (`article_id`) REFERENCES `article` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`parent_id`) REFERENCES `comment` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

 */
@Data
public class Comment {
    private Long id;
    private String content;
    private Long articleId;
    private Long userId;
    private Long parentId;
    private int status;
    private int likeCount;
    private Date createdTime;
    private Long replyToUserId;
    private Long rootId;

}
