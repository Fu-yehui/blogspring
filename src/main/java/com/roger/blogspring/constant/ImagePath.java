package com.roger.blogspring.constant;

public enum ImagePath {
    ARTICLE_COVER_IMAGE("article\\cover\\"),
    USER_AVATAR_IMAGE("user\\avatar\\"),
    ERROR_IMAGE("error\\error.jpg");

    String path;

    ImagePath(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
