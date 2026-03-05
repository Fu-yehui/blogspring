package com.roger.blogspring.entity;

import lombok.Data;

@Data
public class CacheCounter {
    private Long id;
    private int viewIncrement;

    public CacheCounter() {
    }

    public CacheCounter(Long id, int viewIncrement) {
        this.id = id;

        this.viewIncrement = viewIncrement;
    }
}
