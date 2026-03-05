package com.roger.blogspring.dto;

import lombok.Data;

import java.util.List;

@Data
public class ListDto<T> {
    private List<T> list;
    private int total;

    public ListDto() {
    }

    public ListDto(List<T> list, int total) {
        this.list = list;
        this.total = total;
    }

    public static <T> ListDto<T> of(List<T> list, int total) {
        return new ListDto<T>(list,total);
    }

}
