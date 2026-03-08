package com.roger.blogspring.entity;

import lombok.Data;

@Data
public class CacheCounter {
    private Long id;
    private Integer count;

    public CacheCounter() {
    }

    public CacheCounter(Long id, Integer count) {
        this.id = id;

        this.count = count;
    }
}
