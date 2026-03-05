package com.roger.blogspring.entity;

import lombok.Data;

import java.util.Date;

/*
CREATE TABLE `category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) NOT NULL UNIQUE COMMENT '分类名称',
  `description` varchar(200) COMMENT '分类描述',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分类表';

 */
@Data
public class Category {
    private Long id;
    private String name;
    private String description;
    private Date createdTime;
}
