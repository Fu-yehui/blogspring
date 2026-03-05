package com.roger.blogspring.dto;

import lombok.Data;

@Data
public class ImageDto {

    private String fileName;
    private byte[] bytes;
    private String contentType;

    public ImageDto() {
    }

    public ImageDto(String fileName, byte[] bytes, String contentType) {
        this.fileName = fileName;
        this.bytes = bytes;
        this.contentType = contentType;
    }
}
