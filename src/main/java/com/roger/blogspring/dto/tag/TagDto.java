package com.roger.blogspring.dto.tag;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
public class TagDto {
    private Long id;
    @NotEmpty(message = "标签名不能为空")
    private String name;
}
