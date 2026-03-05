package com.roger.blogspring.entity;

import lombok.Data;

import java.util.Date;

/*
CREATE TABLE `tag` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '标签ID',
  `name` varchar(50) NOT NULL UNIQUE COMMENT '标签名称',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='标签表';

 */
@Data
public class Tag {
    private Long id;
    private String name;
    private Date createdTime;
}
