package com.roger.blogspring.dto.category;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
//TODO: Add fields
public class CategoryDto {
    private Long id;
    @Size(min = 1)
    private String name;
    private String description;
    private String createdTime;
}
