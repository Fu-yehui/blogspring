package com.roger.blogspring.constant;

public enum CacheKeyPrefixEnum {
    ARTICLE_DETAIL("article_detail::","文章详情"),
    ARTICLE_VIEW_INCREMENT("article_view_increment::","文章阅读量计时器"),
    ARTICLE_HOT_RANK("article_hot_rank::","文章热度排行"),
    ARTICLE_LIKE("article_like::","文章点赞用户id集合"),
    ARTICLE_LIKE_INCREMENT("article_like_increment::","文章点赞计数器"),
    IP_RATE_LIMIT("ip_rate_limit::","ip限流"),
    ARTICLE_VIEW_COUNT("article_view_count::","文章阅读量"),
    ARTICLE_COMMENT_COUNT("article_comment_count::","文章评论数"),
    ARTICLE_LIKE_COUNT("article_like_count::","文章点赞数"),
    ;

    private String key;
    private String desc;

    CacheKeyPrefixEnum(String key, String desc) {
        this.key = key;
        this.desc = desc;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("CachaKeyEnum{");
        sb.append("key='").append(key).append('\'');
        sb.append(", desc='").append(desc).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
